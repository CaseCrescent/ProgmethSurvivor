package UI;

import application.SceneAndSoundManager;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

/**
 * Sprite animation controller for the character King Noctis.
 * <p>
 * Features a three-phase Warp Strike attack animation that uses
 * {@link TranslateTransition} to physically move the sprite towards and
 * away from the enemy.
 * </p>
 * <p>Extends {@link XAnimate}.</p>
 */
public class NoctisAnimate extends XAnimate {
    private AudioClip attackSound;
    private AudioClip defenseSound;
    private AudioClip UltimateSound;
    private Thread animationThread;

    /** Width used during idle/normal frames (set by Gameplay.java). */
    private static final double IDLE_WIDTH  = 205;
    /**
     * Width used during guard/ult frames.
     * These frame images have a wider canvas, so a larger fitWidth is needed
     * to render the character at the same apparent size as attack frames.
     * Adjust this value if the size still looks off.
     */
    private static final double ACTION_WIDTH = 269;

    private Image[] frames = {
            new Image(getClass().getResourceAsStream("/Noctis/n_0.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_1.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_2.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_3.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_4.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_5.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_6.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_7.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_8.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_9.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_10.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_11.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_12.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_13.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_14.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_15.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_16.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_17.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_18.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_19.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_20.png")),
            new Image(getClass().getResourceAsStream("/Noctis/n_21.png"))
    };

    private Image[] dashFrames = {
            new Image(getClass().getResourceAsStream("/Noctis/dash_0.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_1.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_2.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_3.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_4.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_5.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_6.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_7.png")),
            new Image(getClass().getResourceAsStream("/Noctis/dash_8.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_0.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_1.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_2.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_3.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_4.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_5.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_6.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_7.png")),
            new Image(getClass().getResourceAsStream("/Noctis/back_8.png"))
    };

    /**
     * Constructs the Noctis animation, sets the initial idle frame,
     * and loads all SFX clips.
     */
    public NoctisAnimate() {
        super();
        this.setImage(frames[0]);
        this.setPreserveRatio(true);

        try {
            // Note: slash_sound and noculti_sound use uppercase .WAV extension
            // must match exactly since JAR filesystem is case-sensitive
            attackSound   = new AudioClip(getClass().getResource("/sound/slash_sound.WAV").toExternalForm());
            defenseSound  = new AudioClip(getClass().getResource("/sound/block_sound.wav").toExternalForm());
            UltimateSound = new AudioClip(getClass().getResource("/sound/noculti_sound.WAV").toExternalForm());
        } catch (Exception e) {}
    }

    /**
     * Expands the sprite to ACTION_WIDTH and shifts it left to compensate,
     * so the character stays visually centred instead of sliding right.
     */
    private void expandToActionSize() {
        double shift = (ACTION_WIDTH - IDLE_WIDTH) / 2.0;
        this.setFitWidth(ACTION_WIDTH);
        this.setTranslateX(this.getTranslateX() - shift);
    }

    /**
     * Restores the sprite back to IDLE_WIDTH and reverses the position shift.
     */
    private void restoreIdleSize() {
        double shift = (ACTION_WIDTH - IDLE_WIDTH) / 2.0;
        this.setTranslateX(this.getTranslateX() + shift);
        this.setFitWidth(IDLE_WIDTH);
    }

    /**
     * Plays the Warp Strike attack animation in three phases:
     * <ol>
     *   <li><b>Dash Forward</b> — sprite translates toward the enemy.</li>
     *   <li><b>Attack</b> — sword-swing frames play at the enemy's position.</li>
     *   <li><b>Dash Back</b> — sprite translates back to its original position.</li>
     * </ol>
     * Runs on a daemon thread.
     */
    @Override
    public void attack() {
        double dashDistance = -460;
        long dashSpeed  = 50;
        long attackSpeed = 100;

        animationThread = new Thread(() -> {
            // Phase 1: Dash forward
            Platform.runLater(() -> {
                TranslateTransition moveForward = new TranslateTransition(Duration.millis(dashSpeed * 9), this);
                moveForward.setByX(dashDistance);
                moveForward.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
                moveForward.play();
            });

            for (int i = 0; i <= 8; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(dashFrames[index]));
                try { Thread.sleep(dashSpeed); } catch (InterruptedException e) { return; }
            }

            // Phase 2: Attack frames
            for (int i = 1; i <= 6; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(frames[index]));
                try {
                    if (i == 5) Thread.sleep(attackSpeed + 50);
                    else Thread.sleep(attackSpeed);
                } catch (InterruptedException e) { return; }
            }

            // Phase 3: Dash back
            Platform.runLater(() -> {
                TranslateTransition moveBack = new TranslateTransition(Duration.millis(dashSpeed * 9), this);
                moveBack.setToX(0);
                moveBack.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
                moveBack.play();
            });

            for (int i = 9; i <= 17; i++) {
                int index = i;
                Platform.runLater(() -> this.setImage(dashFrames[index]));
                try { Thread.sleep(dashSpeed); } catch (InterruptedException e) { return; }
            }

            Platform.runLater(() -> this.setImage(frames[0]));
        });

        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(attackSound != null) attackSound.play(vol);
    }

    /**
     * Plays the guard animation using frames 7–12, then returns to idle.
     * Expands sprite width to compensate for the wider canvas of guard frames.
     * Runs on a daemon thread.
     */
    @Override
    public void guard() {
        animationThread = new Thread(() -> {
            // Expand size and compensate position so character doesn't slide
            Platform.runLater(this::expandToActionSize);

            for (int i = 7; i <= 12; i++) {
                int frameIndex = i;
                Platform.runLater(() -> this.setImage(frames[frameIndex]));
                try { Thread.sleep(113); } catch (InterruptedException e) { break; }
            }

            Platform.runLater(() -> {
                this.setImage(frames[0]);
                restoreIdleSize(); // restore original size and position
            });
        });
        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(defenseSound != null) defenseSound.play(vol);
    }

    /**
     * Plays the Garuda ultimate animation using frames 13–21.
     * A longer delay is inserted at frame 17 to emphasise the finishing pose.
     * Expands sprite width to compensate for the wider canvas of ult frames.
     * Runs on a daemon thread.
     */
    @Override
    public void ult() {
        animationThread = new Thread(() -> {
            // Expand size and compensate position so character doesn't slide
            Platform.runLater(this::expandToActionSize);

            for (int i = 13; i <= 21; i++) {
                int frameIndex = i;
                Platform.runLater(() -> this.setImage(frames[frameIndex]));
                try {
                    Thread.sleep(155);
                    if(frameIndex == 17) Thread.sleep(450);
                } catch (InterruptedException e) { break; }
            }

            Platform.runLater(() -> {
                this.setImage(frames[0]);
                restoreIdleSize(); // restore original size and position
            });
        });
        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(UltimateSound != null) UltimateSound.play(vol);
        if(attackSound != null) attackSound.play(vol);
    }
}