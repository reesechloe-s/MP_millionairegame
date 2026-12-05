package millionairegame;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

import java.io.IOException;

/**
 * Controller for the End screen (End.fxml), shown for both Game Over and Winner.
 * GameController loads End.fxml and calls setResults(...) to fill in the labels.
 */
public class EndController {
    private static final String CURRENCY = "\u20B1"; // the peso sign

    @FXML
    private Label endTitleLabel;   // "Game Over" or "You're a Millionaire!"
    @FXML
    private Label finalPrizeLabel; // ex: "You won: ₱32,000"
    @FXML
    private Button playAgainButton;

    /**
     * Fills in the End screen. Called by GameController right after loading End.fxml.
     *
     * @param isWinner true if the player answered all 15 questions correctly
     * @param finalPrize the prize won (the top prize, or the last safe level's prize, or 0)
     */
    public void setResults(boolean isWinner, int finalPrize) {
        if (isWinner) {
            endTitleLabel.setText("You're a Millionaire!");
        } else {
            endTitleLabel.setText("Game Over");
            endTitleLabel.getStyleClass().add("game-over-title"); // game over design
        }
        finalPrizeLabel.setText("You won: " + CURRENCY + String.format("%,d", finalPrize)); // ex: 32000 -> "₱32,000"
    }

    // Play Again button: onAction="#playAgain"
    @FXML
    private void playAgain() throws IOException {
        // loading Game.fxml creates a brand new GameController, so the game starts from Q1 again
        Main.switchScene("Game.fxml");
    }
}