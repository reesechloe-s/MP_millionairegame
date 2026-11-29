package millionairegame;

import java.util.List;
import java.util.Random;

/**
 * Handles the four lifelines (50:50, Phone a friend, ask the audience, switch the question)
 * and tracks whether each lifeline has already been used in the current game.
 */
public class LifelineService {
    private final Random random = new Random();
    private boolean fiftyFiftyUsed = false;
    private boolean phoneAFriendUsed = false;
    private boolean askTheAudienceUsed = false;
    private boolean switchTheQuestionUsed = false;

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
        return toHide;
    }

    public String phoneAFriend(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (phoneAFriendUsed) {
            throw new LifelineAlreadyUsedException("Phone a friend already used.");
        }
        phoneAFriendUsed = true;

        // keep track of wrong answers to pick from if friend is incorrect
        int[] wrongAnsIndices = new int[3];
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (i != question.getCorrectAnsIndex()) {
                wrongAnsIndices[count++] = i;
            }
        }

        int friendCorrectnessChance = 30 + random.nextInt(56); // chance between 30 and 85%
        int roll = random.nextInt(100);

        int indexChosenByFriend;
        if (friendCorrectnessChance > roll) {
            indexChosenByFriend = question.getCorrectAnsIndex();
        } else {
            indexChosenByFriend = wrongAnsIndices[random.nextInt(3)];
        }

        char[] letters = {'A', 'B', 'C', 'D'};
        String answerText = letters[indexChosenByFriend] + ": " + question.getChoices()[indexChosenByFriend];

        return "Your friend chose " + answerText + ", which has " + friendCorrectnessChance + "% chance of being correct.";
    }

    public String askTheAudience(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        if (askTheAudienceUsed) {
            throw new LifelineAlreadyUsedException("Ask the audience has already been used.");
        }
        askTheAudienceUsed = true;

        int[] wrongAnsIndices = new int[3];
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (i != question.getCorrectAnsIndex()) {
                wrongAnsIndices[count++] = i;
            }
        }

        int majorityAnsIndex;
        if (random.nextDouble() < 0.80) {
            majorityAnsIndex = question.getCorrectAnsIndex(); // 80% chance audience chooses the right ans
        } else {
            majorityAnsIndex = wrongAnsIndices[random.nextInt(3)];
        }

        int[] otherIndices = new int[3];
        int otherCount = 0;
        for (int i = 0; i < 4; i++) {
            if (i != majorityAnsIndex) {
                otherIndices[otherCount++] = i; // if the audience gets fooled, majorityAnsIndex is a wrong ans, so the correct ans sits inside otherIndices
            }
        }

        int[] percentages = new int[4];
        int majorityPercentage = 45 + random.nextInt(26); // 45 to 70% as the majority percentage
        percentages[majorityAnsIndex] = majorityPercentage;

        // split the leftover percentage among the remaining 3 choices so total is always 100%
        int remaining = 100 - majorityPercentage;
        int share1 = random.nextInt(remaining + 1);
        int share2 = random.nextInt(remaining - share1 + 1);
        int share3 = remaining - share1 - share2;

        percentages[otherIndices[0]] = share1;
        percentages[otherIndices[1]] = share2;
        percentages[otherIndices[2]] = share3;

        return "A: " + percentages[0] + "% | B: " + percentages[1] + "% | C: " + percentages[2] + "% | D: " + percentages[3] + "%";
    }

    public Question useSwitchQuestion(int currentQuestionIndex, List<Question> backupQuestions) {
        if (switchTheQuestionUsed) {
            throw new LifelineAlreadyUsedException("Switch the question has already been used.");
        }
        if (currentQuestionIndex < 0 || currentQuestionIndex >= 15) {
            throw new IllegalArgumentException("Question index must be between 0 and 14.");
        }
        if (backupQuestions == null || backupQuestions.size() < 3) {
            throw new IllegalArgumentException("Backup questions must contain 3 questions.");
        }

        switchTheQuestionUsed = true;

        // match backup question to current difficulty tier
        int tierIndex;
        if (currentQuestionIndex <= 4) {
            tierIndex = 0; // easy (Q1 - Q5)
        } else if (currentQuestionIndex <= 9) {
            tierIndex = 1; // medium (Q6 - Q10)
        } else {
            tierIndex = 2; // hard (Q11 - Q15)
        }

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