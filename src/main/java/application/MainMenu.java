package application;

import UI.Theme;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * The first screen of the game: title and the three main buttons.
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class MainMenu {
    private StackPane root;
    private MediaPlayer bgmPlayer;

    /**
     * Builds the main menu.
     *
     * @param sceneManager the manager used to move to other screens
     */
    public MainMenu(SceneAndSoundManager sceneManager) {
        root = new StackPane();

        javafx.scene.layout.Pane background = UI.Theme.arenaBackground();
        // darkens the picture a little so the title and buttons stay readable
        Rectangle dim = new Rectangle(1280, 720, UI.Theme.scrim(UI.Theme.SCRIM_MENU));

        VBox uiContainer = new VBox(60);
        uiContainer.setAlignment(Pos.CENTER);

        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        DropShadow textShadow = new DropShadow(8, 5, 5, Color.BLACK);

        Text titleTop = new Text("PROGMETH");
        titleTop.setStyle("-fx-font-size: 90px; -fx-fill: white; -fx-font-weight: bold;");
        titleTop.setEffect(textShadow);

        Text titleBottom = new Text("SURVIVOR Part II");
        titleBottom.setStyle("-fx-font-size: 60px; -fx-fill: " + UI.Theme.GOLD_CSS + "; -fx-font-weight: bold;");
        titleBottom.setEffect(textShadow);

        titleBox.getChildren().addAll(titleTop, titleBottom);

        VBox buttonBox = new VBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button startBtn = Theme.button("START");
        Button howBtn = Theme.button("HOW TO PLAY");
        Button settingsBtn = Theme.button("SETTINGS");
        Button exitBtn = Theme.button("EXIT GAME");

        startBtn.setOnAction(e -> {
            if (bgmPlayer != null) bgmPlayer.stop();
            sceneManager.fadeOutAndSwitch(root, sceneManager::showDeployScreen);
        });
        howBtn.setOnAction(e -> sceneManager.showHowToPlayScreen(() -> {}));
        settingsBtn.setOnAction(e -> sceneManager.showSettingsScreen(() -> {}));
        exitBtn.setOnAction(e -> Platform.exit());

        buttonBox.getChildren().addAll(startBtn, howBtn, settingsBtn, exitBtn);
        uiContainer.getChildren().addAll(titleBox, buttonBox);
        root.getChildren().addAll(background, dim, uiContainer);

        UI.Images.preload();
        sceneManager.playBGM("/sound/menu_bgm.mp3");
    }

    /** @return the root node of this screen */
    public StackPane getRoot() { return root; }
}
