package application;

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
        System.gc(); // free RAM before loading video

        StackPane cutsceneRoot = new StackPane();
        cutsceneRoot.setStyle("-fx-background-color: black;");

        Text infoText = new Text("NOW LOADING...");
        infoText.setStyle("-fx-font-size: 40px; -fx-fill: white; -fx-font-weight: bold;");

        Text skipText = new Text("Click anywhere to SKIP >>");
        skipText.setStyle("-fx-font-size: 20px; -fx-fill: gray;");
        StackPane.setAlignment(skipText, Pos.BOTTOM_RIGHT);
        skipText.setTranslateX(-20); skipText.setTranslateY(-20);
        skipText.setVisible(false);

        cutsceneRoot.getChildren().addAll(infoText, skipText);
        sceneManager.getMainRoot().getChildren().add(cutsceneRoot);
        sceneManager.fadeIn(cutsceneRoot);

        AtomicBoolean isFinished = new AtomicBoolean(false);

        // Short pause before starting the load to allow the UI to render first
        PauseTransition loadingPause = new PauseTransition(Duration.seconds(0.5));
        loadingPause.setOnFinished(e -> {
            try {
                String videoPath = CutsceneControls.class.getResource("/cutscene/intro.mp4").toExternalForm();
                Media media = new Media(videoPath);

                if (mediaPlayer != null) {
                    try { mediaPlayer.dispose(); } catch (Exception ex) {}
                }

                mediaPlayer = new MediaPlayer(media);
                MediaView mediaView = new MediaView(mediaPlayer);

                mediaView.setFitWidth(1280);
                mediaView.setFitHeight(720);
                mediaView.setPreserveRatio(false);

                mediaPlayer.setOnReady(() -> {
                    Platform.runLater(() -> {
                        cutsceneRoot.getChildren().clear();
                        cutsceneRoot.getChildren().addAll(mediaView, skipText);
                        skipText.setVisible(true);
                        mediaPlayer.seek(Duration.ZERO);
                        mediaPlayer.play();
                    });
                });

                mediaPlayer.setOnError(() -> {
                    if (!isFinished.getAndSet(true)) handleCleanup(sceneManager, cutsceneRoot, team);
                });

                mediaPlayer.setOnEndOfMedia(() -> {
                    if (!isFinished.getAndSet(true)) handleCleanup(sceneManager, cutsceneRoot, team);
                });

                cutsceneRoot.setOnMouseClicked(ev -> {
                    if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                        if (!isFinished.getAndSet(true)) {
                            mediaPlayer.stop();
                            handleCleanup(sceneManager, cutsceneRoot, team);
                        }
                    }
                });

            } catch (Exception ex) {
                // Video not found — skip directly after 2 seconds
                if (!isFinished.getAndSet(true)) {
                    PauseTransition mockDelay = new PauseTransition(Duration.seconds(2));
                    mockDelay.setOnFinished(ev -> sceneManager.startGame(team));
                    mockDelay.play();
                }
            }
        });
        loadingPause.play();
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
        sceneManager.fadeBGMToLow();
        System.gc();

        StackPane ultRoot = new StackPane();
        ultRoot.setStyle("-fx-background-color: black;");

        Text ultText = new Text("ULTIMATE SKILL!");
        ultText.setStyle("-fx-font-size: 50px; -fx-fill: #f1c40f; -fx-font-weight: bold;");
        ultRoot.getChildren().add(ultText);

        sceneManager.getMainRoot().getChildren().add(ultRoot);
        sceneManager.fadeIn(ultRoot);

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

            mediaPlayer = new MediaPlayer(media);
            MediaView mediaView = new MediaView(mediaPlayer);
            mediaView.setFitWidth(1280);
            mediaView.setFitHeight(720);
            mediaView.setPreserveRatio(false);

            mediaPlayer.setOnReady(() -> {
                Platform.runLater(() -> {
                    ultRoot.getChildren().clear();
                    ultRoot.getChildren().add(mediaView);
                    mediaPlayer.seek(Duration.ZERO);
                    mediaPlayer.play();
                });
            });

            Runnable endAction = () -> {
                if (!isUltFinished.getAndSet(true)) {
                    if (mediaPlayer != null) {
                        mediaPlayer.stop();
                        mediaPlayer.dispose();
                        mediaPlayer = null;
                    }
                    sceneManager.fadeOutAndSwitch(ultRoot, () -> {
                        sceneManager.fadeBGMToNormal();
                        onFinished.run();
                    });
                }
            };

            mediaPlayer.setOnEndOfMedia(endAction);
            ultRoot.setOnMouseClicked(e -> endAction.run()); // click to skip

        } catch (Exception ex) {
            // Video not found — skip cutscene and continue
            if (!isUltFinished.getAndSet(true)) {
                sceneManager.fadeBGMToNormal();
                sceneManager.getMainRoot().getChildren().remove(ultRoot);
                onFinished.run();
            }
        }
    }
}
