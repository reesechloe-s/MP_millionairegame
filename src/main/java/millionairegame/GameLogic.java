package millionairegame;
import java.util.List;
import java.util.ArrayList;

/**
 * Manages the core state and rules of a "Who Wants to Be a Millionaire?" session,
 * including the 15-question progression, answer validation, backup question swapping,
 * and standard/safe-level prize calculations.
 */

public class GameLogic {
    private final List<Question> questions; //15 question list for the current playthrough
    private final List<Question> backupQuestions; //backup question for the Switch Question lifeline
    private int currentQuestionIndex; //tracker for current question
    //prize values as an int array
    public static final int[] PRIZE_LADDER = {100, 200, 300, 500,
                                              1000, 2000, 4000, 8000, 16000, 32000,
                                              64000, 125000, 250000, 500000, 1000000};


    /**
     * Initializes a new game by loading the main 15-question set and the 3 tier-matched backup questions.
     *
     * @throws InvalidQuestionException if the question bank fails validation
     */
    public GameLogic() throws InvalidQuestionException { //constructor
        this.questions = new ArrayList<>(QuestionBank.loadQuestions());
        this.currentQuestionIndex = 0;
        this.backupQuestions = QuestionBank.loadBackupQuestions();
    }

    //returns the current question
    public Question getCurrentQuestion() {
        return questions.get(currentQuestionIndex);
    }

    //returns INDEX of the current question
    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    /**
     * Checks whether the player's selected choice matches the current question's correct answer.
     *
     * @param chosenIndex zero-based index (0 - 3) of the selected answer
     * @return true if the answer is correct, false otherwise
     */
    public boolean checkAnswer(int chosenIndex) {
       return chosenIndex == getCurrentQuestion().getCorrectAnsIndex();

    }

    //when the switch question in lifeline is used, swaps the active question without altering currentQuestionIndex
    public void replaceCurrentQuestion(Question newQuestion) {
        questions.set(currentQuestionIndex, newQuestion);
    }

    //returns the list of the backup question
    public List<Question> getBackupQuestions() {
        return backupQuestions;
    }

    // returns true if there is at least one more question remaining after the current one, this is to determine if we will move on to the next ques
    public boolean hasNextQuestion() {
        return currentQuestionIndex < questions.size() - 1;
    }

    //go to next question if hasNextQuestion() returns true
    public void advanceToNextQuestion() {
        if (hasNextQuestion()) {
            currentQuestionIndex++;
        }

    }

    /**
     * Calculates the guaranteed payout when a player answers incorrectly,
     * falling back to the last passed safe haven.
     * @return safe haven prize amount
     */
    public int getSafePrize() {
        if (currentQuestionIndex < 5) {
            return 0; //if q1-q5 is answered incorrectly, player gets nothing
        }
        else if (currentQuestionIndex < 10) {
            return 1000; //got past q5 but missed q6-q10
        } else {
            return 32000; //cleared q10 but missed q11-q15
        }
    }

    //helper function so it's easier to get the top prize
    public int getTopPrize() {
        return PRIZE_LADDER[14];
    }
}
