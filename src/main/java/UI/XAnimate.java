package UI;

import application.SceneAndSoundManager;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;

/**
 * Base animation class for all playable characters.
 * <p>
 * Uses a background daemon thread to cycle through sprite frames
 * without blocking the JavaFX UI thread.
 * Subclasses (e.g. {@link NoctisAnimate}, {@link JotaroAnimate}) override
 * {@link #attack()}, {@link #guard()}, and {@link #ult()} to provide
 * character-specific animations and sound effects.
 * </p>
 */
public class XAnimate extends ImageView {
    /** Sound effect played when the character performs an attack. */
    protected AudioClip attackSound;
    /** Sound effect played when the character enters the guard state. */
    protected AudioClip defenseSound;
    /** Sound effect played when the character uses the ultimate skill. */
    protected AudioClip UltimateSound;
    /** Background thread used to cycle through animation frames. */
    protected Thread animationThread;

    private Image[] frames = {
            new Image(getClass().getResourceAsStream("/X/x_0.png")),
            new Image(getClass().getResourceAsStream("/X/x_1.png")),
            new Image(getClass().getResourceAsStream("/X/x_2.png")),
            new Image(getClass().getResourceAsStream("/X/x_3.png")),
            new Image(getClass().getResourceAsStream("/X/x_4.png")),
            new Image(getClass().getResourceAsStream("/X/x_5.png")),
            new Image(getClass().getResourceAsStream("/X/x_6.png")),
            new Image(getClass().getResourceAsStream("/X/x_7.png")),
    };

    /**
     * Constructs the base character animation, loads sprite frames,
     * SFX clips, and attaches an ally-glow hover effect.
     */
    public XAnimate() {
        this.setImage(frames[0]);
        this.setFitWidth(240);
        this.setFitHeight(240);

        attackSound  = new AudioClip(getClass().getResource("/sound/snap_sound.wav").toExternalForm());
        defenseSound = new AudioClip(getClass().getResource("/sound/defense_sound.wav").toExternalForm());
        UltimateSound = new AudioClip(getClass().getResource("/sound/ultimate.wav").toExternalForm());

        // Cyan glow when hovering over an ally character
        javafx.scene.effect.DropShadow allyGlow = new javafx.scene.effect.DropShadow(40, javafx.scene.paint.Color.AQUA);
        this.setOnMouseEntered(e -> this.setEffect(allyGlow));
        this.setOnMouseExited(e -> this.setEffect(null));
    }

    /**
     * Plays the attack animation for the default character (X).
     * Runs on a daemon thread; plays frames 5–6 then returns to idle.
     */
    public void attack() {
        animationThread = new Thread(() -> {
            for (int i = 5; i <= 6; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(frames[index]));
                try { Thread.sleep(200); } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
        });
        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        attackSound.play(vol);
    }

    /**
     * Plays the guard animation for the default character (X).
     * Runs on a daemon thread; plays frames 0–4 then returns to idle.
     */
    public void guard() {
        animationThread = new Thread(() -> {
            for (int i = 0; i <= 4; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(frames[index]));
                try { Thread.sleep(200); } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
        });
        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        defenseSound.play(vol);
    }

    /**
     * Plays the ultimate skill animation for the default character (X).
     * Runs on a daemon thread; plays frames 5–7 with a hold on the final frame,
     * then returns to idle.
     */
    public void ult() {
        animationThread = new Thread(() -> {
            for (int i = 5; i <= 7; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(frames[index]));
                try {
                    Thread.sleep(350);
                    if(index == 7) Thread.sleep(1000); // hold on final frame
                } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
        });
        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        attackSound.setVolume(vol);
        UltimateSound.setVolume(vol);
        attackSound.play();
        UltimateSound.play();
    }

    /**
     * Positions this sprite within its parent pane using layout coordinates.
     * <p>
     * Uses {@code setLayoutX/Y} instead of {@code setX/Y} because this
     * {@link ImageView} is added to a {@link javafx.scene.layout.Pane},
     * where {@code setX/Y} has no effect on the layout system.
     * </p>
     *
     * @param x X-axis position (layout x).
     * @param y Y-axis position (layout y).
     */
    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
