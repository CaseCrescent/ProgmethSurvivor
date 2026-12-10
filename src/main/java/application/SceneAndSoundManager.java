package application;

import javafx.animation.FadeTransition;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;

/**
 * Central manager for scene navigation and the sound system.
 * <p>
 * Acts as the main controller for switching between screens such as the main menu,
 * character selection, loading screen, and battle scene.
 * Also manages all BGM and SFX audio throughout the game.
 * </p>
 * <p>
 * Handles responsive scaling so the game maintains a 16:9 aspect ratio
 * regardless of window size.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class SceneAndSoundManager {

    /** Primary JavaFX stage. */
    private Stage primaryStage;

    /** Root pane that holds all game screens. */
    private StackPane mainRoot;

    /** Outermost root pane providing a black background. */
    private StackPane windowRoot;

    // --- Volume settings ---
    // Defaults sit on the 5-step settings bar (3, 2 and 4 blocks), so opening Settings never changes them.
    private static double masterVolume = 0.6;
    private static double musicVolume = 0.4;
    private static double sfxVolume = 0.8;
    /** The music files are mastered hot (about -16 dBFS); this puts effects about 5 dB above the music. */
    private static final double BGM_TRACK_GAIN = 0.6;

    /** Currently playing BGM media player. */
    private javafx.scene.media.MediaPlayer currentBGM;

    /** Reference to the currently active gameplay instance. */
    private Gameplay currentGame;

    /** Timeline used for BGM fade in/out effects. */
    private javafx.animation.Timeline bgmFadeTimeline;

    /**
     * Constructs the scene manager, sets up the primary stage and
     * attaches a resize listener for automatic scaling.
     *
     * @param stage The primary stage received from {@link Main#start(Stage)}.
     */
    public SceneAndSoundManager(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setResizable(true);

        // Standard game resolution: 1280x720 (16:9)
        this.mainRoot = new StackPane();
        this.mainRoot.setPrefSize(1280, 720);
        this.mainRoot.setMaxSize(1280, 720);
        this.mainRoot.setClip(new Rectangle(1280, 720)); // clip overflow

        // Black background behind the game canvas
        this.windowRoot = new StackPane(mainRoot);
        this.windowRoot.setStyle("-fx-background-color: black;");

        Scene scene = new Scene(windowRoot, 1280, 720);
        primaryStage.setTitle("Progmeth Survivor Part II");
        primaryStage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/Progmeth.png")));
        primaryStage.setMinWidth(640);
        primaryStage.setMinHeight(400);
        mainRoot.setStyle("-fx-font-family: '" + UI.Theme.FONT_FAMILY + "';");
        loadSettings();
        primaryStage.setScene(scene);
        // Esc belongs to the pause menu, so it must not also drop the window out of fullscreen. F11 (or Settings) leaves it.
        primaryStage.setFullScreenExitKeyCombination(new javafx.scene.input.KeyCodeCombination(javafx.scene.input.KeyCode.F11));
        primaryStage.setFullScreenExitHint("Esc opens the pause menu. Press F11, or use Settings, to leave fullscreen.");

        // Scale the game canvas when the window is resized
        scene.widthProperty().addListener((obs, oldVal, newVal) -> scaleRoot(scene));
        scene.heightProperty().addListener((obs, oldVal, newVal) -> scaleRoot(scene));

        primaryStage.show();
        scaleRoot(scene); // initial scale on first show
        if (startFullScreen) primaryStage.setFullScreen(true);
    }

    // ==========================================================
    // Sound Control System
    // ==========================================================

    /**
     * Returns the current master volume value.
     * @return Master volume (0.0 – 1.0).
     */
    private static final String PREFS_NODE = "progmeth-survivor";
    /** Marks a screen that is already fading out. */
    private static final String LEAVING = "leaving";

    /** True once a screen has started fading out for good. */
    public static boolean isLeaving(javafx.scene.Node screen) {
        return Boolean.TRUE.equals(screen.getProperties().get(LEAVING));
    }
    /** Whether the long ultimate videos play. Players who have seen them can switch them off in Settings. */
    private static boolean ultCutscenesOn = true;

    /** A saved volume outside 0..1 (a hand-edited or damaged value) must not break the volume bars. */
    private static double clamp01(double value) {
        return Double.isNaN(value) ? 0 : Math.max(0, Math.min(1, value));
    }

    private String currentBGMPath;
    private boolean startFullScreen;

    /** Reads the volumes the player saved last time (nothing happens if none were saved). */
    private void loadSettings() {
        try {
            java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userRoot().node(PREFS_NODE);
            masterVolume = clamp01(prefs.getDouble("master", masterVolume));
            musicVolume = clamp01(prefs.getDouble("music", musicVolume));
            sfxVolume = clamp01(prefs.getDouble("sfx", sfxVolume));
            ultCutscenesOn = prefs.getBoolean("ultvideos", ultCutscenesOn);
            startFullScreen = prefs.getBoolean("fullscreen", false);
        } catch (Exception e) {
            System.out.println("Could not read saved settings: " + e.getMessage());
        }
    }

    /** Remembers the volumes for the next time the game starts. Called by the settings screen. */
    public void saveSettings() {
        try {
            java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userRoot().node(PREFS_NODE);
            prefs.putDouble("master", masterVolume);
            prefs.putDouble("music", musicVolume);
            prefs.putDouble("sfx", sfxVolume);
            prefs.putBoolean("ultvideos", ultCutscenesOn);
            prefs.putBoolean("fullscreen", primaryStage.isFullScreen());
            prefs.flush();
        } catch (Exception e) {
            System.out.println("Could not save settings: " + e.getMessage());
        }
    }

    public static double getMasterVolume() { return masterVolume; }

    public static boolean isUltCutscenesOn() { return ultCutscenesOn; }

    public static void setUltCutscenesOn(boolean on) { ultCutscenesOn = on; }

    /**
     * Returns the current music volume value.
     * @return Music volume (0.0 – 1.0).
     */
    public static double getMusicVolume() { return musicVolume; }

    /**
     * Returns the current SFX volume value.
     * @return SFX volume (0.0 – 1.0).
     */
    public static double getSfxVolume() { return sfxVolume; }

    /**
     * Sets the master volume and immediately updates BGM playback.
     * @param v New master volume value (0.0 – 1.0).
     */
    public void setMasterVolume(double v) { masterVolume = v; updateBGMVolume(); }

    /**
     * Sets the music volume and immediately updates BGM playback.
     * @param v New music volume value (0.0 – 1.0).
     */
    public void setMusicVolume(double v) { musicVolume = v; updateBGMVolume(); }

    /**
     * Sets the SFX volume (takes effect on the next sound effect played).
     * @param v New SFX volume value (0.0 – 1.0).
     */
    public static void setSfxVolume(double v) { sfxVolume = v; }

    /**
     * Updates the volume of the currently playing BGM based on current settings.
     * Has no effect while a BGM fade animation is running.
     */
    private void updateBGMVolume() {
        if (currentBGM != null) {
            // Only update immediately when not inside a cutscene fade
            if (bgmFadeTimeline == null || bgmFadeTimeline.getStatus() != javafx.animation.Animation.Status.RUNNING) {
                currentBGM.setVolume(masterVolume * musicVolume * BGM_TRACK_GAIN);
            }
        }
    }

    /**
     * Plays a BGM track, stopping any previously playing track first.
     * The track loops indefinitely until stopped.
     *
     * @param path Resource path to the audio file (e.g. {@code "/sound/menu_bgm.mp3"}).
     */
    public void playBGM(String path) {
        if (currentBGM != null && path.equals(currentBGMPath)
                && currentBGM.getStatus() == javafx.scene.media.MediaPlayer.Status.PLAYING) {
            return; // already on: the track carries on from where it is
        }
        currentBGMPath = path;
        if (currentBGM != null) {
            currentBGM.stop();
            currentBGM.dispose(); // free the decoder; a new player is made for every track
        }
        try {
            javafx.scene.media.Media media = new javafx.scene.media.Media(getClass().getResource(path).toExternalForm());
            currentBGM = new javafx.scene.media.MediaPlayer(media);
            currentBGM.setCycleCount(javafx.scene.media.MediaPlayer.INDEFINITE); // loop forever
            updateBGMVolume();
            currentBGM.play();
        } catch (Exception e) {
            System.out.println("Error playing BGM: " + path);
        }
    }

    /**
     * Pauses the currently playing BGM.
     */
    public void pauseBGM() {
        if (currentBGM != null) currentBGM.pause();
    }

    /**
     * Resumes the BGM from where it was paused.
     */
    public void resumeBGM() {
        if (currentBGM != null) currentBGM.play();
    }

    /**
     * Fades the BGM volume down to 15% over 0.8 seconds.
     * Used when entering a cutscene so the video audio is more prominent.
     */
    public void fadeBGMToLow() {
        if (currentBGM != null) {
            if (bgmFadeTimeline != null) bgmFadeTimeline.stop();
            double lowVol = masterVolume * musicVolume * BGM_TRACK_GAIN * 0.15; // fade to 15%
            bgmFadeTimeline = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(Duration.seconds(0.8),
                            new javafx.animation.KeyValue(currentBGM.volumeProperty(), lowVol)
                    )
            );
            bgmFadeTimeline.play();
        }
    }

    /**
     * Fades the BGM volume back to its normal level over 1.2 seconds.
     * Used after a cutscene ends.
     */
    public void fadeBGMToNormal() {
        if (currentBGM != null) {
            if (bgmFadeTimeline != null) bgmFadeTimeline.stop();
            double normalVol = masterVolume * musicVolume * BGM_TRACK_GAIN;
            bgmFadeTimeline = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(Duration.seconds(1.2),
                            new javafx.animation.KeyValue(currentBGM.volumeProperty(), normalVol)
                    )
            );
            bgmFadeTimeline.play();
        }
    }

    /**
     * Plays the character death sound effect.
     */
    public void playDeathSound() {
        UI.Sfx.play(UI.Sfx.clip("/sound/death.wav"));
    }

    // ==========================================================
    // Scene Navigation
    // ==========================================================

    /**
     * Displays the main menu screen.
     */
    public void showMainMenu() {
        MainMenu menu = new MainMenu(this);
        mainRoot.getChildren().add(menu.getRoot());
        fadeIn(menu.getRoot());
    }

    /**
     * Displays the settings screen as an overlay.
     * @param onBackAction Runnable executed when the player confirms and returns.
     */
    public void showSettingsScreen(Runnable onBackAction) {
        SettingsMenu settings = new SettingsMenu(this, onBackAction);
        mainRoot.getChildren().add(settings.getRoot());
        fadeIn(settings.getRoot());
    }

    /**
     * Displays the How to play page as an overlay.
     * @param onBackAction Runnable executed when the player closes the page.
     */
    public void showHowToPlayScreen(Runnable onBackAction) {
        HowToPlayMenu page = new HowToPlayMenu(this, onBackAction);
        mainRoot.getChildren().add(page.getRoot());
        fadeIn(page.getRoot());
    }

    /**
     * Displays the character selection (deploy) screen.
     */
    public void showDeployScreen() {
        DeployMenu deploy = new DeployMenu(this);
        mainRoot.getChildren().add(deploy.getRoot());
        fadeIn(deploy.getRoot());
    }

    /**
     * Shows the loading screen and then plays the intro cutscene.
     * @param team List of selected character names.
     */
    public void showLoadingAndCutscene(List<String> team) {
        CutsceneControls.showIntroCutscene(this, team);
    }

    /**
     * Plays the ultimate skill cutscene for the given operator.
     * @param operatorName Name of the operator performing the ultimate.
     * @param onFinished   Runnable executed after the cutscene ends or is skipped.
     */
    public void playUltimateCutscene(String operatorName, Runnable onFinished) {
        CutsceneControls.playUltimateCutscene(this, operatorName, onFinished);
    }

    /**
     * Initializes and starts a new gameplay session.
     * @param team List of selected character names.
     */
    public void startGame(List<String> team) {
        clearCurrentGame();
        currentGame = new Gameplay(this, team);
        mainRoot.getChildren().add(currentGame.getRoot());
        fadeIn(currentGame.getRoot());
    }

    /**
     * Displays the game-over screen with the given result message.
     * @param resultText Result text to display (e.g. {@code "YOU WON!"} or {@code "YOU LOSE!"}).
     */
    public void showGameOver(String resultText) {
        GameOver gameOver = new GameOver(this, resultText);
        mainRoot.getChildren().add(gameOver.getRoot());
        fadeIn(gameOver.getRoot());
    }

    // ==========================================================
    // Helper Methods
    // ==========================================================

    /**
     * Returns the primary stage.
     * @return The application's primary {@link Stage}.
     */
    public Stage getPrimaryStage() { return primaryStage; }

    /**
     * Returns the main root pane.
     * @return The {@link StackPane} that holds all game screens.
     */
    public StackPane getMainRoot() { return mainRoot; }

    /**
     * Plays a fade-in animation on the given pane.
     * @param pane The {@link Pane} to fade in.
     */
    public void fadeIn(Pane pane) {
        FadeTransition ft = new FadeTransition(Duration.millis(500), pane);
        ft.setFromValue(0.0); ft.setToValue(1.0); ft.play();
    }

    /**
     * Plays a fade-out animation on the current pane, then executes the next action.
     *
     * @param currentPane The {@link Pane} to fade out and remove.
     * @param nextAction  Runnable executed after the fade completes (e.g. show next screen).
     */
    public void fadeOutAndSwitch(Pane currentPane, Runnable nextAction) {
        // A second click on the same screen (during the 500 ms fade) must not build the next screen twice.
        if (Boolean.TRUE.equals(currentPane.getProperties().get(LEAVING))) return;
        currentPane.getProperties().put(LEAVING, Boolean.TRUE);
        currentPane.setMouseTransparent(true);
        FadeTransition ft = new FadeTransition(Duration.millis(500), currentPane);
        ft.setFromValue(1.0); ft.setToValue(0.0);
        ft.setOnFinished(e -> {
            mainRoot.getChildren().remove(currentPane);
            nextAction.run();
        });
        ft.play();
    }

    /**
     * Removes the current gameplay instance and releases its resources.
     */
    public void clearCurrentGame() {
        if (currentGame != null) {
            mainRoot.getChildren().remove(currentGame.getRoot());
            currentGame = null;
        }
    }

    /**
     * Creates a styled button with hover effects using the game's standard style.
     * @param text Label text for the button.
     * @return A fully styled {@link Button} ready for use.
     */
    public Button createStyledButton(String text) {
        return UI.Theme.button(text);
    }

    /**
     * Scales the game canvas to fill the window while maintaining the 16:9 aspect ratio.
     * @param scene The current {@link Scene} whose dimensions are used for scaling.
     */
    private void scaleRoot(Scene scene) {
        // one scale for both directions: the picture keeps its shape and gets black bars instead of stretching
        double scale = Math.min(scene.getWidth() / 1280.0, scene.getHeight() / 720.0);
        mainRoot.setScaleX(scale);
        mainRoot.setScaleY(scale);
    }
}
