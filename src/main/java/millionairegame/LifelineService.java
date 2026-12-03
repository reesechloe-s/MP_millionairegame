package millionairegame;

import java.util.List;
import java.util.Random;

/**
 * Handles the four lifelines (50:50, Phone a friend, ask the audience, switch the question)
 * and tracks whether each lifeline has already been used in the current game.
 *
 * Phone a Friend and Ask the Audience are more accurate on easy questions and less accurate on hard ones.
 * Both also respect 50:50: once two choices are hidden, they never point at (or give votes to) a hidden choice.
 */
public class LifelineService {
    private final Random random = new Random();
    private boolean fiftyFiftyUsed = false;
    private boolean phoneAFriendUsed = false;
    private boolean askTheAudienceUsed = false;
    private boolean switchTheQuestionUsed = false;

    // Remembers which choices 50:50 hid, and for which question.
    // Compared by reference (==), so the controller must pass the same Question object to every lifeline.
    private Question fiftyFiftyQuestion = null;
    private int[] hiddenIndices = new int[0];

    // used by the one-argument versions of the lifelines, which don't know the question number: assume medium
    private static final int DEFAULT_QUESTION_INDEX = 7;

    // Settings per difficulty tier. Each array has 3 slots:
    // slot 0 = easy (Q1 - Q5), slot 1 = medium (Q6 - Q10), slot 2 = hard (Q11 - Q15)

    // Ask the Audience: chance the crowd favors the correct answer
    private static final double[] MIN_AUDIENCE_ACCURACY = {0.80, 0.65, 0.45};
    private static final double[] MAX_AUDIENCE_ACCURACY = {0.90, 0.80, 0.65};
    // Ask the Audience: % of votes the favored choice gets, when all 4 choices are still shown
    private static final int[] MIN_LEADER_SHARE = {55, 45, 35};
    private static final int[] MAX_LEADER_SHARE = {80, 70, 55};

    // After 50:50 only 2 choices remain, so the numbers change:
    // the crowd should beat a coin flip, and the favored choice needs more than 50% to be the leader
    private static final double MIN_ACCURACY_TWO_CHOICES = 0.60;
    private static final int[] MIN_LEADER_SHARE_TWO_CHOICES = {65, 58, 52};
    private static final int[] MAX_LEADER_SHARE_TWO_CHOICES = {90, 80, 70};

    // Phone a Friend: how sure the friend is (in %). This is also the real chance the friend is right.
    private static final int[] MIN_FRIEND_CONFIDENCE = {70, 50, 35};
    private static final int[] MAX_FRIEND_CONFIDENCE = {95, 80, 65};
    private static final int MIN_FRIEND_CONFIDENCE_TWO_CHOICES = 50; // with 2 choices, never worse than a coin flip

    public int[] useFiftyFifty(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (fiftyFiftyUsed) {
            throw new LifelineAlreadyUsedException("50:50 lifeline is already used.");
        }
        fiftyFiftyUsed = true;

        // gather incorrect indices
        int[] wrongAnsIndices = new int[3]; // create a new array with 3 slots for the 3 wrong ans
        int count = 0; // track how many indices found so far (for the loop)
        for (int i = 0; i < 4; i++) { // loop through all the 4 ans indices
            if (i != question.getCorrectAnsIndex()) { // if this index is not the correct one,
                wrongAnsIndices[count++] = i; // add it to current slot
            }
        }

        // wrong ans to keep vs to hide
        int keepWrong = random.nextInt(3); // randomly pick 1 of the 3 wrong ans to keep
        int[] toHide = new int[2]; // create a new array for hiding 2 of the wrong ans
        int hideCount = 0;
        for (int i = 0; i < 3; i++) {
            if (i != keepWrong) { // if the index is not the one to keep
                toHide[hideCount++] = wrongAnsIndices[i]; // grab the actual wrong choice index stored in that slot
            }
        }

        // remember what was hidden so the other lifelines don't use those choices
        fiftyFiftyQuestion = question;
        hiddenIndices = toHide;
        return toHide;
    }

    // Fallback for callers that only pass the question (matches the original agreed method list).
    // It can't know the tier, so it assumes a medium question. Prefer the 2-argument version below.
    public String usePhoneAFriend(Question question) {
        return usePhoneAFriend(question, DEFAULT_QUESTION_INDEX);
    }

    /**
     * The friend picks an answer. The easier the question, the more sure (and the more likely correct) the friend is.
     * The friend only picks from the choices still shown, and the confidence % shown is the real chance of being right.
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
        // get the tier BEFORE marking the lifeline as used, so a bad index doesn't waste the lifeline
        int tier = getTier(currentQuestionIndex);
        phoneAFriendUsed = true;

        int[] visible = getVisibleIndices(question); // 4 choices normally, 2 after 50:50

        // how sure the friend is, inside the tier's range
        int minConfidence = MIN_FRIEND_CONFIDENCE[tier];
        if (visible.length == 2) {
            minConfidence = Math.max(minConfidence, MIN_FRIEND_CONFIDENCE_TWO_CHOICES);
        }
        int confidence = minConfidence + random.nextInt(MAX_FRIEND_CONFIDENCE[tier] - minConfidence + 1);

        int indexChosenByFriend = pickIndexWithChance(question.getCorrectAnsIndex(), visible, confidence / 100.0);

        char[] letters = {'A', 'B', 'C', 'D'};
        String answerText = letters[indexChosenByFriend] + ": " + question.getChoices()[indexChosenByFriend];

        return "Your friend chose " + answerText + ", and is " + confidence + "% sure.";
    }

    // Fallback for callers that only pass the question (matches the original agreed method list).
    // It can't know the tier, so it assumes a medium question. Prefer the 2-argument version below.
    public String useAskTheAudience(Question question) {
        return useAskTheAudience(question, DEFAULT_QUESTION_INDEX);
    }

    /**
     * Shows how the audience voted. Their accuracy depends on the difficulty tier of the question:
     * the easier the question, the more likely the crowd favors the correct answer.
     *
     * Behavior:
     * - The favored answer is the correct one with the tier's accuracy (ex: easy = 80-90%), otherwise a wrong one.
     * - The favored answer always has the highest percentage (strictly higher than the others).
     * - The remaining votes are split among the other shown choices.
     * - Choices hidden by 50:50 get 0%.
     * - All four percentages add up to exactly 100%.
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
        // get the tier BEFORE marking the lifeline as used, so a bad index doesn't waste the lifeline
        int tier = getTier(currentQuestionIndex);
        askTheAudienceUsed = true;

        int[] visible = getVisibleIndices(question); // 4 choices normally, 2 after 50:50
        boolean twoChoicesLeft = (visible.length == 2);

        // 1. who does the crowd favor? (depends on the tier's accuracy)
        double minAccuracy = MIN_AUDIENCE_ACCURACY[tier];
        if (twoChoicesLeft) {
            minAccuracy = Math.max(minAccuracy, MIN_ACCURACY_TWO_CHOICES);
        }
        double accuracy = minAccuracy + random.nextDouble() * (MAX_AUDIENCE_ACCURACY[tier] - minAccuracy);
        int majorityAnsIndex = pickIndexWithChance(question.getCorrectAnsIndex(), visible, accuracy);

        // 2. how strongly do they favor it? (lower for harder tiers)
        int minShare = twoChoicesLeft ? MIN_LEADER_SHARE_TWO_CHOICES[tier] : MIN_LEADER_SHARE[tier];
        int maxShare = twoChoicesLeft ? MAX_LEADER_SHARE_TWO_CHOICES[tier] : MAX_LEADER_SHARE[tier];
        int majorityPercentage = minShare + random.nextInt(maxShare - minShare + 1);

        // 3. the other shown choices (3 normally, 1 after 50:50)
        int[] others = new int[visible.length - 1];
        int otherCount = 0;
        for (int i = 0; i < visible.length; i++) {
            if (visible[i] != majorityAnsIndex) {
                others[otherCount++] = visible[i];
            }
        }

        // 4. split the leftover votes among them (none can reach the majority's share)
        int[] shares;
        if (others.length == 3) {
            shares = splitRemainingVotes(100 - majorityPercentage, majorityPercentage - 1);
        } else {
            shares = new int[]{100 - majorityPercentage}; // only one other choice left, it gets everything else
        }

        // 5. put the numbers into the A/B/C/D slots (hidden choices stay at 0)
        int[] percentages = new int[4];
        percentages[majorityAnsIndex] = majorityPercentage;
        for (int i = 0; i < others.length; i++) {
            percentages[others[i]] = shares[i];
        }

        return "A: " + percentages[0] + "% | B: " + percentages[1] + "% | C: " + percentages[2] + "% | D: " + percentages[3] + "%";
    }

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
        for (int i = 0; i < visible.length; i++) {
            if (visible[i] != correctIndex) {
                if (seen == wrongPick) {
                    return visible[i];
                }
                seen++;
            }
        }
        return correctIndex; // never reached: there is always at least one shown wrong choice
    }

    // splits `total` votes into 3 shuffled shares that add up to exactly `total`, with no share above `cap`
    private int[] splitRemainingVotes(int total, int cap) {
        int[] shares = new int[3];
        // retry until every share is within the cap (always ends quickly: the cap is at least 34 while total is at most 65)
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