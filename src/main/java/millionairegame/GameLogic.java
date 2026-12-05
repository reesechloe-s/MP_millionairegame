package millionairegame;
import java.util.List;
import java.util.ArrayList;

public class GameLogic {
    private final List<Question> questions;
    private final List<Question> backupQuestions;
    private int currentQuestionIndex;
    public static final int[] PRIZE_LADDER = {100, 200, 300, 500,
                                              1000, 2000, 4000, 8000, 16000, 32000,
                                              64000, 125000, 250000, 500000, 1000000};

    public GameLogic() throws InvalidQuestionException { //constructor
        this.questions = new ArrayList<>(QuestionBank.loadQuestions());
        this.currentQuestionIndex = 0;
        this.backupQuestions = QuestionBank.loadBackupQuestions();
    }

    public Question getCurrentQuestion() {
        return questions.get(currentQuestionIndex);
    }

    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    public boolean checkAnswer(int chosenIndex) {
       return chosenIndex == getCurrentQuestion().getCorrectAnsIndex();

    }

    public void replaceCurrentQuestion(Question newQuestion) {
        questions.set(currentQuestionIndex, newQuestion);
    }

    public List<Question> getBackupQuestions() {
        return backupQuestions;
    }

    public boolean hasNextQuestion() {
        return currentQuestionIndex < questions.size() - 1;
    }

    public void advanceToNextQuestion() {
        if (hasNextQuestion()) {
            currentQuestionIndex++;
        }

    }

    public int getSafePrize() {
        if (currentQuestionIndex < 5) {
            return 0;
        }
        else if (currentQuestionIndex < 10) {
            return 1000;
        } else {
            return 32000;
        }
    }

    public int getCurrentPrize() {
        if (currentQuestionIndex == 0) {
            return 0;
        }
        return PRIZE_LADDER[currentQuestionIndex - 1];
    }
    //helper function so it's easier to get the top prize
    public int getTopPrize() {
        return PRIZE_LADDER[14];
    }
}
