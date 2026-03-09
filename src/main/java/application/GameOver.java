package application;

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Game-over screen displayed at the end of a battle.
 * <p>
 * Shows the battle result (win or lose) and provides buttons to
 * restart the game or return to the main menu.
 * </p>
 */
public class GameOver {
    private VBox root;

    /**
     * Constructs the game-over screen.
     *
     * @param sceneManager The scene manager used for screen transitions.
     * @param resultText   The result message to display (e.g. {@code "YOU WIN"} or {@code "YOU LOSE"}).
     */
    public GameOver(SceneAndSoundManager sceneManager, String resultText) {
        root = new VBox(30);
        root.setStyle("-fx-alignment: center; -fx-background-color: rgba(0, 0, 0, 0.85);");

        Text title = new Text("BATTLE FINISHED");
        title.setStyle("-fx-font-size: 60px; -fx-fill: white; -fx-font-weight: bold;");

        Text result = new Text(resultText);
        result.setStyle("-fx-font-size: 40px; -fx-fill: #f1c40f;");

        Button backToMenuBtn = sceneManager.createStyledButton("BACK TO MAIN MENU");
        backToMenuBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> {
            sceneManager.clearCurrentGame();
            sceneManager.showMainMenu();
        }));

        Button restartBtn = sceneManager.createStyledButton("PLAY AGAIN");
        restartBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> {
            sceneManager.clearCurrentGame();
            sceneManager.showDeployScreen();
        }));

        root.getChildren().addAll(title, result, restartBtn, backToMenuBtn);
    }

    /**
     * Returns the root node of this screen.
     * @return The {@link VBox} root of the game-over screen.
     */
    public VBox getRoot() { return root; }
}
