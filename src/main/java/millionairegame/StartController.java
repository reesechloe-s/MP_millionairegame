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
        alert.setContentText("""
        Answer 15 questions in a row to win the ₱1,000,000 top prize.
        • Wrong answer: Game over (you keep your last safe level: Q5 or Q10).
        • Lifelines (1 use each): 50:50, Phone a Friend, Ask the Audience, Switch Question.
        """);
        alert.showAndWait();
    }
}