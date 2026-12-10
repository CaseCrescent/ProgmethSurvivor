package application;

import UI.Theme;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * The end-of-battle screen. A win and a loss look different so the result is clear at a glance.
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class GameOver {
    private VBox root;

    /**
     * Builds the screen.
     *
     * @param sceneManager the manager used to switch screens
     * @param resultText   {@code "YOU WON!"} for a victory, anything else for a defeat
     */
    public GameOver(SceneAndSoundManager sceneManager, String resultText) {
        boolean won = resultText.contains("WON");
        Color accent = won ? Theme.GOLD : Theme.ENEMY;

        root = new VBox(30);
        root.setStyle("-fx-alignment: center; -fx-background-color: rgba(0, 0, 0, " + UI.Theme.SCRIM_OVERLAY + ");");

        Text title = Theme.text(won ? "VICTORY" : "DEFEAT", 80, accent);
        title.setStyle("-fx-effect: dropshadow(gaussian, " + Theme.hex(accent) + ", 25, 0.3, 0, 0);");

        Text result = Theme.text(won ? "The boss has fallen." : "Your team was wiped out.", 28, Theme.TEXT_DIM);

        Button restartBtn = Theme.button("PLAY AGAIN");
        restartBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> {
            sceneManager.clearCurrentGame();
            sceneManager.showDeployScreen();
        }));

        Button backToMenuBtn = Theme.button("BACK TO MAIN MENU");
        backToMenuBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> {
            sceneManager.clearCurrentGame();
            sceneManager.showMainMenu();
        }));

        root.getChildren().addAll(title, result, restartBtn, backToMenuBtn);
    }

    /** @return the root node of this screen */
    public VBox getRoot() { return root; }
}
