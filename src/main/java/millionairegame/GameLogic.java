package millionairegame;
import java.util.List;

public class GameLogic {
    private List<Question> questions;
    private List<Question> backupQuestions;
    private int currentQuestionIndex;
    public static final int[] PRIZE_LADDER = {100, 200, 300, 500,
                                              1000, 2000, 4000, 8000, 16000, 32000,
                                              64000, 125000, 250000, 500000, 1000000};

    public GameLogic() throws InvalidQuestionException { //constructor
        this.questions = QuestionBank.loadQuestions();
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
}
