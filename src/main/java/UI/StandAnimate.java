package UI;

import application.SceneAndSoundManager;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;

/**
 * Sprite animation controller for Kujo Jotaro's Stand, Star Platinum.
 * <p>
 * Runs a looping idle animation on a background thread and supports three actions:
 * attack, guard, and a full ORA ORA barrage ultimate.
 * The {@code isActionRunning} flag prevents animation overlap.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class StandAnimate extends ImageView {

    private Image[] idleFrames;
    private volatile boolean running = true;
    /** Prevents overlapping animations from being triggered simultaneously. */
    private volatile boolean isActionRunning = false;

    private AudioClip attackSound;
    private AudioClip UltimateSound;

    /**
     * Constructs the Stand animation, loads idle frames and SFX clips,
     * and starts the idle animation loop automatically.
     */
    public StandAnimate() {
        idleFrames = new Image[]{
                new Image(getClass().getResourceAsStream("/Stand/1.png")),
                new Image(getClass().getResourceAsStream("/Stand/2.png")),
                new Image(getClass().getResourceAsStream("/Stand/3.png")),
        };

        this.setImage(idleFrames[0]);
        this.setOpacity(0.7);

        try {
            attackSound   = new AudioClip(getClass().getResource("/Stand/ora.wav").toExternalForm());
            UltimateSound = new AudioClip(getClass().getResource("/sound/oraora.wav").toExternalForm());
        } catch (Exception e) {}

        startIdleAnimation();
    }

    /**
     * Starts the looping idle animation that cycles through 3 frames on a
     * background daemon thread. Pauses automatically while an action is running.
     */
    private void startIdleAnimation() {
        setStandSize(100);
        Thread animThread = new Thread(() -> {
            int currentFrame = 0;
            while (running) {
                if (!isActionRunning) {
                    int frameIndex = currentFrame;
                    Platform.runLater(() -> this.setImage(idleFrames[frameIndex]));
                    currentFrame = (currentFrame + 1) % idleFrames.length;
                }
                try { Thread.sleep(200); } catch (InterruptedException e) { break; }
            }
        });
        animThread.setDaemon(true);
        animThread.start();
    }

    /**
     * Positions the Stand sprite on screen.
     *
     * @param x X-axis position (layout x).
     * @param y Y-axis position (layout y).
     */
    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }

    /**
     * Plays the Stand attack animation: moves forward, punches in 4 frames, then returns.
     * Does nothing if another action is already in progress.
     */
    public void attack() {
        if (isActionRunning) return;
        isActionRunning = true;

        Thread t = new Thread(() -> {
            double oldX = this.getLayoutX();
            double oldY = this.getLayoutY();

            // Move Stand close to the enemy
            Platform.runLater(() -> {
                this.setLayoutX(oldX - 500);
                this.setLayoutY(oldY - 55);
            });

            Image[] attackFrames = {
                    new Image(getClass().getResourceAsStream("/attack/frame_1.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_2.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_3.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_4.png"))
            };

            for (int i = 0; i < attackFrames.length; i++) {
                int index = i;
                Platform.runLater(() -> {
                    setImage(attackFrames[index]);
                    setStandSize(158);
                    setOpacity(1);
                });
                try { Thread.sleep(150); } catch (Exception e) { break; }
            }

            // Return to idle position
            Platform.runLater(() -> {
                this.setLayoutX(oldX);
                this.setLayoutY(oldY);
                this.setImage(idleFrames[0]);
                this.setOpacity(0.7);
                this.setStandSize(100);
            });

            double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
            if(attackSound != null) attackSound.play(vol);

            isActionRunning = false;
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Plays the Stand guard animation: slides forward to shield Jotaro in 3 frames, then returns.
     * Does nothing if another action is already in progress.
     */
    public void guard() {
        if (isActionRunning) return;
        isActionRunning = true;

        Thread t = new Thread(() -> {
            double oldX = this.getLayoutX();
            double oldY = this.getLayoutY();

            // Slide forward in front of Jotaro
            Platform.runLater(() -> {
                this.setLayoutX(oldX - 150);
                this.setLayoutY(oldY - 10);
            });

            Image[] guardFrames = {
                    new Image(getClass().getResourceAsStream("/Stand/1.png")),
                    new Image(getClass().getResourceAsStream("/Stand/2.png")),
                    new Image(getClass().getResourceAsStream("/Stand/3.png"))
            };

            for (int i = 0; i < guardFrames.length; i++) {
                int index = i;
                Platform.runLater(() -> {
                    setImage(guardFrames[index]);
                    setOpacity(1);
                    setStandSize(100);
                });
                try { Thread.sleep(200); } catch (Exception e) { break; }
            }

            // Return to idle position
            Platform.runLater(() -> {
                this.setLayoutX(oldX);
                this.setLayoutY(oldY);
                this.setImage(idleFrames[0]);
                this.setOpacity(0.7);
                this.setStandSize(100);
            });

            isActionRunning = false;
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Plays the full ORA ORA barrage ultimate animation in three phases:
     * <ol>
     *   <li><b>Phase 1</b> — Stand enlarges and takes a combat stance (frames 0–2).</li>
     *   <li><b>Phase 2</b> — Barrage mode: frames 1–10 looped 12 times at high speed.</li>
     *   <li><b>Phase 3</b> — Finishing blow, then Stand returns to idle position.</li>
     * </ol>
     * Does nothing if another action is already in progress.
     */
    public void ult() {
        if (isActionRunning) return;
        isActionRunning = true;

        Thread t = new Thread(() -> {
            double oldX = this.getLayoutX();
            double oldY = this.getLayoutY();
            Image[] attackFrames = {
                    new Image(getClass().getResourceAsStream("/attack/frame_1.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_2.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_3.png")),
                    new Image(getClass().getResourceAsStream("/attack/frame_4.png"))
            };

            // Load the 11 ultimate frames (ult_01 … ult_11)
            Image[] ultFrames = new Image[11];
            for(int i=0; i<11; i++) {
                String path = String.format("/Stand/ult_%02d.png", i+1);
                ultFrames[i] = new Image(getClass().getResourceAsStream(path));
            }

            double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
            if(UltimateSound != null) UltimateSound.play(vol);

            // Phase 1: Appear and take combat stance
            Platform.runLater(() -> {
                this.setLayoutX(oldX - 500);
                this.setLayoutY(oldY - 28);
                this.setImage(ultFrames[0]);
                this.setStandSize(112);
                this.setVisible(true);
            });
            try { Thread.sleep(400); } catch (Exception e) {}

            for(int i=0; i<=2; i++) {
                int idx = i;
                Platform.runLater(() -> {
                    setImage(ultFrames[idx]);
                    setStandSize(280);
                    setOpacity(1);
                });
                try { Thread.sleep(100); } catch (Exception e) {}
            }

            // Phase 2: Rapid barrage — cycle frames 1–10 for 12 rounds
            for (int round = 0; round < 12; round++) {
                for (int i = 1; i <= 10; i++) {
                    int idx = i;
                    Platform.runLater(() -> {
                        setImage(ultFrames[idx]);
                        setStandSize(280);
                        setOpacity(1);
                    });
                    try { Thread.sleep(25); } catch (Exception e) { break; } // rapid punch speed
                }
            }

            Platform.runLater(() -> {
                this.setLayoutX(oldX - 500);
                this.setLayoutY(oldY - 55);
            });

            // Phase 3: Finishing blow
            for (int i = 0; i < attackFrames.length; i++) {
                int index = i;
                Platform.runLater(() -> {
                    setImage(attackFrames[index]);
                    setStandSize(158);
                    setOpacity(1);
                });
                try { Thread.sleep(150); } catch (Exception e) { break; }
            }

            // Hide and return to idle
            Platform.runLater(() -> this.setVisible(false));
            try { Thread.sleep(50); } catch (Exception e) {}

            Platform.runLater(() -> {
                this.setLayoutX(oldX);
                this.setLayoutY(oldY);
                this.setImage(idleFrames[0]);
                this.setStandSize(100);
                this.setOpacity(0.7);
                this.setVisible(true);
            });

            isActionRunning = false;
        });
        t.setDaemon(true);
        t.start();
    }

    /**
     * Sets the Stand sprite width while preserving aspect ratio.
     *
     * @param size Desired width in pixels.
     */
    private void setStandSize(int size) {
        this.setFitWidth(size);
        this.setPreserveRatio(true);
    }
}
