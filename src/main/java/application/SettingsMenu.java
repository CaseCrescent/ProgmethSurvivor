package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * Settings screen for the game.
 * <p>
 * Provides block-bar controls for adjusting Master, Music, and SFX volumes,
 * and a toggle for fullscreen mode.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class SettingsMenu {
    private StackPane root;

    /**
     * Constructs the settings screen.
     *
     * @param sceneManager The scene manager used to read/write volume settings
     *                     and toggle fullscreen.
     * @param onBackAction Runnable executed when the player clicks "SAVE &amp; RETURN".
     */
    public SettingsMenu(SceneAndSoundManager sceneManager, Runnable onBackAction) {
        root = new StackPane();
        root.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        VBox panel = new VBox(40);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(800, 500);
        panel.setStyle("-fx-background-color: rgba(15, 23, 42, 0.9); -fx-border-color: #1e293b; -fx-border-width: 3; -fx-border-radius: 15; -fx-background-radius: 15;");
        panel.setPadding(new Insets(40));

        Text title = new Text("SYSTEM SETTINGS");
        title.setStyle("-fx-font-size: 50px; -fx-fill: white; -fx-font-weight: bold;");
        title.setEffect(new DropShadow(15, Color.AQUA));

        VBox controlsBox = new VBox(35);
        controlsBox.setAlignment(Pos.CENTER);

        HBox masterVol = createVolumeRow("MASTER VOLUME", SceneAndSoundManager.getMasterVolume(), val -> sceneManager.setMasterVolume(val));
        HBox musicVol  = createVolumeRow("MUSIC VOLUME",  SceneAndSoundManager.getMusicVolume(),  val -> sceneManager.setMusicVolume(val));
        HBox sfxVol    = createVolumeRow("SFX VOLUME",    SceneAndSoundManager.getSfxVolume(),    val -> SceneAndSoundManager.setSfxVolume(val));

        HBox fullscreenRow = createFullscreenRow(sceneManager);

        controlsBox.getChildren().addAll(masterVol, musicVol, sfxVol, fullscreenRow);

        Button backBtn = sceneManager.createStyledButton("SAVE & RETURN");
        backBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, onBackAction));

        panel.getChildren().addAll(title, controlsBox, backBtn);
        root.getChildren().add(panel);
    }

    /**
     * Creates a volume control row using a 5-block bar.
     *
     * @param name           Display label shown on the left (e.g. {@code "MASTER VOLUME"}).
     * @param currentVol     Current volume value (0.0 – 1.0).
     * @param onVolumeChange Callback invoked whenever the player changes the volume level.
     * @return An {@link HBox} containing the label, arrow buttons, and block bar.
     */
    private HBox createVolumeRow(String name, double currentVol, java.util.function.Consumer<Double> onVolumeChange) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);
        row.setPrefWidth(600);

        Text label = new Text(name);
        label.setStyle("-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;");
        label.setWrappingWidth(250);

        int maxBlocks = 5;
        int[] level = { (int) Math.round(currentVol * maxBlocks) };

        HBox barsBox = new HBox(8);
        barsBox.setAlignment(Pos.CENTER);
        Rectangle[] bars = new Rectangle[maxBlocks];

        for (int i = 0; i < maxBlocks; i++) {
            bars[i] = new Rectangle(35, 30);
            bars[i].setArcWidth(8);
            bars[i].setArcHeight(8);
            barsBox.getChildren().add(bars[i]);
        }

        // Update block colours based on current level and notify the callback
        Runnable updateVisuals = () -> {
            for (int i = 0; i < maxBlocks; i++) {
                if (i < level[0]) {
                    bars[i].setFill(Color.AQUA);
                    bars[i].setEffect(new DropShadow(10, Color.AQUA));
                } else {
                    bars[i].setFill(Color.rgb(60, 60, 60));
                    bars[i].setEffect(null);
                }
            }
            onVolumeChange.accept(level[0] / (double) maxBlocks);
        };

        Button leftBtn  = createArrowBtn("<");
        leftBtn.setOnAction(e -> { if (level[0] > 0)        { level[0]--; updateVisuals.run(); }});

        Button rightBtn = createArrowBtn(">");
        rightBtn.setOnAction(e -> { if (level[0] < maxBlocks) { level[0]++; updateVisuals.run(); }});

        updateVisuals.run(); // render initial state
        row.getChildren().addAll(label, leftBtn, barsBox, rightBtn);
        return row;
    }

    /**
     * Creates an arrow button ({@code <} or {@code >}) used for volume adjustment.
     *
     * @param text Button label ({@code "<"} or {@code ">"}).
     * @return A styled {@link Button} with hover glow effect.
     */
    private Button createArrowBtn(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 28px; -fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> { btn.setTextFill(Color.AQUA); btn.setEffect(new DropShadow(10, Color.AQUA)); });
        btn.setOnMouseExited(e -> { btn.setTextFill(Color.WHITE); btn.setEffect(null); });
        return btn;
    }

    /**
     * Creates the fullscreen toggle row.
     *
     * @param sceneManager The scene manager used to read and set the fullscreen state.
     * @return An {@link HBox} containing the label and the toggle button with current status.
     */
    private HBox createFullscreenRow(SceneAndSoundManager sceneManager) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);
        row.setPrefWidth(600);

        Text label = new Text("FULLSCREEN");
        label.setStyle("-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;");
        label.setWrappingWidth(250);

        Text statusText = new Text("< " + (sceneManager.getPrimaryStage().isFullScreen() ? "ENABLED" : "DISABLED") + " >");
        statusText.setStyle("-fx-font-size: 24px; -fx-fill: aqua; -fx-font-weight: bold;");
        statusText.setEffect(new DropShadow(10, Color.AQUA));

        Button toggleBtn = new Button();
        toggleBtn.setGraphic(statusText);
        toggleBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        toggleBtn.setOnAction(e -> {
            boolean isFull = sceneManager.getPrimaryStage().isFullScreen();
            sceneManager.getPrimaryStage().setFullScreen(!isFull);
            statusText.setText("< " + (!isFull ? "ENABLED" : "DISABLED") + " >");
        });

        row.getChildren().addAll(label, toggleBtn);
        return row;
    }

    /**
     * Returns the root node of this screen.
     * @return The {@link StackPane} root of the settings menu.
     */
    public StackPane getRoot() { return root; }
}
