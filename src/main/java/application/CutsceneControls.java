package application;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.text.Text;
import javafx.util.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controls the playback of cutscene videos.
 * <p>
 * Supports pre-loading videos for better performance and manages memory
 * (garbage collection) to prevent stuttering.
 * </p>
 */
public class CutsceneControls {
    /** If the intro video is not ready after this long, the game goes on without it instead of hanging. */
    private static final double INTRO_LOAD_LIMIT_SECONDS = 20;
    /** Same limit for an ultimate video: it only ends the video if it never became ready. */
    private static final double ULT_LOAD_LIMIT_SECONDS = 12;
    private static MediaPlayer mediaPlayer;

    /** Private constructor — this is a static utility class and should not be instantiated. */
    private CutsceneControls() {}

    /**
     * Shows the intro cutscene before the game starts.
     * <p>
     * Stops the BGM, loads {@code intro.mp4}, and plays it fullscreen.
     * The player can click anywhere to skip.
     * If the video fails to load, the game starts directly after a 2-second delay.
     * </p>
     *
     * @param sceneManager The scene manager used to add layers and call
     *                     {@link SceneAndSoundManager#startGame(List)} when finished.
     * @param team         List of selected character names passed to
     *                     {@link SceneAndSoundManager#startGame(List)} after the video ends.
     */
    public static void showIntroCutscene(SceneAndSoundManager sceneManager, List<String> team) {
        sceneManager.pauseBGM();

        StackPane cutsceneRoot = new StackPane();
        cutsceneRoot.setStyle("-fx-background-color: black;");

        Text infoText = new Text("NOW LOADING...");
        infoText.setStyle("-fx-font-size: 40px; -fx-fill: white; -fx-font-weight: bold;");

        Text skipText = new Text("Click or press Space to SKIP >>");
        skipText.setStyle("-fx-font-size: 20px; -fx-fill: gray;");
        StackPane.setAlignment(skipText, Pos.BOTTOM_RIGHT);
        skipText.setTranslateX(-20); skipText.setTranslateY(-20);
        skipText.setVisible(false);

        cutsceneRoot.getChildren().addAll(infoText, skipText);
        sceneManager.getMainRoot().getChildren().add(cutsceneRoot);
        sceneManager.fadeIn(cutsceneRoot);

        AtomicBoolean isFinished = new AtomicBoolean(false);
        PauseTransition loadingPause = new PauseTransition(Duration.seconds(0.5)); // lets the screen draw before the load starts
        PauseTransition loadWatchdog = new PauseTransition(Duration.seconds(INTRO_LOAD_LIMIT_SECONDS));

        // Ends the intro in any state (loading, playing, stalled), once. Every way out goes through here.
        Runnable finishIntro = () -> {
            if (isFinished.getAndSet(true)) return;
            loadingPause.stop();
            loadWatchdog.stop();
            if (mediaPlayer != null) {
                try { mediaPlayer.stop(); } catch (Exception ignored) { /* already stopped */ }
            }
            handleCleanup(sceneManager, cutsceneRoot, team);
        };
        cutsceneRoot.setOnMouseClicked(ev -> finishIntro.run());
        installSkipKeys(sceneManager, finishIntro);
        loadWatchdog.setOnFinished(ev -> finishIntro.run()); // never became ready: carry on into the game instead of hanging
        loadWatchdog.play();

        loadingPause.setOnFinished(e -> {
            if (isFinished.get()) return;
            try {
                Media media = new Media(CutsceneControls.class.getResource("/cutscene/intro.mp4").toExternalForm());
                if (mediaPlayer != null) {
                    try { mediaPlayer.dispose(); } catch (Exception ex) { /* already disposed */ }
                }
                MediaPlayer player = new MediaPlayer(media);
                mediaPlayer = player;
                player.setVolume(SceneAndSoundManager.getMasterVolume()); // videos follow the Master setting too
                MediaView mediaView = new MediaView(player);
                mediaView.setFitWidth(1280);
                mediaView.setFitHeight(720);
                mediaView.setPreserveRatio(false);

                player.setOnReady(() -> Platform.runLater(() -> {
                    if (isFinished.get() || mediaPlayer != player) return; // skipped while it was getting ready
                    loadWatchdog.stop();
                    cutsceneRoot.getChildren().clear();
                    cutsceneRoot.getChildren().addAll(mediaView, skipText);
                    skipText.setVisible(true);
                    player.seek(Duration.ZERO);
                    player.play();
                }));
                player.setOnError(finishIntro);
                player.setOnEndOfMedia(finishIntro);
            } catch (Exception ex) {
                // Video missing or unreadable: show the loading text for a moment, then go on into the game
                PauseTransition mockDelay = new PauseTransition(Duration.seconds(2));
                mockDelay.setOnFinished(ev -> finishIntro.run());
                mockDelay.play();
            }
        });
        loadingPause.play();
    }

    private static javafx.event.EventHandler<javafx.scene.input.KeyEvent> skipKeys;
    private static javafx.scene.Scene skipKeysScene;

    /** Space, Enter or Esc skips the cutscene, so it can be skipped without the mouse. Esc is consumed so it cannot also open Pause. */
    private static void installSkipKeys(SceneAndSoundManager sceneManager, Runnable skip) {
        removeSkipKeys();
        skipKeysScene = sceneManager.getPrimaryStage().getScene();
        skipKeys = e -> {
            javafx.scene.input.KeyCode code = e.getCode();
            if (code == javafx.scene.input.KeyCode.SPACE || code == javafx.scene.input.KeyCode.ENTER || code == javafx.scene.input.KeyCode.ESCAPE) {
                e.consume();
                skip.run();
            }
        };
        skipKeysScene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, skipKeys);
    }

    private static void removeSkipKeys() {
        if (skipKeys != null && skipKeysScene != null) skipKeysScene.removeEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, skipKeys);
        skipKeys = null;
        skipKeysScene = null;
    }

    /**
     * Disposes the media player and transitions to the gameplay screen.
     * <p>Called when: the video ends, an error occurs, or the player skips.</p>
     *
     * @param sceneManager The scene manager used to call {@code fadeOutAndSwitch}.
     * @param root         The cutscene {@link StackPane} to fade out.
     * @param team         List of character names passed to {@code startGame}.
     */
    private static void handleCleanup(SceneAndSoundManager sceneManager, StackPane root, List<String> team) {
        removeSkipKeys();
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        sceneManager.fadeOutAndSwitch(root, () -> sceneManager.startGame(team));
    }

    /**
     * Plays the ultimate skill cutscene for the specified character.
     * <p>
     * Selects the video file based on the operator's name:
     * <ul>
     *   <li>King Noctis  → {@code ulti_noctis.mp4}</li>
     *   <li>Kujo Jotaro  → {@code ulti_jotaro.mp4}</li>
     *   <li>Others       → {@code ulti_x.mp4}</li>
     * </ul>
     * Temporarily reduces BGM volume during playback and restores it when done.
     *
     * @param sceneManager The scene manager for BGM control and adding layers.
     * @param operatorName Name of the operator using the ultimate skill.
     * @param onFinished   Runnable executed after the cutscene ends or is skipped.
     */
    public static void playUltimateCutscene(SceneAndSoundManager sceneManager, String operatorName, Runnable onFinished) {
        if (!SceneAndSoundManager.isUltCutscenesOn()) { // the player turned the ultimate videos off in Settings
            onFinished.run();
            return;
        }
        sceneManager.fadeBGMToLow();

        StackPane ultRoot = new StackPane();
        ultRoot.setStyle("-fx-background-color: black;");

        Text ultText = new Text("ULTIMATE SKILL!");
        ultText.setStyle("-fx-font-size: 50px; -fx-fill: " + UI.Theme.GOLD_CSS + "; -fx-font-weight: bold;");
        ultRoot.getChildren().add(ultText);

        sceneManager.getMainRoot().getChildren().add(ultRoot);

        // Opening a video stalls the screen for a few frames, so it waits until the fade is over
        // and the title is standing still.
        ultRoot.setOpacity(0);
        FadeTransition in = new FadeTransition(Duration.millis(300), ultRoot);
        in.setFromValue(0.0);
        in.setToValue(1.0);
        in.setOnFinished(e -> startUltimateVideo(sceneManager, ultRoot, operatorName, onFinished));
        in.play();
    }

    private static void startUltimateVideo(SceneAndSoundManager sceneManager, StackPane ultRoot,
                                           String operatorName, Runnable onFinished) {
        AtomicBoolean isUltFinished = new AtomicBoolean(false);

        try {
            // Select video based on operator name
            String videoFileName = "";
            if (operatorName.equals("King Noctis")) videoFileName = "/cutscene/ulti_noctis.mp4";
            else if (operatorName.equals("Kujo Jotaro")) videoFileName = "/cutscene/ulti_jotaro.mp4";
            else videoFileName = "/cutscene/ulti_x.mp4";

            String videoPath = CutsceneControls.class.getResource(videoFileName).toExternalForm();
            Media media = new Media(videoPath);

            if (mediaPlayer != null) {
                try { mediaPlayer.dispose(); } catch (Exception ex) {}
            }

            MediaPlayer player = new MediaPlayer(media);
            mediaPlayer = player;
            player.setVolume(SceneAndSoundManager.getMasterVolume()); // videos follow the Master setting too
            MediaView mediaView = new MediaView(player);
            mediaView.setFitWidth(1280);
            mediaView.setFitHeight(720);
            mediaView.setPreserveRatio(false);

            PauseTransition watchdog = new PauseTransition(Duration.seconds(ULT_LOAD_LIMIT_SECONDS));
            player.setOnReady(() -> {
                Platform.runLater(() -> {
                    if (isUltFinished.get() || mediaPlayer != player) return; // skipped while it was getting ready
                    watchdog.stop(); // it is ready: from here on only the player can end it
                    ultRoot.getChildren().clear();
                    Text skipHint = new Text("Click or press Space to SKIP >>");
                    skipHint.setStyle("-fx-font-size: 20px; -fx-fill: gray;");
                    StackPane.setAlignment(skipHint, Pos.BOTTOM_RIGHT);
                    skipHint.setTranslateX(-20);
                    skipHint.setTranslateY(-20);
                    ultRoot.getChildren().addAll(mediaView, skipHint);
                    player.seek(Duration.ZERO);
                    player.play();
                });
            });

            Runnable endAction = () -> {
                if (!isUltFinished.getAndSet(true)) {
                    watchdog.stop();
                    removeSkipKeys();
                    // only paused here: closing a player costs several frames, so it waits for the next cutscene
                    if (mediaPlayer != null) mediaPlayer.pause();
                    sceneManager.fadeOutAndSwitch(ultRoot, () -> {
                        sceneManager.fadeBGMToNormal();
                        onFinished.run();
                    });
                }
            };

            player.setOnEndOfMedia(endAction);
            // if the video cannot be opened, or never becomes ready, carry on with the fight instead of freezing
            player.setOnError(endAction);
            watchdog.setOnFinished(ev -> endAction.run());
            watchdog.play();
            ultRoot.setOnMouseClicked(e -> endAction.run()); // click to skip
            installSkipKeys(sceneManager, endAction); // Space, Enter or Esc skips too

        } catch (Exception ex) {
            // Video not found — skip cutscene and continue
            if (!isUltFinished.getAndSet(true)) {
                removeSkipKeys();
                sceneManager.fadeBGMToNormal();
                sceneManager.getMainRoot().getChildren().remove(ultRoot);
                onFinished.run();
            }
        }
    }
}
