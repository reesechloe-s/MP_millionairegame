package millionairegame;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;

import java.io.IOException;

/**
 * Controller for the Start screen (Start.fxml): the title screen with the
 * "Start Game" and "How to Play" buttons.
 */
public class StartController {

    // Start Game button: onAction="#startGame"
    @FXML
    private void startGame() throws IOException {
        Main.switchScene("Game.fxml");
    }

    // How to Play button: onAction="#howToPlay"
    @FXML
    private void howToPlay() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("How to Play");
        alert.setHeaderText("Who Wants to Be a Millionaire?");
        alert.setContentText(
                "Answer 15 multiple-choice questions in a row to win the top prize.\n\n"
                        + "- A wrong answer ends the game. You keep the prize of your last safe level (Q5 and Q10).\n"
                        + "- You have lifelines, each usable once: 50:50, Phone a Friend, Ask the Audience, "
                        + "and Switch the Question.\n"
                        + "- Pick your answer carefully: there is no going back!");
        alert.showAndWait();
    }
}