package UI;

import application.SceneAndSoundManager;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.AudioClip;

/**
 * Sprite animation controller for the character Kujo Jotaro.
 * <p>
 * Features a looping two-frame idle animation running on a background thread,
 * and coordinates with a {@link StandAnimate} instance to summon Star Platinum
 * at specific frames of each action.
 * </p>
 * <p>Extends {@link XAnimate}.</p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class JotaroAnimate extends XAnimate {
    private AudioClip attackSound;
    private AudioClip defenseSound;
    private AudioClip UltimateSound;
    private AudioClip standappearsound;

    private Thread animationThread;
    private StandAnimate stand;
    private Thread idleThread;
    private volatile boolean idleRunning = true;

    private Image[] frames = {
            new Image(getClass().getResourceAsStream("/Jotaro/frame_3.png")),
            new Image(getClass().getResourceAsStream("/Jotaro/frame_4.png"))
    };

    /**
     * Links a {@link StandAnimate} to this character so the Stand can be
     * summoned at the correct frame of each action animation.
     *
     * @param stand The {@link StandAnimate} instance to attach.
     */
    public void setStand(StandAnimate stand) {
        this.stand = stand;
    }

    /**
     * Starts a looping idle animation that alternates between 2 frames
     * on a background daemon thread.
     * Called automatically during construction and after each action finishes.
     */
    private void startIdleAnimation() {
        idleThread = new Thread(() -> {
            int frame = 0;
            while (idleRunning) {
                int index = frame % 2;
                Platform.runLater(() -> setImage(frames[index]));
                frame++;
                try { Thread.sleep(250); } catch (InterruptedException e) { break; }
            }
        });
        idleThread.setDaemon(true);
        idleThread.start();
    }

    /**
     * Constructs the Jotaro animation, loads all SFX clips,
     * and starts the idle animation loop automatically.
     */
    public JotaroAnimate() {
        super();
        this.setImage(frames[0]);
        this.setPreserveRatio(true);

        try {
            attackSound      = new AudioClip(getClass().getResource("/sound/callstand.wav").toExternalForm());
            standappearsound = new AudioClip(getClass().getResource("/sound/s_ap.wav").toExternalForm());
            defenseSound     = new AudioClip(getClass().getResource("/sound/callstand.wav").toExternalForm());
            UltimateSound    = new AudioClip(getClass().getResource("/sound/callstand.wav").toExternalForm());
        } catch (Exception e) { }

        startIdleAnimation();
    }

    /**
     * Plays the attack animation (10 frames).
     * The Stand is summoned to punch at frame 7.
     * Stops the idle loop before playing and restarts it afterwards.
     * Runs on a daemon thread.
     */
    @Override
    public void attack() {
        idleRunning = false;
        Image[] attackFrames = {
                new Image(getClass().getResourceAsStream("/Jotaro/attack_01.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_02.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_03.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_04.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_05.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_06.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_07.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_08.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_09.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_10.png"))
        };

        animationThread = new Thread(() -> {
            for (int i = 0; i < attackFrames.length; i++) {
                int frameIndex = i;
                Platform.runLater(() -> this.setImage(attackFrames[frameIndex]));

                try {
                    // Summon Stand at frame 7 for the finishing punch
                    if (i == 7 && stand != null) {
                        stand.attack();
                        Thread.sleep(200);
                    }
                    Thread.sleep(150);
                } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
            idleRunning = true;
            startIdleAnimation();
        });

        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(attackSound != null) attackSound.play(vol);
        if(standappearsound != null) standappearsound.play(vol);
    }

    /**
     * Plays the guard animation (6 frames).
     * The Stand steps forward to shield Jotaro at frame 1.
     * Stops the idle loop before playing and restarts it afterwards.
     * Runs on a daemon thread.
     */
    @Override
    public void guard() {
        idleRunning = false;
        Image[] guardFrames = {
                new Image(getClass().getResourceAsStream("/Jotaro/attack_01.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_02.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_03.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_04.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_05.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/attack_06.png"))
        };

        animationThread = new Thread(() -> {
            for (int i = 0; i < guardFrames.length; i++) {
                int frameIndex = i;
                Platform.runLater(() -> this.setImage(guardFrames[frameIndex]));
                try {
                    if (i == 1 && stand != null) {
                        stand.guard(); // Stand steps forward to defend
                    }
                    Thread.sleep(150);
                } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
            idleRunning = true;
            startIdleAnimation();
        });

        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(defenseSound != null) defenseSound.play(vol);
        if(standappearsound != null) standappearsound.play(vol);
    }

    /**
     * Plays the ORA ORA ultimate animation (10 frames).
     * The Stand is summoned to perform a barrage at frame 7.
     * A 5-second hold is applied at the final frame to let the Stand finish.
     * Stops the idle loop before playing and restarts it afterwards.
     * Runs on a daemon thread.
     */
    @Override
    public void ult() {
        idleRunning = false;
        Image[] ultFrames = {
                new Image(getClass().getResourceAsStream("/Jotaro/ult_01.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_02.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_03.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_04.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_05.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_06.png")), // pointing command pose
                new Image(getClass().getResourceAsStream("/Jotaro/ult_07.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_08.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_09.png")),
                new Image(getClass().getResourceAsStream("/Jotaro/ult_10.png")),
        };

        animationThread = new Thread(() -> {
            for (int i = 0; i < ultFrames.length; i++) {
                int frameIndex = i;
                Platform.runLater(() -> this.setImage(ultFrames[frameIndex]));
                try {
                    // Trigger Stand barrage at frame 7
                    if (i == 7 && stand != null) {
                        stand.ult();
                    }

                    // Hold the final frame for 5 seconds to let the Stand finish its barrage
                    if (i == 9) {
                        Thread.sleep(5000);
                    } else {
                        Thread.sleep(150);
                    }

                } catch (InterruptedException e) { break; }
            }
            Platform.runLater(() -> this.setImage(frames[0]));
            idleRunning = true;
            startIdleAnimation();
        });

        animationThread.setDaemon(true);
        animationThread.start();

        double vol = SceneAndSoundManager.getSfxVolume() * SceneAndSoundManager.getMasterVolume();
        if(UltimateSound != null) UltimateSound.play(vol);
        if(standappearsound != null) standappearsound.play(vol);
    }
}
