package millionairegame;

import java.util.List;
import java.util.Random;

/**
 * Handles the four lifelines (50:50, Phone a Friend, Ask the Audience, Switch the Question)
 * and tracks whether each lifeline has already been used in the current game.
 * Phone a Friend and Ask the Audience are more accurate on easy questions and less accurate on hard ones.
 * Both also respect 50:50: once two choices are hidden, they never point at (or give votes to) a hidden choice.
 */

public class LifelineService {
    private final Random random = new Random();
    private boolean fiftyFiftyUsed = false;
    private boolean phoneAFriendUsed = false;
    private boolean askTheAudienceUsed = false;
    private boolean switchTheQuestionUsed = false;

    // track the specific question where 50:50 was used, along with the two hidden choices
    private Question fiftyFiftyQuestion = null;
    private int[] hiddenIndices = new int[0];

    // Settings per difficulty tier. Each array has 3 slots:
    // slot 0 = easy (Q1 - Q5), slot 1 = medium (Q6 - Q10), slot 2 = hard (Q11 - Q15)

    // Ask the Audience: randomized accuracy range per tier
    private static final double[] MIN_AUDIENCE_ACCURACY = {0.85, 0.65, 0.45};
    private static final double[] MAX_AUDIENCE_ACCURACY = {0.95, 0.80, 0.60};
    private static final double MIN_ACCURACY_TWO_CHOICES = 0.70; // used after 50:50 removes two choices (e.g. bumps hard tier accuracy from 0.45 up to 0.70)

    // Ask the Audience: randomized leader % range per tier
    private static final int[] MIN_LEADER_SHARE = {55, 45, 35};
    private static final int[] MAX_LEADER_SHARE = {85, 72, 60};
    private static final int[] MIN_LEADER_SHARE_TWO_CHOICES = {65, 58, 52};
    private static final int[] MAX_LEADER_SHARE_TWO_CHOICES = {92, 82, 74};

    // Phone a Friend: randomized accuracy & confidence range per tier
    // (1 person is slightly less accurate than a whole studio audience)
    private static final double[] MIN_FRIEND_ACCURACY = {0.80, 0.60, 0.40};
    private static final double[] MAX_FRIEND_ACCURACY = {0.90, 0.75, 0.58};
    private static final double MIN_FRIEND_ACCURACY_TWO_CHOICES = 0.65;

    // Friend's stated confidence % when right
    private static final int[] MIN_FRIEND_CONFIDENCE = {70, 55, 40};
    private static final int[] MAX_FRIEND_CONFIDENCE = {95, 80, 65};

    /**
     * Eliminates two incorrect choices and records which question where 50:50 was applied to.
     *
     * @param question the current question
     * @return an array of two choice indices (0 - 3) to hide in the UI
     */
    public int[] useFiftyFifty(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (fiftyFiftyUsed) {
            throw new LifelineAlreadyUsedException("50:50 lifeline is already used.");
        }
        fiftyFiftyUsed = true;

        // gather the 3 incorrect indices
        int[] wrongAnsIndices = new int[3];
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (i != question.getCorrectAnsIndex()) {
                wrongAnsIndices[count++] = i;
            }
        }

        // randomly pick 1 wrong choice to keep visible, and mark the other 2 to hide
        int keepWrong = random.nextInt(3);
        int[] toHide = new int[2];
        int hideCount = 0;
        for (int i = 0; i < 3; i++) {
            if (i != keepWrong) {
                toHide[hideCount++] = wrongAnsIndices[i];
            }
        }

        // Track this question so Phone a Friend / Ask the Audience know to ignore hiddenIndices
        // and won't carry them over if Switch the Question later loads a new Question object
        fiftyFiftyQuestion = question;
        hiddenIndices = toHide;
        return toHide;
    }

    /**
     * The friend picks an answer. The easier the question, the more likely the friend is right.
     * Accuracy is decided first before rolling stated confidence so a wrong guess never sounds overly certain.
     *
     * @param question the current question
     * @param currentQuestionIndex zero-based index of the current question (0 - 14), used to find the tier
     */
    public String usePhoneAFriend(Question question, int currentQuestionIndex) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (phoneAFriendUsed) {
            throw new LifelineAlreadyUsedException("Phone a friend already used.");
        }
        // get the tier before marking the lifeline as used, so an invalid index doesn't waste the lifeline
        int tier = getTier(currentQuestionIndex);
        phoneAFriendUsed = true;

        int[] visible = getVisibleIndices(question); // 4 choices normally, 2 after 50:50

        // 1. Roll randomized accuracy within the tier's range, then decide whether the friend gets it right
        double minAcc = MIN_FRIEND_ACCURACY[tier];
        if (visible.length == 2) {
            minAcc = Math.max(minAcc, MIN_FRIEND_ACCURACY_TWO_CHOICES);
        }
        double accuracy = minAcc + random.nextDouble() * (MAX_FRIEND_ACCURACY[tier] - minAcc);
        int indexChosenByFriend = pickIndexWithChance(question.getCorrectAnsIndex(), visible, accuracy);

        // 2. Roll confidence within the tier's range (if wrong, cap at 30%-55% so they sound hesitant)
        int minConf = MIN_FRIEND_CONFIDENCE[tier];
        int maxConf = MAX_FRIEND_CONFIDENCE[tier];
        // if wrong, capped at 30%-55% so they sound unsure (to avoid scenario when they are wrong, but they said they are very sure)
        if (indexChosenByFriend != question.getCorrectAnsIndex()) {
            minConf = 30;
            maxConf = 55;
        }
        int confidence = minConf + random.nextInt(maxConf - minConf + 1);

        char[] letters = {'A', 'B', 'C', 'D'};
        String answerText = letters[indexChosenByFriend] + ": " + question.getChoices()[indexChosenByFriend];

        return "Your friend chose " + answerText + ", and is " + confidence + "% sure.";
    }

    /**
     * Shows how the audience voted. Their accuracy depends on the difficulty tier of the question.
     *
     * @param question the current question
     * @param currentQuestionIndex zero-based index of the current question (0 - 14), used to find the tier
     */
    public String useAskTheAudience(Question question, int currentQuestionIndex) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (askTheAudienceUsed) {
            throw new LifelineAlreadyUsedException("Ask the audience has already been used.");
        }
        // get the tier before marking the lifeline as used, so an invalid index doesn't waste the lifeline
        int tier = getTier(currentQuestionIndex);
        askTheAudienceUsed = true;

        int[] visible = getVisibleIndices(question); // 4 choices normally, 2 after 50:50
        boolean twoChoicesLeft = (visible.length == 2);

        // 1. Roll randomized accuracy within the tier's range, then decide whether the crowd favors the right answer
        double minAcc = MIN_AUDIENCE_ACCURACY[tier];
        if (twoChoicesLeft) {
            minAcc = Math.max(minAcc, MIN_ACCURACY_TWO_CHOICES);
        }
        double accuracy = minAcc + random.nextDouble() * (MAX_AUDIENCE_ACCURACY[tier] - minAcc);
        int majorityAnsIndex = pickIndexWithChance(question.getCorrectAnsIndex(), visible, accuracy);

        // 2. Roll leader % within the tier's range (if wrong, keep the crowd visibly split)
        int minShare = twoChoicesLeft ? MIN_LEADER_SHARE_TWO_CHOICES[tier] : MIN_LEADER_SHARE[tier];
        int maxShare = twoChoicesLeft ? MAX_LEADER_SHARE_TWO_CHOICES[tier] : MAX_LEADER_SHARE[tier];
        if (majorityAnsIndex != question.getCorrectAnsIndex()) {
            minShare = twoChoicesLeft ? 51 : 30;
            maxShare = twoChoicesLeft ? 58 : 45;
        }
        int majorityPercentage = minShare + random.nextInt(maxShare - minShare + 1);

        // 3. Collect the other shown choices (3 normally, 1 after 50:50)
        int[] others = new int[visible.length - 1];
        int otherCount = 0;
        for (int j : visible) {
            if (j != majorityAnsIndex) {
                others[otherCount++] = j;
            }
        }

        // 4. Split the leftover votes among them (none can reach the majority's share)
        int[] shares;
        if (others.length == 3) {
            shares = splitRemainingVotes(100 - majorityPercentage, majorityPercentage - 1);
        } else {
            shares = new int[]{100 - majorityPercentage}; // only one other choice left, it gets everything else
        }

        // 5. Put the numbers into the A/B/C/D slots (hidden choices stay at 0)
        int[] percentages = new int[4];
        percentages[majorityAnsIndex] = majorityPercentage;
        for (int i = 0; i < others.length; i++) {
            percentages[others[i]] = shares[i];
        }

        return "A: " + percentages[0] + "% | B: " + percentages[1] + "% | C: " + percentages[2] + "% | D: " + percentages[3] + "%";
    }

    // --- PRIVATE HELPER FUNCTIONS ---
    // returns the choices that are still shown: all 4, or the 2 left after 50:50 was used on this question
    private int[] getVisibleIndices(Question question) {
        boolean fiftyFiftyApplies = (question == fiftyFiftyQuestion);
        int[] visible = new int[fiftyFiftyApplies ? 2 : 4];
        int count = 0;
        for (int i = 0; i < 4; i++) {
            boolean hidden = fiftyFiftyApplies && (i == hiddenIndices[0] || i == hiddenIndices[1]);
            if (!hidden) {
                visible[count++] = i;
            }
        }
        return visible;
    }

    // returns the correct index with the given chance (0.0 - 1.0), otherwise a random WRONG index that is still shown
    private int pickIndexWithChance(int correctIndex, int[] visible, double chance) {
        if (random.nextDouble() < chance) {
            return correctIndex;
        }
        int wrongPick = random.nextInt(visible.length - 1); // which of the shown wrong choices to pick (0-based)
        int seen = 0;
        for (int j : visible) {
            if (j != correctIndex) {
                if (seen == wrongPick) {
                    return j;
                }
                seen++;
            }
        }
        return correctIndex; // never reached: there is always at least one shown wrong choice
    }

    // splits `total` votes into 3 shuffled shares that add up to exactly `total`, with no share above `cap`
    private int[] splitRemainingVotes(int total, int cap) {
        int[] shares = new int[3];
        // retry until every share is within the cap (always ends quickly: the cap is at least 29 while total is at most 70)
        do {
            shares[0] = random.nextInt(total + 1);
            shares[1] = random.nextInt(total - shares[0] + 1);
            shares[2] = total - shares[0] - shares[1]; // takes whatever is left, so the total is exact
        } while (shares[0] > cap || shares[1] > cap || shares[2] > cap);

        // shuffle so no letter is systematically favored for the runner-up spot
        for (int i = shares.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = shares[i];
            shares[i] = shares[j];
            shares[j] = temp;
        }
        return shares;
    }

    // converts a zero-based question index into its difficulty tier (used by the lifelines)
    // 0 = easy (Q1 - Q5), 1 = medium (Q6 - Q10), 2 = hard (Q11 - Q15)
    private int getTier(int currentQuestionIndex) {
        if (currentQuestionIndex < 0 || currentQuestionIndex >= 15) {
            throw new IllegalArgumentException("Question index must be between 0 and 14.");
        }
        if (currentQuestionIndex <= 4) {
            return 0; // easy
        } else if (currentQuestionIndex <= 9) {
            return 1; // medium
        } else {
            return 2; // hard
        }
    }

    /**
     * Replaces the current question with a tier-matched backup question.
     *
     * @param currentQuestionIndex zero-based index of the current question (0 - 14), used to match difficulty tier
     * @param backupQuestions list of 3 tier-matched backup questions (easy, medium, hard)
     * @return the replacement Question for the current tier
     * @throws LifelineAlreadyUsedException if Switch the Question has already been used
     */
    public Question useSwitchQuestion(int currentQuestionIndex, List<Question> backupQuestions) {
        if (switchTheQuestionUsed) {
            throw new LifelineAlreadyUsedException("Switch the question has already been used.");
        }
        int tierIndex = getTier(currentQuestionIndex); // also validates that the index is between 0 and 14
        if (backupQuestions == null || backupQuestions.size() < 3) {
            throw new IllegalArgumentException("Backup questions must contain 3 questions.");
        }

        switchTheQuestionUsed = true;

        // match backup question to current difficulty tier
        Question replacement = backupQuestions.get(tierIndex);
        if (replacement == null) {
            throw new IllegalArgumentException("Backup question cannot be null.");
        }
        return replacement;
    }

    // resets all lifelines for a new game
    public void reset() {
        fiftyFiftyUsed = false;
        phoneAFriendUsed = false;
        askTheAudienceUsed = false;
        switchTheQuestionUsed = false;
        fiftyFiftyQuestion = null;
        hiddenIndices = new int[0];
    }

    public boolean isFiftyFiftyUsed() {
        return fiftyFiftyUsed;
    }

    public boolean isPhoneAFriendUsed() {
        return phoneAFriendUsed;
    }

    public boolean isAskTheAudienceUsed() {
        return askTheAudienceUsed;
    }

    public boolean isSwitchTheQuestionUsed() {
        return switchTheQuestionUsed;
    }
}
