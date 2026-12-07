package millionairegame;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.io.IOException;

/**
 * Controller for the Start screen (Start.fxml)
 */
public class StartController {

    @FXML
    private void initialize(){
        SoundManager.playBgm("bgm-theme.mp3");
    }

    @FXML
    private void startGame() throws IOException {
        SoundManager.playSfx("click.mp3");
        Main.switchScene("Game.fxml");
    }

    @FXML
    private void howToPlay() {
        SoundManager.playSfx("click.mp3");

        // Display a modal JavaFX pop-up dialog summarizing the rules and lifelines
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("How to Play");
        alert.setHeaderText("Who Wants to Be a Millionaire?");
        alert.setContentText("""
        Answer 15 questions in a row to win the ₱1,000,000 top prize.
        • Wrong answer: Game over (you keep your last safe level: Q5 or Q10).
        • Lifelines (1 use each): 50:50, Phone a Friend, Ask the Audience, Switch Question.
        """);
        alert.showAndWait(); // pauses interaction with the main screen until the player closes the dialog
    }
}