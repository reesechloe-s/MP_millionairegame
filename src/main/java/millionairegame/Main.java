package millionairegame;

// imports for the favicon
import javafx.scene.image.Image;
import java.io.InputStream;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;

public class Main extends Application {
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;

    // kept so any controller can switch screens without needing its own reference to the stage
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        // load custom fonts
        loadCustomFont("fonts/copperplategothic-bold.ttf");
        loadCustomFont("fonts/conduit-itc-regular.otf");

        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("Start.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), WINDOW_WIDTH, WINDOW_HEIGHT);

        stage.setTitle("Who Wants to Be a Millionaire?");
        stage.setScene(scene);
        stage.setResizable(false); // the screens are designed for a fixed 900 x 600 window

        InputStream iconStream = getClass().getResourceAsStream("graphics/logo.png");
        if (iconStream != null) {
            stage.getIcons().add(new Image(iconStream));
        } else {
            System.out.println("Warning: Missing window icon file.");
        }
        stage.show();


    }

    private void loadCustomFont(String relativePath) {
        InputStream stream = Main.class.getResourceAsStream(relativePath);
        if (stream == null) {
            stream = Main.class.getResourceAsStream("/" + relativePath);
        }
        if (stream != null) {
            Font.loadFont(stream, 18);
        } else {
            System.out.println("Warning: Could not find font at " + relativePath);
        }
    }

    public static <T> T switchScene(String fxmlFile) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource(fxmlFile));
        Parent root = fxmlLoader.load();

        // fade transition
        root.setOpacity(0.0);
        primaryStage.getScene().setRoot(root);

        FadeTransition fadeTransition = new FadeTransition(Duration.millis(275), root);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.play();
        return fxmlLoader.getController();
    }
}