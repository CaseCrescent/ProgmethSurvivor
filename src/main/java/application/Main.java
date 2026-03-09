package application;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point of the application.
 * <p>
 * Initializes the {@link SceneAndSoundManager} and launches the main menu.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class Main extends Application {

    /** Default constructor required by the JavaFX Application framework. */
    public Main() {}

    /**
     * JavaFX application start method.
     * @param stage The primary stage for this application window.
     */
    @Override
    public void start(Stage stage) {
        SceneAndSoundManager manager = new SceneAndSoundManager(stage);
        manager.showMainMenu();
    }

    /**
     * Main method — launches the JavaFX application.
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        launch();
    }
}
