package millionairegame;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class GameController {
    private GameLogic gameLogic;
    private LifelineService lifelineService;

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

    private void loadCurrentQuestion() {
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
            answerButtons[i].setStyle("");
        }

        //highlight row like that in irl who wants to be a millionaire
        int prizeLadderIndex = 14 - gameLogic.getCurrentQuestionIndex();
        for (int i = 0; i < prizeLadderBox.getChildren().size(); i++) { //as long as still smaller than prize ladder
            if (i == prizeLadderIndex) {
                prizeLadderBox.getChildren().get(i).setStyle("-fx-background-color: #F5A623; -fx-text-fill: black; -fx-font-weight: bold;"); //highlight
            } else {
                prizeLadderBox.getChildren().get(i).setStyle("-fx-font-weight: normal; -fx-font-size: 12px;");
            }

        }
    }

    private void handleAnswer(int chosenIndex) {
        Button[] answerButtons = {chooseAButton, chooseBButton, chooseCButton, chooseDButton};
        String[] letters = {"A: ", "B: ", "C: ", "D: "};

        for (int i = 0; i < 4; i++) {
            answerButtons[i].setDisable(true); // so user cant spam click
        }

        boolean isRight = gameLogic.checkAnswer(chosenIndex);
        if (isRight) {
            answerButtons[chosenIndex].setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            answerButtons[chosenIndex].setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
            answerButtons[gameLogic.getCurrentQuestion().getCorrectAnsIndex()].setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");
        }

        //create a pause transition so it doesn't run all at once
        PauseTransition pause = new PauseTransition(Duration.seconds(2.0));
        //when transition finishes
        pause.setOnFinished(event -> {
            if (isRight) {
                if (gameLogic.hasNextQuestion()) {
                    gameLogic.advanceToNextQuestion(); // if right ans move on to next question
                    loadCurrentQuestion();
                } else {
                    endGame(true, gameLogic.getTopPrize()); //when winner
                }
            } else {
                endGame(false, gameLogic.getSafePrize()); //when player does not reach end
            }
        });
        pause.play();

    }

    //use helper function so that logic is not redundant
    @FXML public void chooseA() {handleAnswer(0);}
    @FXML public void chooseB() {handleAnswer(1);}
    @FXML public void chooseC() {handleAnswer(2);}
    @FXML public void chooseD() {handleAnswer(3);}

    @FXML public void FiftyFifty() {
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

    @FXML public void phoneAFriend() {
        try {
            String hint = lifelineService.usePhoneAFriend(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );
            lifelineResultLabel.setText(hint);
            phoneAFriendButton.setDisable(true); // so that they cannot use the button again
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    @FXML public void askTheAudience() {
        try {
            String stats = lifelineService.useAskTheAudience(
                    gameLogic.getCurrentQuestion(),
                    gameLogic.getCurrentQuestionIndex()
            );
            lifelineResultLabel.setText(stats);
            asktheAudienceButton.setDisable(true);
        } catch (LifelineAlreadyUsedException e) {
            lifelineResultLabel.setText(e.getMessage());
        }
    }

    @FXML public void switchQuestion() {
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("End.fxml"));
            Parent root = loader.load();

            EndController endController = loader.getController();
            endController.setResults(isWinner, finalPrize);

            Stage stage = (Stage) questionLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }






}
