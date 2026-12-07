package millionairegame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LifelineServiceTest {

    private LifelineService service;
    private Question question;

    @BeforeEach
    void setUp() {
        // Fresh lifeline service and sample question (correct answer is index 1 = "Second") before each test
        service = new LifelineService();
        question = new Question("Sample question?",
                new String[]{"First", "Second", "Third", "Fourth"}, 1);
    }

    // --- 50:50 ---
    @Test
    void testFiftyFifty() {
        int[] hidden = service.useFiftyFifty(question);

        assertEquals(2, hidden.length); // must return exactly 2 choice indices to hide
        assertNotEquals(hidden[0], hidden[1]); // the 2 hidden indices must be distinct choices
        assertNotEquals(1, hidden[0]); // first hidden choice must not be the correct answer (index 1)
        assertNotEquals(1, hidden[1]); // second hidden choice must not be the correct answer (index 1)
        assertTrue(service.isFiftyFiftyUsed()); // flips to true so UI/logic knows 50:50 is spent

        // Calling 50:50 a second time in the same game must throw LifelineAlreadyUsedException
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useFiftyFifty(question));
    }

    // --- Phone a Friend ---
    @Test
    void testPhoneAFriend() {
        String result = service.usePhoneAFriend(question, 2);

        assertTrue(result.startsWith("Your friend chose ")); // output follows expected message prefix
        assertTrue(result.endsWith("% sure.")); // output ends with the friend's confidence percentage
        assertTrue(service.isPhoneAFriendUsed()); // flips to true after use

        // Calling Phone a Friend a second time must throw LifelineAlreadyUsedException
        assertThrows(LifelineAlreadyUsedException.class, () -> service.usePhoneAFriend(question, 2));
    }

    @Test
    void testPhoneAFriendAfterFiftyFifty() {
        char[] letters = {'A', 'B', 'C', 'D'};

        // Repeat across 30 random rolls so a lucky roll doesn't hide/mask or make us believe a bug does not exist
        for (int run = 0; run < 30; run++) {
            LifelineService freshService = new LifelineService();
            int[] hidden = freshService.useFiftyFifty(question);
            String result = freshService.usePhoneAFriend(question, 7);

            assertFalse(result.contains("chose " + letters[hidden[0]] + ":")); // friend never picks the 1st hidden choice
            assertFalse(result.contains("chose " + letters[hidden[1]] + ":")); // friend never picks the 2nd hidden choice
        }
    }

    // --- Ask the Audience ---
    @Test
    void testAskTheAudience() {
        String result = service.useAskTheAudience(question, 2);

        // Parse "A: 10% | B: 70% | C: 10% | D: 10%"
        String[] parts = result.split(" \\| ");
        assertEquals(4, parts.length); // poll output must contain all 4 choices (A, B, C, D)

        int total = 0;
        for (String part : parts) {
            int percent = Integer.parseInt(part.substring(3, part.length() - 1));
            assertTrue(percent >= 0 && percent <= 100, "Percentage out of bounds: " + percent); // no negative or >100% shares
            total += percent;
        }

        assertEquals(100, total); // all 4 audience percentages must add up to exactly 100%
        assertTrue(service.isAskTheAudienceUsed()); // flips to true after use

        // Calling Ask the Audience a second time must throw LifelineAlreadyUsedException
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useAskTheAudience(question, 2));
    }

    @Test
    void testAskTheAudienceAfterFiftyFifty() {
        char[] letters = {'A', 'B', 'C', 'D'};

        // Repeat across 30 random rolls to ensure hidden choices always get 0%
        for (int run = 0; run < 30; run++) {
            LifelineService freshService = new LifelineService();
            int[] hidden = freshService.useFiftyFifty(question);
            String result = freshService.useAskTheAudience(question, 7);

            assertTrue(result.contains(letters[hidden[0]] + ": 0%")); // 1st hidden choice gets 0% of audience votes
            assertTrue(result.contains(letters[hidden[1]] + ": 0%")); // 2nd hidden choice gets 0% of audience votes
        }
    }

    // --- Switch the Question ---
    @Test
    void testSwitchQuestionTiers() {
        Question easyBackup = new Question("Easy?", new String[]{"A", "B", "C", "D"}, 0);
        Question medBackup = new Question("Med?", new String[]{"A", "B", "C", "D"}, 1);
        Question hardBackup = new Question("Hard?", new String[]{"A", "B", "C", "D"}, 2);
        List<Question> backups = List.of(easyBackup, medBackup, hardBackup);

        assertSame(easyBackup, new LifelineService().useSwitchQuestion(0, backups));  // Q1 (index 0) maps to tier 0 (easy)
        assertSame(easyBackup, new LifelineService().useSwitchQuestion(4, backups));  // Q5 (index 4) still maps to tier 0 (easy)
        assertSame(medBackup, new LifelineService().useSwitchQuestion(5, backups));   // Q6 (index 5) maps to tier 1 (medium)
        assertSame(medBackup, new LifelineService().useSwitchQuestion(9, backups));   // Q10 (index 9) still maps to tier 1 (medium)
        assertSame(hardBackup, new LifelineService().useSwitchQuestion(10, backups)); // Q11 (index 10) maps to tier 2 (hard)
        assertSame(hardBackup, service.useSwitchQuestion(14, backups));               // Q15 (index 14) still maps to tier 2 (hard)
        assertTrue(service.isSwitchTheQuestionUsed()); // flips to true after use

        // Calling Switch the Question a second time must throw LifelineAlreadyUsedException
        assertThrows(LifelineAlreadyUsedException.class, () -> service.useSwitchQuestion(7, backups));
    }

    @Test
    void testFiftyFiftyDoesNotLeakAfterSwitchQuestion() {
        Question switchedQuestion = new Question("Switched?", new String[]{"A", "B", "C", "D"}, 2);
        List<Question> backups = List.of(switchedQuestion, switchedQuestion, switchedQuestion);

        // Use 50:50 on the original question, then switch to a brand-new Question object
        service.useFiftyFifty(question);
        Question active = service.useSwitchQuestion(2, backups);

        // Parse audience votes on the switched question to verify old hiddenIndices don't carry over
        String audienceResult = service.useAskTheAudience(active, 2);
        String[] parts = audienceResult.split(" \\| ");
        int total = 0;
        for (String part : parts) {
            total += Integer.parseInt(part.substring(3, part.length() - 1));
        }
        assertEquals(100, total); // all 4 options on the new question remain active and sum to 100%
    }

    // --- Validation & Reset ---
    @Test
    void testInvalidInputs() {
        List<Question> tooFewBackups = List.of(question, question);

        // assertAll runs every check even if an earlier one fails, reporting all failures together
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.useFiftyFifty(null)), // rejects null question
                () -> assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(null, 0)), // rejects null question
                () -> assertThrows(IllegalArgumentException.class, () -> service.usePhoneAFriend(question, -1)), // rejects negative question index
                () -> assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(null, 0)), // rejects null question
                () -> assertThrows(IllegalArgumentException.class, () -> service.useAskTheAudience(question, 15)), // rejects index >= 15 (valid is 0-14)
                () -> assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(0, null)), // rejects null backup list
                () -> assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(0, tooFewBackups)), // rejects backup list with fewer than 3 questions
                () -> assertThrows(IllegalArgumentException.class, () -> service.useSwitchQuestion(-1, List.of(question, question, question))) // rejects out-of-range index
        );
    }

    @Test
    void testReset() {
        List<Question> backups = List.of(question, question, question);

        // Consume all 4 lifelines first
        service.useFiftyFifty(question);
        service.usePhoneAFriend(question, 0);
        service.useAskTheAudience(question, 0);
        service.useSwitchQuestion(0, backups);

        service.reset();

        assertFalse(service.isFiftyFiftyUsed()); // 50:50 flag reset to unused
        assertFalse(service.isPhoneAFriendUsed()); // Phone a Friend flag reset to unused
        assertFalse(service.isAskTheAudienceUsed()); // Ask the Audience flag reset to unused
        assertFalse(service.isSwitchTheQuestionUsed()); // Switch the Question flag reset to unused

        // Confirm none of the lifelines throw LifelineAlreadyUsedException when used again in a new game
        assertDoesNotThrow(() -> {
            service.useFiftyFifty(question);
            service.usePhoneAFriend(question, 0);
            service.useAskTheAudience(question, 0);
            service.useSwitchQuestion(0, backups);
        });
    }
}