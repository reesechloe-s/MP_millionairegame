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
 * highlighting, animations, sync with SoundManager, and the Ask the Audience bar chart.
 */

public class GameController {
    private GameLogic gameLogic;
    private LifelineService lifelineService; //to ensure that lifelines are used exactly once

    //animations
    private ScaleTransition ladderPulse; //pulse animation for the current row
    private Node pulsedRow; // reference to the currently pulsing VBox row so its scale can be reset cleanly
    private Timeline timeline; // char by char effect
    private PauseTransition callAFriendPause; //delay timer used to sync lifeline reveals with audio beats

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
    @FXML public Button muteButton;
    @FXML public Label lifelineResultLabel;
    @FXML public Label questionLabel;
    @FXML public VBox prizeLadderBox;
    @FXML public BarChart<String, Number> audienceChart;

    //initialize new game
    @FXML public void initialize() {
        SoundManager.playBgm("questions.mp3"); //start looping background track
        updateMuteButtonText(); //
        try {
            gameLogic = new GameLogic(); // load and validate the 15 main questions and 3 backup questions
            lifelineService = new LifelineService(); // instantiate lifeline state tracker
            lifelineService.reset();
            loadCurrentQuestion(); // fill Q1 text, choices, and highlight the first prize row
        } catch (InvalidQuestionException e) {
            questionLabel.setText(e.getMessage());

        }
    }
    // helper function for muting audio
    @FXML
    private void toggleMute() {
        SoundManager.toggleMute();
        updateMuteButtonText();
        if (!SoundManager.isMuted()) {
            SoundManager.playSfx("click.mp3");
        }
    }

    // function to update the Mute button from "Mute" to "Unmute" and vice versa.
    private void updateMuteButtonText() {
        if (muteButton != null) {
            muteButton.setText(SoundManager.isMuted() ? "Unmute" : "Mute");
        }
    }

    /**
     * Loads the current question and answer choices, resets button styles/animations (even hides the bar chart),
     * and highlights the active row on the prize ladder.
     */

    private void loadCurrentQuestion() {
        //stop typewriter effect so it doesn't overwrite new questions
        stopTypewriter();

        //hide and clear the ask the audience chart on every question
        if (audienceChart != null) {
            audienceChart.setVisible(false); //hide chart from rendering
            audienceChart.setManaged(false); // exclude chart from VBox
            audienceChart.getData().clear(); // reset the chart
        }

        Question q = gameLogic.getCurrentQuestion(); // fetch active Question object for the current tier
        String[] choices = q.getChoices(); //get choices or answer strings

        questionLabel.setText("Q" + (gameLogic.getCurrentQuestionIndex() + 1) + ": " + q.getQuestionText()); //format for questions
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
        ladderPulse(); //stop the previous tier's pulse and restore its default scale
        int prizeLadderIndex = 14 - gameLogic.getCurrentQuestionIndex();
        for (int i = 0; i < prizeLadderBox.getChildren().size(); i++) { //as long as still smaller than prize ladder
            var row = prizeLadderBox.getChildren().get(i);
            row.getStyleClass().remove("active-prize-row"); //clear gold highlight from non-active tiers
            if (i == prizeLadderIndex) {
                row.getStyleClass().add("active-prize-row"); //apply CSS gold highlight to the current tier
                startLadderPulse(row);
            }
        }
    }

    /**
     * Evaluates the player's answer, applies correct/wrong visual feedback via color and animation,
     * and pauses briefly before advancing to the next question or ending the game.
     *
     * @param chosenIndex zero-based index (0 - 3) of the clicked answer button
     */

    private void handleAnswer(int chosenIndex) {
        SoundManager.stopSfx(); // cancel any running lifeline audio/callback
        SoundManager.resumeBgm(); // ensure BGM resumes if player answered mid-lifeline pause
        stopTypewriter(); //halt lifeline text if there is one running

        Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setDisable(true); // prevent spam clicking
        }

        boolean isRight = gameLogic.checkAnswer(chosenIndex); //compare selected index against Question's correct index
        String resultSfx;

        if (isRight) {
            resultSfx = "correct.mp3"; //sound effect
            answerButtons[chosenIndex].getStyleClass().add("correct"); //highlight chosen button green via CSS
        } else {
            resultSfx = "wrong.mp3";
            answerButtons[chosenIndex].getStyleClass().add("wrong"); // highlight chosen wrong button red via CSS
            answerButtons[gameLogic.getCurrentQuestion().getCorrectAnsIndex()].getStyleClass().add("correct");
            shakeNode(answerButtons[chosenIndex]); //trigger horizontal shake feedback on the wrong button
        }

        // Advance only after correct.mp3 or wrong.mp3 finishes playing
        SoundManager.playTimedSfx(resultSfx, () -> {
            if (isRight) {
                if (gameLogic.hasNextQuestion()) {
                    gameLogic.advanceToNextQuestion();
                    loadCurrentQuestion();
                } else {
                    ladderPulse();
                    endGame(true, gameLogic.getTopPrize());
                }
            } else {
                ladderPulse();
                endGame(false, gameLogic.getSafePrize());
            }
        });
    }

    //ANIMATION HELPERS//

    //shakes node to indicate wrong answer
    private void shakeNode(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), node);
        shake.setFromX(0); //start at natural resting X coordinate
        shake.setByX(8);
        shake.setCycleCount(6); // 3 full back-and-forth shakes
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> node.setTranslateX(0)); //guarantee button snaps cleanly back to center
        shake.play();
    }

    //gently pulses to indicate the row we are on
    private void startLadderPulse(Node row) {
        pulsedRow = row; //store reference so ladderPulse() can reset this exact node later
        ladderPulse = new ScaleTransition(Duration.millis(600), row);
        ladderPulse.setFromX(1.0);
        ladderPulse.setFromY(1.0);
        ladderPulse.setToX(1.04);
        ladderPulse.setToY(1.06);
        ladderPulse.setCycleCount(Animation.INDEFINITE); //loop continuously while player is on this question
        ladderPulse.setAutoReverse(true);
        ladderPulse.play();
    }

    private void ladderPulse() {
        if (ladderPulse != null) {
            ladderPulse.stop(); //halt the active ScaleTransition
            ladderPulse = null;
        }
        if (pulsedRow != null) {
            pulsedRow.setScaleX(1.0); //reset the size of the row
            pulsedRow.setScaleY(1.0); //restore vertical scale to default
            pulsedRow = null;
        }
    }

    //reveals text char by char to simulate a phone call response
    private void typewriterEffect(String fullText) {
        stopTypewriter();
        lifelineResultLabel.setText("");

        final int[] index = {0}; //mutable single-element array to track character position inside lambda
        timeline = new Timeline(new KeyFrame(Duration.millis(25), e -> { // append 1 character every 25ms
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

    //removes two wrong answers on the audio beat
    @FXML public void useFiftyFifty() {
        try {
            int[] hideIndices = lifelineService.useFiftyFifty(gameLogic.getCurrentQuestion());
            fiftyfiftyButton.setDisable(true); // so that they cant reuse the fifty-fifty button
            stopTypewriter();

            SoundManager.playSfx("50-50.mp3");

            callAFriendPause = new PauseTransition(Duration.seconds(0.2));
            callAFriendPause.setOnFinished(e -> {
                Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};
                answerButtons[hideIndices[0]].setVisible(false); // hide eliminated choice
                answerButtons[hideIndices[1]].setVisible(false);
            });
            callAFriendPause.play();
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    // reveals the friend's hint on the audio beat
    @FXML public void usePhoneAFriend() {
        try {
            String hint = lifelineService.usePhoneAFriend(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );
            phoneAFriendButton.setDisable(true); // so that they cannot use the button again
            stopTypewriter(); //for animation
            lifelineResultLabel.setText("Calling a friend...");

            SoundManager.pauseBgm();
            SoundManager.playSfx("phone-a-friend.mp3");

            callAFriendPause = new PauseTransition(Duration.seconds(4.0));
            callAFriendPause.setOnFinished(e -> {
                SoundManager.resumeBgm();
                typewriterEffect(hint);
            });
            callAFriendPause.play();
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage()); //notify user if lifeline was already spent
        }
    }

    // Simulated audience poll. revealed on the audio beat.
    @FXML public void useAskTheAudience() {
        try {
            String stats = lifelineService.useAskTheAudience(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );
            asktheAudienceButton.setDisable(true);
            stopTypewriter();
            lifelineResultLabel.setText("Polling the audience..."); // display suspense message during audio buildup

            SoundManager.pauseBgm();
            SoundManager.playSfx("ask-the-audience.mp3");

            // Match this duration (in seconds) to the exact timestamp of the "boom"
            callAFriendPause = new PauseTransition(Duration.seconds(5.0));
            callAFriendPause.setOnFinished(e -> {
                SoundManager.resumeBgm();

                int[] percentages = parseAudiencePercentages(stats); // extract numeric values for chart plotting
                XYChart.Series<String, Number> series = new XYChart.Series<>(); //create new data series for the bar chart
                String[] letters = {"A", "B", "C", "D"};
                for (int i = 0; i < 4; i++) {
                    series.getData().add(new XYChart.Data<>(letters[i], percentages[i])); //bind the choice letter to its vote percentage
                }

                if (audienceChart != null) {
                    audienceChart.getData().clear(); //reset
                    audienceChart.getData().add(series); //fill chart with the data series
                    audienceChart.setVisible(true); //show
                    audienceChart.setManaged(true);
                }

                lifelineResultLabel.setText(stats);
            });
            callAFriendPause.play();
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    //helper function to turn stats into integers
    private int[] parseAudiencePercentages(String stats) {
        int[] numbers = new int[4];
        String[] parts = stats.split("\\|");
        for (int i = 0; i < Math.min(4, parts.length); i++) { // so that it doesn't throw an array out of bounds exception
            String digits = parts[i].replaceAll("[^0-9]", ""); // strip letters, colons, spaces, and '%' signs
            if (!digits.isEmpty()) {
                numbers[i] = Integer.parseInt(digits);
            }
        }
        return numbers;
    }
    /** swaps current question with an equally difficult question*/
    @FXML public void useSwitchQuestion() {
        try {
            Question replace = lifelineService.useSwitchQuestion(gameLogic.getCurrentQuestionIndex(), gameLogic.getBackupQuestions()); //fetch tier-matched backup question
            switchQuestionButton.setDisable(true);
            stopTypewriter();
            lifelineResultLabel.setText("Switching question...");


            SoundManager.playSfx("whoosh.mp3");

            callAFriendPause = new PauseTransition(Duration.seconds(0.4));
            callAFriendPause.setOnFinished(e -> {
                gameLogic.replaceCurrentQuestion(replace); //swap question in GameLogic without changing current tier
                loadCurrentQuestion(); //refresh
            });
            callAFriendPause.play();
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }


    @FXML public void playAgain() { //resets the buttons as well so they can play again
        SoundManager.playSfx("click.mp3");
        try {
            stopTypewriter();
            gameLogic = new GameLogic();
            lifelineService.reset();
            fiftyfiftyButton.setDisable(false); //re-enable buttons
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
            endController.setResults(isWinner, finalPrize); //pass win/loss status and final PHP winnings to EndController
        } catch (IOException e) {
            e.printStackTrace();
        }
    }






}
