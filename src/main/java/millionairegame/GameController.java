package millionairegame;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
/**
 * Controls the main gameplay screen (Game.fxml), connecting user interactions
 * to GameLogic and LifelineService while managing UI feedback, prize ladder
 * highlighting, animations, and the Ask the Audience bar chart.
 */

public class GameController {
    private GameLogic gameLogic;
    private LifelineService lifelineService;

    //animations
    private ScaleTransition ladderPulse;
    private Node pulsedRow;
    private Timeline timeline;
    private PauseTransition callAFriendPause;

    //initialize all components
    @FXML public Button fiftyfiftyButton;
    @FXML public Button phoneAFriendButton;
    @FXML public Button asktheAudienceButton;
    @FXML public Button switchQuestionButton;
    @FXML public Button playAgainButton;
    @FXML public Button chooseAButton;
    @FXML public Button chooseBButton;
    @FXML public Button chooseCButton;
    @FXML public Button chooseDButton;
    @FXML public Label lifelineResultLabel;
    @FXML public Label questionLabel;
    @FXML public VBox prizeLadderBox;
    @FXML public BarChart<String, Number> audienceChart;

    //initialize new game
    @FXML public void initialize() {

        try {
            gameLogic = new GameLogic();
            lifelineService = new LifelineService();
            lifelineService.reset();
            loadCurrentQuestion();
        } catch (InvalidQuestionException e) {
            questionLabel.setText(e.getMessage());

        }
    }

    /**
     * Loads the current question and answer choices, resets button styles/animations (even hides the bar chart),
     * and highlights the active row on the prize ladder.
     */

    private void loadCurrentQuestion() {
        //stop typewriter effect so it doesnt overwrite new questions
        stopTypewriter();

        //hide and clear the ask the audience chart on every question
        if (audienceChart != null) {
            audienceChart.setVisible(false);
            audienceChart.setManaged(false);
            audienceChart.getData().clear();
        }

        Question q = gameLogic.getCurrentQuestion();
        String[] choices = q.getChoices();

        questionLabel.setText("Q" + (gameLogic.getCurrentQuestionIndex() + 1) + ": " + q.getQuestionText());
        lifelineResultLabel.setText("");

        Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};
        String[] letters = {"A: ", "B: ", "C: ", "D: "};

        //show and reset questions for each item
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText(letters[i] + choices[i]); // display choices on the answer buttons
            answerButtons[i].setVisible(true); //show buttons on screen
            answerButtons[i].setDisable(false); //button can be clicked
            answerButtons[i].getStyleClass().removeAll("correct", "wrong", "locked");
        }

        //pulse
        ladderPulse();
        int prizeLadderIndex = 14 - gameLogic.getCurrentQuestionIndex();
        for (int i = 0; i < prizeLadderBox.getChildren().size(); i++) { //as long as still smaller than prize ladder
            var row = prizeLadderBox.getChildren().get(i);
            row.getStyleClass().remove("active-prize-row");
            if (i == prizeLadderIndex) {
                row.getStyleClass().add("active-prize-row");
                startLadderPulse(row);
            }
        }
    }

    /**
     * Evaluates the player's answer, applies correct/wrong visual feedback thru color and animation,
     * and pauses briefly before advancing to the next question or ending the game.
     *
     * @param chosenIndex zero-based index (0 - 3) of the clicked answer button
     */

    private void handleAnswer(int chosenIndex) {
        Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};
        String[] letters = {"A: ", "B: ", "C: ", "D: "};

        for (int i = 0; i < 4; i++) {
            answerButtons[i].setDisable(true); // so user cant spam click
        }

        boolean isRight = gameLogic.checkAnswer(chosenIndex);
        if (isRight) {
            answerButtons[chosenIndex].getStyleClass().add("correct");
        } else {
            answerButtons[chosenIndex].getStyleClass().add("wrong");
            answerButtons[gameLogic.getCurrentQuestion().getCorrectAnsIndex()].getStyleClass().add("correct");
            shakeNode(answerButtons[chosenIndex]);
        }

        //create a pause transition so it doesn't run all at once
        PauseTransition pause = new PauseTransition(Duration.seconds(2.0));
        //when transition finishes
        pause.setOnFinished(event -> {
            if (isRight) {
                if (gameLogic.hasNextQuestion()) {
                    gameLogic.advanceToNextQuestion(); // if right answer, move on to next question
                    loadCurrentQuestion();
                } else {
                    ladderPulse();
                    endGame(true, gameLogic.getTopPrize()); //when winner
                }
            } else {
                ladderPulse();
                endGame(false, gameLogic.getSafePrize()); //when player does not reach end
            }
        });
        pause.play();

    }

    //animation helpers

    //shakes node to indicate wrong answer
    private void shakeNode(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0);
        shake.setByX(8);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> node.setTranslateX(0));
        shake.play();
    }

    //gently pulses to indicate the row we are on
    private void startLadderPulse(Node row) {
        pulsedRow = row;
        ladderPulse = new ScaleTransition(Duration.millis(600), row);
        ladderPulse.setFromX(1.0);
        ladderPulse.setFromY(1.0);
        ladderPulse.setToX(1.04);
        ladderPulse.setToY(1.06);
        ladderPulse.setCycleCount(Animation.INDEFINITE);
        ladderPulse.setAutoReverse(true);
        ladderPulse.play();
    }

    private void ladderPulse() {
        if (ladderPulse != null) {
            ladderPulse.stop();
            ladderPulse = null;
        }
        if (pulsedRow != null) {
            pulsedRow.setScaleX(1.0); //reset the size of the row
            pulsedRow.setScaleY(1.0);
            pulsedRow = null;
        }
    }

    //reveals text char by char to simulate a phone call response
    private void typewriterEffect(String fullText) {
        stopTypewriter();
        lifelineResultLabel.setText("");

        final int[] index = {0};
        timeline = new Timeline(new KeyFrame(Duration.millis(25), e -> {
            if (index[0] < fullText.length()) {
                lifelineResultLabel.setText(fullText.substring(0, index[0] + 1));
                index[0]++;
            } else {
                timeline.stop();
            }
        }));
        timeline.setCycleCount(fullText.length());
        timeline.play();
    }

    private void stopTypewriter() {
        if (callAFriendPause != null) {
            callAFriendPause.stop();
            callAFriendPause = null;
        }
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }


    //use helper function so that logic is not redundant
    @FXML public void chooseA() {handleAnswer(0);}
    @FXML public void chooseB() {handleAnswer(1);}
    @FXML public void chooseC() {handleAnswer(2);}
    @FXML public void chooseD() {handleAnswer(3);}

    //removes two wrong answers
    @FXML public void useFiftyFifty() {
        try {
            int[] hideIndices = lifelineService.useFiftyFifty(gameLogic.getCurrentQuestion());
            Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};

            answerButtons[hideIndices[0]].setVisible(false);
            answerButtons[hideIndices[1]].setVisible(false);
            fiftyfiftyButton.setDisable(true); // so that they cant reuse the fifty-fifty button
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    @FXML public void usePhoneAFriend() {
        try {
            String hint = lifelineService.usePhoneAFriend(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );
            phoneAFriendButton.setDisable(true); // so that they cannot use the button again
            stopTypewriter(); //for animation
            lifelineResultLabel.setText("Calling a friend...");
            callAFriendPause = new PauseTransition(Duration.seconds(1.0));
            callAFriendPause.setOnFinished(e -> typewriterEffect(hint));
            callAFriendPause.play();

        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    //simulated audience percentage since there is no actual live audience
    @FXML public void useAskTheAudience() {
        try {
            String stats = lifelineService.useAskTheAudience(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );

            // display the audience chart
            int[] percentages = parseAudiencePercentages(stats); //turn string to integer so that we can present in the bar chart
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            String[] letters = {"A", "B", "C", "D"};
            for (int i = 0; i < 4; i++) {
                series.getData().add(new XYChart.Data<>(letters[i], percentages[i]));
            }

            if (audienceChart != null) {
                audienceChart.getData().clear();
                audienceChart.getData().add(series);
                audienceChart.setVisible(true);
                audienceChart.setManaged(true);
            }

            lifelineResultLabel.setText(stats);
            asktheAudienceButton.setDisable(true);
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    //helper function to turn stats into integers
    private int[] parseAudiencePercentages(String stats) {
        int[] numbers = new int[4];
        String[] parts = stats.split("\\|");
        for (int i = 0; i < Math.min(4, parts.length); i++) { // so that it doesnt throw an array out of bounds exception
            String digits = parts[i].replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                numbers[i] = Integer.parseInt(digits);
            }
        }
        return numbers;
    }
    /** swaps current question with an equally difficult question*/
    @FXML public void useSwitchQuestion() {
        try {
            Question replace = lifelineService.useSwitchQuestion(gameLogic.getCurrentQuestionIndex(), gameLogic.getBackupQuestions());
            gameLogic.replaceCurrentQuestion(replace);
            loadCurrentQuestion(); //refresh
            switchQuestionButton.setDisable(true);
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }


    @FXML public void playAgain() { //resets the buttons as well so they can play again
        try {
            stopTypewriter();
            gameLogic = new GameLogic();
            lifelineService.reset();
            fiftyfiftyButton.setDisable(false);
            phoneAFriendButton.setDisable(false);
            asktheAudienceButton.setDisable(false);
            switchQuestionButton.setDisable(false);
            loadCurrentQuestion();

        } catch (InvalidQuestionException e) {
            e.printStackTrace();

        }
    }
    //load ending screen
    private void endGame(boolean isWinner, int finalPrize) {
        try {
            EndController endController = Main.switchScene("End.fxml");
            endController.setResults(isWinner, finalPrize);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }






}
