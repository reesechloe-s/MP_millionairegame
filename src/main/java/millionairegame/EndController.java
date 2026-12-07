package millionairegame;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Controls the End screen (End.fxml), which shows if the player wins or loses
 * GameController loads End.fxml and calls setResults(...) to fill in the labels in that fxml.
 */
public class EndController {
    private static final String CURRENCY = "₱"; // peso sign to be displayed in the prize won

    @FXML
    private Label endTitleLabel;   // "Game Over" or "You're a Millionaire!"
    @FXML
    private Label finalPrizeLabel; // ex: "You won: ₱32,000"

    /**
     * Fills in the End screen. Called by GameController right after loading End.fxml.
     *
     * @param isWinner true if the player answered all 15 questions correctly
     * @param finalPrize the prize won (the top prize, or the last safe level's prize, or 0)
     */
    public void setResults(boolean isWinner, int finalPrize) {
        SoundManager.stopBgm(); // Stop the BGM to have clear transition of scenes.

        if (isWinner) {
            endTitleLabel.setText("You're a Millionaire!");
            SoundManager.playSfx("jackpot-millionaire.mp3"); // Play the sound for millionaire
        } else {
            endTitleLabel.setText("Game Over");
            endTitleLabel.getStyleClass().add("game-over-title"); // game over design (red), different from the style when the player wins
            SoundManager.playSfx("millionaire-fail.mp3"); // Play the sound for losing the game
        }
        finalPrizeLabel.setText("You won: " + CURRENCY + String.format("%,d", finalPrize));
    }

    // Play Again button
    @FXML
    private void playAgain() throws IOException {
        SoundManager.playSfx("click.mp3"); // When clicked, play the click sound
        SoundManager.playBgm("bgm-theme.mp3"); // Play the BGM again as the game gets played again
        // loading Game.fxml creates a brand new GameController, so the game starts from Q1 again
        Main.switchScene("Game.fxml");
    }
}