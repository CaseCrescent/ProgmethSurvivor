package UI;

import javafx.animation.Interpolator;
import javafx.scene.image.Image;
import java.util.function.DoubleConsumer;
import javafx.scene.media.AudioClip;

/**
 * King Noctis. Warp Strike: dashes to the boss, cuts, dashes back.
 * How far he travels is worked out from where the boss really stands.
 */
public class NoctisAnimate extends XAnimate {
    /** How far the blade tip goes into the boss. */
    private static final double SWORD_OVERLAP = 14;
    private static final double DASH_MS = 450;
    /** Gentle slide that puts the last picture of a move over the idle one, so he does not jump back. */
    private static final double SETTLE_MS = 110;
    private static final double MIN_SETTLE_PX = 4;

    private final Image[] frames = new Image[22];
    /** dash_0..8 then back_0..8. */
    private final Image[] dashFrames = new Image[18];

    public NoctisAnimate() {
        super(false);
        for (int i = 0; i < frames.length; i++) frames[i] = load("/Noctis/n_" + i + ".png");
        for (int i = 0; i < 9; i++) {
            dashFrames[i] = load("/Noctis/dash_" + i + ".png");
            dashFrames[9 + i] = load("/Noctis/back_" + i + ".png");
        }
        setIdleFrame(frames[0]);
        try {
            // slash_sound and noculti_sound use an uppercase .WAV extension: must match exactly inside the jar
            attackSound = Sfx.clip("/sound/slash_sound.WAV");
            defenseSound = Sfx.clip("/sound/block_sound.wav");
            UltimateSound = Sfx.clip("/sound/noculti_sound.WAV");
        } catch (Exception e) {
            // a missing sound must never stop the game
        }
    }

    /** Horizontal place of the head against the pivot (picture pixels). */
    private double headOffset(Image image) {
        return SpriteMetrics.headCentreX(image) - image.getWidth() * 0.5;
    }

    /** Ends a move: slides the last picture so its head is over the idle head, then shows the idle picture. */
    private void returnToIdle(Sequence s, Image last) {
        double dx = (headOffset(frames[0]) - headOffset(last)) * getScale();
        if (Math.abs(dx) >= MIN_SETTLE_PX) {
            s.tween(translateXProperty(), 0, dx, SETTLE_MS, Interpolator.EASE_BOTH);
            s.pause(SETTLE_MS + 1);
        }
        s.frame(this, frames[0], 0);
        s.snap(translateXProperty(), 0); // home again, whatever the settle left behind
    }

    /** How far the blade reaches in front of his feet during the cut. */
    private double swordReach() {
        // only picture 3 has the blade in front; in the later ones the furthest pixel is his boot
        return reachLeft(frames[3]);
    }

    @Override
    public void attack(EnemyModel boss, Runnable onImpact, Runnable onDone) {
        double dx = boss.getFrontX() - SWORD_OVERLAP + swordReach() - getFootX();
        Sequence s = Sequence.create();
        s.tween(translateXProperty(), getTranslateX(), dx, DASH_MS, Interpolator.EASE_OUT);
        for (int i = 0; i <= 8; i++) s.frame(this, dashFrames[i], 50);
        for (int i = 1; i <= 6; i++) {
            if (i == 3) { // picture 3 is the one with the blade out in front: the hit, and the sound of it
                s.cue(attackSound).run(onImpact);
            }
            s.frame(this, frames[i], i == 3 ? 150 : 100);
        }
        s.tween(translateXProperty(), dx, 0, DASH_MS, Interpolator.EASE_BOTH);
        for (int i = 9; i <= 17; i++) s.frame(this, dashFrames[i], 50);
        returnToIdle(s, dashFrames[17]);
        s.play(onDone);
    }

    @Override
    public void guard(Runnable onDone) {
        Sequence s = Sequence.create();
        for (int i = 7; i <= 12; i++) s.frame(this, frames[i], 113);
        s.cue(defenseSound).run(this::raiseGuardAura);
        returnToIdle(s, frames[12]);
        s.play(onDone);
    }

    /** Garuda: three surges while the water dragon rises (frames 18, 19, 20). */
    @Override
    public void ult(EnemyModel boss, DoubleConsumer onHit, Runnable onDone) {
        sfx(UltimateSound);
        Sequence s = Sequence.create();
        for (int i = 13; i <= 21; i++) {
            int hit = i - 17;
            if (hit >= 1 && hit <= 3) (hit == 1 ? s.cue(attackSound) : s).run(() -> { // one slash, on the first surge
                if (onHit != null) onHit.accept(hit / 3.0);
            });
            s.frame(this, frames[i], i == 17 ? 605 : 155);
        }
        returnToIdle(s, frames[21]);
        s.play(onDone);
    }
}
