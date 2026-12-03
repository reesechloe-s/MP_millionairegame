package millionairegame;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LifelineService.
 *
 * The lifelines use randomness, so most tests repeat many times with a fresh service each time.
 * The "accuracy" tests use wide margins so they practically never fail by bad luck
 * (a failure there means the accuracy settings really are off).
 *
 * Tiers: easy = Q1-5 (index 0-4), medium = Q6-10 (index 5-9), hard = Q11-15 (index 10-14).
 */
class LifelineServiceTest {

    private static final int RUNS = 500;       // repeats for "always true" checks
    private static final int STAT_RUNS = 5000; // repeats for the accuracy checks

    // one question index from each tier
    private static final int EASY_INDEX = 2;
    private static final int MEDIUM_INDEX = 7;
    private static final int HARD_INDEX = 12;
    private static final int[] TIER_INDEXES = {EASY_INDEX, MEDIUM_INDEX, HARD_INDEX};

    // expected settings per tier (same order as TIER_INDEXES: easy, medium, hard)
    private static final int[] MIN_LEADER = {55, 45, 35};          // audience leader share, 4 choices
    private static final int[] MAX_LEADER = {80, 70, 55};
    private static final int[] MIN_LEADER_TWO = {65, 58, 52};      // audience leader share, 2 choices (after 50:50)
    private static final int[] MAX_LEADER_TWO = {90, 80, 70};
    private static final int[] MIN_CONFIDENCE = {70, 50, 35};      // friend confidence
    private static final int[] MAX_CONFIDENCE = {95, 80, 65};

    private static final Pattern AUDIENCE_PATTERN =
            Pattern.compile("A: (\\d+)% \\| B: (\\d+)% \\| C: (\\d+)% \\| D: (\\d+)%");
    private static final Pattern FRIEND_PATTERN =
            Pattern.compile("Your friend chose ([ABCD]): (.+), and is (\\d+)% sure\\.");

    // ---------- helpers ----------

    private Question makeQuestion(int correctIndex) {
        return new Question("Test question " + correctIndex + "?",
                new String[]{"First", "Second", "Third", "Fourth"}, correctIndex);
    }

    // turns "A: 60% | B: 15% | C: 15% | D: 10%" into {60, 15, 15, 10}
    private int[] parseAudience(String result) {
        Matcher m = AUDIENCE_PATTERN.matcher(result);
        assertTrue(m.matches(), "Unexpected audience format: " + result);
        return new int[]{
                Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4))};
    }

    private Matcher parseFriend(String result) {
        Matcher m = FRIEND_PATTERN.matcher(result);
        assertTrue(m.matches(), "Unexpected friend format: " + result);
        return m;
    }

    private int friendChosenIndex(String result) {
        return parseFriend(result).group(1).charAt(0) - 'A';
    }

    private int friendConfidence(String result) {
        return Integer.parseInt(parseFriend(result).group(3));
    }

    private int sum(int[] values) {
        int total = 0;
        for (int v : values) {
            total += v;
        }
        return total;
    }

    // index of the single highest percentage, or -1 if two or more choices tie for the top
    private int strictLeaderIndex(int[] percentages) {
        int max = Arrays.stream(percentages).max().getAsInt();
        int count = 0;
        int index = -1;
        for (int i = 0; i < percentages.length; i++) {
            if (percentages[i] == max) {
                count++;
                index = i;
            }
        }
        return (count == 1) ? index : -1;
    }

    private boolean contains(int[] values, int target) {
        for (int v : values) {
            if (v == target) {
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    // 50:50
    // =====================================================================

    @Test
    void fiftyFifty_hidesTwoDifferentWrongChoices() {
        for (int correct = 0; correct < 4; correct++) {
            for (int run = 0; run < RUNS; run++) {
                LifelineService service = new LifelineService();
                int[] hidden = service.useFiftyFifty(makeQuestion(correct));

                assertEquals(2, hidden.length);
                assertNotEquals(hidden[0], hidden[1], "The two hidden choices must differ");
                for (int index : hidden) {
                    assertTrue(index >= 0 && index <= 3, "Hidden index out of range: " + index);
                    assertNotEquals(correct, index, "50:50 must never hide the correct answer");
                }
            }
        }
    }

    @Test
    void fiftyFifty_keepsEachWrongChoiceSometimes() {
        // the kept wrong answer should be random, not always the same one
        Question q = makeQuestion(0); // wrong choices are 1, 2, 3
        Set<Integer> keptWrongChoices = new HashSet<>();

        for (int run = 0; run < 1000; run++) {
            int[] hidden = new LifelineService().useFiftyFifty(q);
            for (int wrong = 1; wrong <= 3; wrong++) {
                if (!contains(hidden, wrong)) {
                    keptWrongChoices.add(wrong);
                }
            }
        }
        assertEquals(3, keptWrongChoices.size());
    }

    @Test
    void fiftyFifty_canOnlyBeUsedOnce() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(1);

        service.useFiftyFifty(q);

        assertThrows(LifelineAlreadyUsedException.class, () -> service.useFiftyFifty(q));
    }

    @Test
    void fiftyFifty_nullQuestionIsRejected_andDoesNotUseUpTheLifeline() {
        LifelineService service = new LifelineService();

        assertThrows(IllegalArgumentException.class, () -> service.useFiftyFifty(null));
        assertFalse(service.isFiftyFiftyUsed());
        assertDoesNotThrow(() -> { service.useFiftyFifty(makeQuestion(0)); });
    }

    // =====================================================================
    // Phone a Friend
    // =====================================================================

    @Test
    void phoneAFriend_messageHasTheExpectedFormat() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(2);

        String result = service.usePhoneAFriend(q, EASY_INDEX);

        Matcher m = parseFriend(result);
        int chosen = m.group(1).charAt(0) - 'A';
        // the message shows the letter and the text of the choice the friend picked
        assertEquals(q.getChoices()[chosen], m.group(2));
    }

    @Test
    void phoneAFriend_confidenceStaysInsideTheTierRange() {
        for (int tier = 0; tier < 3; tier++) {
            for (int run = 0; run < RUNS; run++) {
                LifelineService service = new LifelineService();
                int confidence = friendConfidence(service.usePhoneAFriend(makeQuestion(0), TIER_INDEXES[tier]));

                assertTrue(confidence >= MIN_CONFIDENCE[tier] && confidence <= MAX_CONFIDENCE[tier],
                        "Tier " + tier + " confidence out of range: " + confidence);
            }
        }
    }

    @Test
    void phoneAFriend_isMoreOftenRightOnEasierQuestions() {
        // expected right-answer rates: easy ~0.82, medium ~0.65, hard ~0.50 (wide margins on purpose)
        double[] minRate = {0.75, 0.58, 0.42};
        double[] maxRate = {0.90, 0.72, 0.58};

        for (int tier = 0; tier < 3; tier++) {
            int right = 0;
            Question q = makeQuestion(1);
            for (int run = 0; run < STAT_RUNS; run++) {
                String result = new LifelineService().usePhoneAFriend(q, TIER_INDEXES[tier]);
                if (friendChosenIndex(result) == 1) {
                    right++;
                }
            }
            double rate = (double) right / STAT_RUNS;
            assertTrue(rate >= minRate[tier] && rate <= maxRate[tier],
                    "Tier " + tier + " friend right-answer rate was " + rate);
        }
    }

    @Test
    void phoneAFriend_neverPicksAChoiceHiddenBy5050() {
        for (int correct = 0; correct < 4; correct++) {
            Question q = makeQuestion(correct);
            for (int tier = 0; tier < 3; tier++) {
                for (int run = 0; run < 200; run++) {
                    LifelineService service = new LifelineService();
                    int[] hidden = service.useFiftyFifty(q);
                    String result = service.usePhoneAFriend(q, TIER_INDEXES[tier]);

                    assertFalse(contains(hidden, friendChosenIndex(result)),
                            "Friend picked a hidden choice: " + result);
                    assertTrue(friendConfidence(result) >= 50,
                            "With 2 choices left the friend should be at least 50% sure: " + result);
                }
            }
        }
    }

    @Test
    void phoneAFriend_canOnlyBeUsedOnce() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(0);

        service.usePhoneAFriend(q, EASY_INDEX);

        assertThrows(LifelineAlreadyUsedException.class, () -> service.usePhoneAFriend(q, EASY_INDEX));
    }

    @Test
    void phoneAFriend_badInputIsRejected_andDoesNotUseUpTheLifeline() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(0);

        assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(null, EASY_INDEX));
        assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(q, -1));
        assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(q, 15));
        assertFalse(service.isPhoneAFriendUsed());
        assertDoesNotThrow(() -> { service.usePhoneAFriend(q, 0); });
    }

    @Test
    void phoneAFriend_oneArgumentVersionStillWorks() {
        LifelineService service = new LifelineService();

        String result = service.usePhoneAFriend(makeQuestion(0));

        parseFriend(result); // fails if the format is wrong
        assertTrue(service.isPhoneAFriendUsed());
    }

    // =====================================================================
    // Ask the Audience
    // =====================================================================

    @Test
    void audience_percentagesAddUpTo100_andFavoredChoiceIsTheStrictLeader() {
        for (int tier = 0; tier < 3; tier++) {
            for (int correct = 0; correct < 4; correct++) {
                for (int run = 0; run < 250; run++) {
                    LifelineService service = new LifelineService();
                    int[] p = parseAudience(service.useAskTheAudience(makeQuestion(correct), TIER_INDEXES[tier]));

                    assertEquals(100, sum(p), "Percentages must add up to 100: " + Arrays.toString(p));
                    for (int value : p) {
                        assertTrue(value >= 0, "Negative percentage: " + Arrays.toString(p));
                    }
                    assertNotEquals(-1, strictLeaderIndex(p), "The leader must be strictly highest: " + Arrays.toString(p));
                }
            }
        }
    }

    @Test
    void audience_leaderShareStaysInsideTheTierRange() {
        for (int tier = 0; tier < 3; tier++) {
            for (int run = 0; run < RUNS; run++) {
                LifelineService service = new LifelineService();
                int[] p = parseAudience(service.useAskTheAudience(makeQuestion(0), TIER_INDEXES[tier]));
                int leaderShare = p[strictLeaderIndex(p)];

                assertTrue(leaderShare >= MIN_LEADER[tier] && leaderShare <= MAX_LEADER[tier],
                        "Tier " + tier + " leader share out of range: " + leaderShare);
            }
        }
    }

    @Test
    void audience_isMoreOftenRightOnEasierQuestions() {
        // expected right-answer rates: easy ~0.85, medium ~0.72, hard ~0.55 (wide margins on purpose)
        double[] minRate = {0.80, 0.67, 0.50};
        double[] maxRate = {0.90, 0.78, 0.60};

        for (int tier = 0; tier < 3; tier++) {
            int right = 0;
            Question q = makeQuestion(1);
            for (int run = 0; run < STAT_RUNS; run++) {
                int[] p = parseAudience(new LifelineService().useAskTheAudience(q, TIER_INDEXES[tier]));
                if (strictLeaderIndex(p) == 1) {
                    right++;
                }
            }
            double rate = (double) right / STAT_RUNS;
            assertTrue(rate >= minRate[tier] && rate <= maxRate[tier],
                    "Tier " + tier + " audience right-answer rate was " + rate);
        }
    }

    @Test
    void audience_wrongLeaderIsSometimesEachWrongChoice() {
        // when the crowd is fooled, the wrong favorite should vary, not always be the same letter
        Question q = makeQuestion(0); // wrong choices are 1, 2, 3
        Set<Integer> wrongLeaders = new HashSet<>();

        for (int run = 0; run < 3000; run++) {
            int[] p = parseAudience(new LifelineService().useAskTheAudience(q, HARD_INDEX));
            int leader = strictLeaderIndex(p);
            if (leader != 0) {
                wrongLeaders.add(leader);
            }
        }
        assertEquals(3, wrongLeaders.size());
    }

    @Test
    void audience_afterFiftyFifty_hiddenChoicesGetZeroPercent() {
        for (int correct = 0; correct < 4; correct++) {
            Question q = makeQuestion(correct);
            for (int tier = 0; tier < 3; tier++) {
                for (int run = 0; run < 200; run++) {
                    LifelineService service = new LifelineService();
                    int[] hidden = service.useFiftyFifty(q);
                    int[] p = parseAudience(service.useAskTheAudience(q, TIER_INDEXES[tier]));

                    assertEquals(0, p[hidden[0]], "Hidden choice got votes: " + Arrays.toString(p));
                    assertEquals(0, p[hidden[1]], "Hidden choice got votes: " + Arrays.toString(p));
                    assertEquals(100, sum(p));
                }
            }
        }
    }

    @Test
    void audience_afterFiftyFifty_leaderIsStillStrictAndInTwoChoiceRange() {
        for (int tier = 0; tier < 3; tier++) {
            for (int run = 0; run < RUNS; run++) {
                Question q = makeQuestion(run % 4);
                LifelineService service = new LifelineService();
                int[] hidden = service.useFiftyFifty(q);
                int[] p = parseAudience(service.useAskTheAudience(q, TIER_INDEXES[tier]));

                int leader = strictLeaderIndex(p);
                assertNotEquals(-1, leader, "Leader must be strictly highest: " + Arrays.toString(p));
                assertFalse(contains(hidden, leader), "A hidden choice can't lead: " + Arrays.toString(p));
                assertTrue(p[leader] >= MIN_LEADER_TWO[tier] && p[leader] <= MAX_LEADER_TWO[tier],
                        "Tier " + tier + " two-choice leader share out of range: " + p[leader]);
            }
        }
    }

    @Test
    void audience_afterFiftyFifty_crowdBeatsACoinFlip() {
        // with 2 choices left, even on hard questions the crowd should be right clearly more than half the time
        int right = 0;
        for (int run = 0; run < STAT_RUNS; run++) {
            Question q = makeQuestion(2);
            LifelineService service = new LifelineService();
            service.useFiftyFifty(q);
            int[] p = parseAudience(service.useAskTheAudience(q, HARD_INDEX));
            if (strictLeaderIndex(p) == 2) {
                right++;
            }
        }
        double rate = (double) right / STAT_RUNS;
        assertTrue(rate >= 0.55 && rate <= 0.70, "Hard two-choice audience right-answer rate was " + rate);
    }

    @Test
    void audience_fiftyFiftyOnADifferentQuestionDoesNotAffectIt() {
        // 50:50 is remembered per question object, so a different question still shows all 4 choices
        Question hiddenOn = makeQuestion(0);
        Question other = makeQuestion(0);
        boolean someHiddenChoiceGotVotes = false;

        for (int run = 0; run < 500; run++) {
            LifelineService service = new LifelineService();
            int[] hidden = service.useFiftyFifty(hiddenOn);
            int[] p = parseAudience(service.useAskTheAudience(other, EASY_INDEX));
            if (p[hidden[0]] > 0 || p[hidden[1]] > 0) {
                someHiddenChoiceGotVotes = true;
            }
        }
        assertTrue(someHiddenChoiceGotVotes);
    }

    @Test
    void audience_canOnlyBeUsedOnce() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(0);

        service.useAskTheAudience(q, EASY_INDEX);

        assertThrows(LifelineAlreadyUsedException.class, () -> service.useAskTheAudience(q, EASY_INDEX));
    }

    @Test
    void audience_badInputIsRejected_andDoesNotUseUpTheLifeline() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(0);

        assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(null, EASY_INDEX));
        assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(q, -1));
        assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(q, 15));
        assertFalse(service.isAskTheAudienceUsed());
        assertDoesNotThrow(() -> { service.useAskTheAudience(q, 0); });
    }

    @Test
    void audience_oneArgumentVersionStillWorks() {
        LifelineService service = new LifelineService();

        int[] p = parseAudience(service.useAskTheAudience(makeQuestion(1)));

        assertEquals(100, sum(p));
        assertTrue(service.isAskTheAudienceUsed());
    }

    // =====================================================================
    // Switch the Question
    // =====================================================================

    @Test
    void switchQuestion_returnsTheBackupMatchingTheTier() {
        List<Question> backups = List.of(makeQuestion(0), makeQuestion(1), makeQuestion(2));

        for (int index = 0; index < 15; index++) {
            LifelineService service = new LifelineService();
            Question replacement = service.useSwitchQuestion(index, backups);

            // Q1-5 (0-4) -> backup 0, Q6-10 (5-9) -> backup 1, Q11-15 (10-14) -> backup 2
            assertSame(backups.get(index / 5), replacement, "Wrong backup for question index " + index);
        }
    }

    @Test
    void switchQuestion_canOnlyBeUsedOnce() {
        LifelineService service = new LifelineService();
        List<Question> backups = List.of(makeQuestion(0), makeQuestion(1), makeQuestion(2));

        service.useSwitchQuestion(3, backups);

        assertThrows(LifelineAlreadyUsedException.class, () -> service.useSwitchQuestion(3, backups));
    }

    @Test
    void switchQuestion_badInputIsRejected_andDoesNotUseUpTheLifeline() {
        LifelineService service = new LifelineService();
        List<Question> backups = List.of(makeQuestion(0), makeQuestion(1), makeQuestion(2));
        List<Question> tooFew = List.of(makeQuestion(0), makeQuestion(1));

        assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(-1, backups));
        assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(15, backups));
        assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(3, null));
        assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(3, tooFew));
        assertFalse(service.isSwitchTheQuestionUsed());
        assertDoesNotThrow(() -> { service.useSwitchQuestion(3, backups); });
    }

    // =====================================================================
    // Used flags and reset
    // =====================================================================

    @Test
    void newService_hasNoLifelinesUsed() {
        LifelineService service = new LifelineService();

        assertFalse(service.isFiftyFiftyUsed());
        assertFalse(service.isPhoneAFriendUsed());
        assertFalse(service.isAskTheAudienceUsed());
        assertFalse(service.isSwitchTheQuestionUsed());
    }

    @Test
    void eachLifeline_isTrackedIndependently() {
        LifelineService service = new LifelineService();
        service.useFiftyFifty(makeQuestion(0));

        assertTrue(service.isFiftyFiftyUsed());
        assertFalse(service.isPhoneAFriendUsed());
        assertFalse(service.isAskTheAudienceUsed());
        assertFalse(service.isSwitchTheQuestionUsed());
    }

    @Test
    void allThreeMainLifelines_canBeUsedOnTheSameQuestion() {
        // the rules allow several different lifelines on one question (each only once per game)
        LifelineService service = new LifelineService();
        Question q = makeQuestion(1);

        assertDoesNotThrow(() -> {
            service.useFiftyFifty(q);
            service.usePhoneAFriend(q, 8);
            service.useAskTheAudience(q, 8);
        });
    }

    @Test
    void reset_makesEveryLifelineUsableAgain() {
        LifelineService service = new LifelineService();
        Question q = makeQuestion(0);
        List<Question> backups = List.of(makeQuestion(0), makeQuestion(1), makeQuestion(2));

        service.useFiftyFifty(q);
        service.usePhoneAFriend(q, 0);
        service.useAskTheAudience(q, 0);
        service.useSwitchQuestion(0, backups);
        assertTrue(service.isFiftyFiftyUsed());
        assertTrue(service.isPhoneAFriendUsed());
        assertTrue(service.isAskTheAudienceUsed());
        assertTrue(service.isSwitchTheQuestionUsed());

        service.reset();

        assertFalse(service.isFiftyFiftyUsed());
        assertFalse(service.isPhoneAFriendUsed());
        assertFalse(service.isAskTheAudienceUsed());
        assertFalse(service.isSwitchTheQuestionUsed());
        assertDoesNotThrow(() -> {
            service.useFiftyFifty(q);
            service.usePhoneAFriend(q, 0);
            service.useAskTheAudience(q, 0);
            service.useSwitchQuestion(0, backups);
        });
    }

    @Test
    void reset_forgetsWhichChoicesFiftyFiftyHid() {
        // after reset (a new game), the same question object must show all 4 choices again,
        // so a choice that 50:50 hid earlier should be able to get votes
        Question q = makeQuestion(0);
        boolean someFormerlyHiddenChoiceGotVotes = false;

        for (int run = 0; run < 500; run++) {
            LifelineService service = new LifelineService();
            int[] hidden = service.useFiftyFifty(q);
            service.reset();

            int[] p = parseAudience(service.useAskTheAudience(q, EASY_INDEX));
            if (p[hidden[0]] > 0 || p[hidden[1]] > 0) {
                someFormerlyHiddenChoiceGotVotes = true;
            }
        }
        assertTrue(someFormerlyHiddenChoiceGotVotes);
    }
}