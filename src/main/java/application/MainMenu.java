package application;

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
import javafx.scene.text.Text;

/**
 * Main menu screen of the game.
 * <p>
 * Contains Start, Settings, and Exit Game buttons.
 * </p>
 */
public class MainMenu {
    private StackPane root;
    private MediaPlayer bgmPlayer;

    /**
     * Constructs the main menu screen.
     * @param sceneManager The scene manager used to navigate between screens.
     */
    public MainMenu(SceneAndSoundManager sceneManager) {
        root = new StackPane();

        // 1. Background image
        Image bgImage = new Image(getClass().getResource("/background.png").toExternalForm());
        ImageView background = new ImageView(bgImage);
        background.setFitWidth(1280);
        background.setFitHeight(720);

        // 2. UI container
        VBox uiContainer = new VBox(60);
        uiContainer.setAlignment(Pos.CENTER);

        // 3. Game title
        VBox titleBox = new VBox(10);
        titleBox.setAlignment(Pos.CENTER);
        DropShadow textShadow = new DropShadow(8, 5, 5, Color.BLACK);

        Text titleTop = new Text("PROGMETH");
        titleTop.setStyle("-fx-font-size: 90px; -fx-fill: white; -fx-font-weight: bold;");
        titleTop.setEffect(textShadow);

        Text titleBottom = new Text("SURVIVOR Part II");
        titleBottom.setStyle("-fx-font-size: 60px; -fx-fill: #f1c40f; -fx-font-weight: bold;");
        titleBottom.setEffect(textShadow);

        titleBox.getChildren().addAll(titleTop, titleBottom);

        // 4. Menu buttons
        VBox buttonBox = new VBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button startBtn    = createMenuButton("START");
        Button settingsBtn = createMenuButton("SETTINGS");
        Button exitBtn     = createMenuButton("EXIT GAME");

        startBtn.setOnAction(e -> {
            if (bgmPlayer != null) bgmPlayer.stop();
            sceneManager.fadeOutAndSwitch(root, sceneManager::showDeployScreen);
        });

        settingsBtn.setOnAction(e -> {
            sceneManager.showSettingsScreen(() -> {});
        });

        exitBtn.setOnAction(e -> Platform.exit());

        buttonBox.getChildren().addAll(startBtn, settingsBtn, exitBtn);
        uiContainer.getChildren().addAll(titleBox, buttonBox);
        root.getChildren().addAll(background, uiContainer);

        sceneManager.playBGM("/sound/menu_bgm.wav");
    }

    /**
     * Creates a styled menu button with hover effects.
     * @param text Label text for the button.
     * @return A styled {@link Button}.
     */
    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 24px; -fx-padding: 10 60; -fx-background-color: rgba(0, 0, 0, 0.5); -fx-text-fill: white; -fx-border-color: white; -fx-border-radius: 5;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-font-size: 24px; -fx-padding: 10 60; -fx-background-color: white; -fx-text-fill: black; -fx-border-color: white; -fx-border-radius: 5;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-font-size: 24px; -fx-padding: 10 60; -fx-background-color: rgba(0, 0, 0, 0.5); -fx-text-fill: white; -fx-border-color: white; -fx-border-radius: 5;"));
        return btn;
    }

    /**
     * Returns the root node of this screen.
     * @return The {@link StackPane} root of the main menu.
     */
    public StackPane getRoot() { return root; }
}
