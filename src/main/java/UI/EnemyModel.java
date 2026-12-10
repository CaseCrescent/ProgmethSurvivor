package UI;

import character.Enemy;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * The boss: a lunge when it attacks, a flash when it is hit and a fall when it dies.
 * Other classes ask it where its front and its body are, so attacks reach the real boss.
 */
public class EnemyModel extends Pane {
    /** On-screen size of the boss picture. The visible body is about 260 px tall: a boss stands taller than its heroes (185 px). */
    private static final double SIZE = 297;
    private static final double HOME_FOOT_X = 230;
    private static final double HOME_GROUND_Y = 515;

    private final ImageView picture;
    private final double scale;
    private final int[] bounds;
    private final DropShadow dangerGlow = new DropShadow(40, Theme.ENEMY);
    private double left;
    private double top;
    private final DropShadow targetGlow = new DropShadow(30, Theme.ENEMY);
    private Timeline targetPulse;
    private boolean defeated;
    private boolean targetable;
    private ScaleTransition hoverGrow;

    public EnemyModel(Enemy enemy) {
        Image image = Images.get("/Progmeth.png");
        picture = new ImageView(image);
        picture.setFitWidth(SIZE);
        picture.setFitHeight(SIZE);
        scale = SIZE / image.getWidth();
        bounds = SpriteMetrics.bounds(image);
        getChildren().add(picture);
        placeByFeet(HOME_FOOT_X, HOME_GROUND_Y);

        setOnMouseEntered(e -> {
            if (defeated || !targetable) return;
            hoverGrow = new ScaleTransition(Duration.millis(150), picture);
            hoverGrow.setToX(1.1);
            hoverGrow.setToY(1.1);
            hoverGrow.play();
            picture.setEffect(dangerGlow);
        });
        setOnMouseExited(e -> {
            if (defeated) return;
            if (hoverGrow != null) hoverGrow.stop();
            ScaleTransition st = new ScaleTransition(Duration.millis(150), picture);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            picture.setEffect(null);
        });
    }

    /** Puts the centre of the visible body at footX and its lowest visible pixel on groundY. */
    public final void placeByFeet(double footX, double groundY) {
        double bodyCentre = (bounds[0] + bounds[2] + 1) / 2.0 * scale;
        setPosition(footX - bodyCentre, groundY - (bounds[3] + 1) * scale);
    }

    /** Pulses a red glow while the player is asked to choose a target. */
    public void setTargetable(boolean targetable) {
        this.targetable = targetable && !defeated;
        setCursor(this.targetable ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
        if (!this.targetable) { // undo a hover that was still showing
            if (hoverGrow != null) hoverGrow.stop();
            picture.setScaleX(1);
            picture.setScaleY(1);
            if (!defeated) picture.setEffect(null);
        }
        boolean pulsing = targetPulse != null;
        if (targetable && !defeated && pulsing) return; // already pulsing: do not restart the glow on every hover
        if (targetPulse != null) {
            targetPulse.stop();
            targetPulse = null;
        }
        if (!targetable || defeated) {
            setEffect(null);
            return;
        }
        setEffect(targetGlow);
        targetPulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(targetGlow.radiusProperty(), 12)),
                new KeyFrame(Duration.millis(600), new KeyValue(targetGlow.radiusProperty(), 40, Interpolator.EASE_BOTH)));
        targetPulse.setAutoReverse(true);
        targetPulse.setCycleCount(Animation.INDEFINITE);
        Director.play(targetPulse);
    }

    /** Top-left corner of the boss picture. */
    public final void setPosition(double x, double y) {
        left = x;
        top = y;
        picture.setX(x);
        picture.setY(y);
    }

    // ------------------------------------------------------------------ where the boss is

    /** Right edge of the visible body (the side facing the heroes). */
    public double getFrontX() {
        return left + (bounds[2] + 1) * scale;
    }

    /** Horizontal centre of the visible body. */
    public double getHitX() {
        return left + (bounds[0] + bounds[2] + 1) / 2.0 * scale;
    }

    /** Height of the chest, where hits land. */
    public double getHitY() {
        return top + (bounds[1] + (bounds[3] - bounds[1]) * 0.45) * scale;
    }

    /** Top of the visible body (for damage numbers). */
    public double getTopY() {
        return top + bounds[1] * scale;
    }

    /** Ground line under the visible body. */
    public double getFootY() {
        return top + (bounds[3] + 1) * scale;
    }

    // ------------------------------------------------------------------ reactions

    /**
     * Which blows of a barrage get the full flash and the thud: every third one and the last, so there is
     * never more than about one flash a second (WCAG 2.3.1). Shared so sound and picture cannot drift apart.
     */
    public static boolean isHeavyBlow(double share) {
        return share >= 1.0 || Math.round(share * 15) % 3 == 0;
    }

    /** A small shake without a flash, for the middle punches of a barrage (keeps flashes under 3 per second). */
    public void hitLight() {
        if (defeated) return;
        Fx.shake(picture, 4, 160);
    }

    /** A harder reaction for a critical hit: longer flash, bigger shake, a ring at the point of impact. */
    public void hitCritical() {
        if (defeated) return;
        Fx.flash(picture, 170);
        Fx.shake(picture, 12, 320);
        if (Fx.layer() != null) Fx.ring(Fx.layer(), getHitX(), getHitY(), Theme.CRIT, 120, 420);
    }

    /** Flash and shake when a hero lands a hit. */
    public void hit() {
        if (defeated) return;
        Fx.flash(picture, 100);
        Fx.shake(picture, 6, 220);
    }

    /** Short lunge toward the heroes; {@code onImpact} runs at the far point, {@code onDone} when back. */
    public void lunge(double distance, Runnable onImpact, Runnable onDone) {
        Sequence s = Sequence.create();
        s.tween(picture.translateXProperty(), 0, distance, 260, Interpolator.EASE_IN).pause(260);
        s.run(onImpact).pause(120);
        s.tween(picture.translateXProperty(), distance, 0, 320, Interpolator.EASE_BOTH).pause(320);
        s.play(onDone);
    }

    /** Falls over grey and fades out. */
    public void die(Runnable onDone) {
        if (defeated) return;
        defeated = true;
        setTargetable(false);
        picture.setEffect(new ColorAdjust(0, -1, -0.3, 0));
        Fx.shake(picture, 10, 500);
        Timeline fall = new Timeline(
                new KeyFrame(Duration.millis(900),
                        new KeyValue(picture.opacityProperty(), 0.0, Interpolator.EASE_IN),
                        new KeyValue(picture.translateYProperty(), 40, Interpolator.EASE_IN),
                        new KeyValue(picture.rotateProperty(), 12, Interpolator.EASE_IN)));
        fall.setOnFinished(e -> {
            if (onDone != null) onDone.run();
        });
        Director.play(fall);
    }

    public boolean isDefeated() {
        return defeated;
    }
}
