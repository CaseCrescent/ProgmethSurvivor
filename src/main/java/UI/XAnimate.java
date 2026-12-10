package UI;

import application.SceneAndSoundManager;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.shape.Ellipse;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;
import java.util.function.DoubleConsumer;

/**
 * Base class of every ally on the battlefield, and the complete animation of the operator "X".
 * <p>Every ally is placed by the centre of its feet on a shared ground line and drawn at one fixed
 * scale, so frames of different sizes never make the character jump or change size.</p>
 */
public class XAnimate extends ImageView {
    protected AudioClip attackSound;
    protected AudioClip defenseSound;
    protected AudioClip UltimateSound;

    private final Image[] frames = new Image[8];
    private Image idleFrame;
    private double scale = 1.0;
    private double footX;
    private double groundY;
    /** 0.5 = anchor on the picture centre, 1.0 = anchor on the right edge. */
    private double pivotFraction = 0.5;
    /** When true the picture is placed by where its feet really are, not by the middle of its canvas. */
    private boolean pivotOnFeet;
    private boolean defeated;
    /** How far a hero steps back when it dodges (away from the boss). */
    protected static final double DODGE_STEP = 60;
    private Ellipse guardAura;

    /** Builds the operator X, with his own pictures and sounds. */
    public XAnimate() {
        this(true);
    }

    /** Subclasses pass {@code false} so X's pictures and sounds are not loaded for nothing. */
    protected XAnimate(boolean loadXAssets) {
        setPreserveRatio(true);
        imageProperty().addListener((o, was, now) -> reanchor(now));

        DropShadow allyGlow = new DropShadow(40, Theme.ALLY);
        setOnMouseEntered(e -> {
            if (!defeated) setEffect(allyGlow);
        });
        setOnMouseExited(e -> {
            if (!defeated) setEffect(null);
        });

        if (loadXAssets) {
            for (int i = 0; i < frames.length; i++) frames[i] = load("/X/x_" + i + ".png");
            setIdleFrame(frames[0]);
            attackSound = Sfx.clip("/sound/snap_sound.wav");
            defenseSound = Sfx.clip("/sound/defense_sound.wav");
            UltimateSound = Sfx.clip("/sound/ultimate.wav");
        }
    }

    // ------------------------------------------------------------------ placement

    protected static Image load(String path) {
        return Images.get(path);
    }

    protected final void setIdleFrame(Image image) {
        idleFrame = image;
        setImage(image);
        reanchor(image);
    }

    private void reanchor(Image image) {
        if (image == null) return;
        double w = image.getWidth() * scale;
        double h = image.getHeight() * scale;
        double pivot = pivotOnFeet ? SpriteMetrics.feetCenterX(image) * scale : w * pivotFraction;
        setFitWidth(w);
        setFitHeight(h);
        setLayoutX(footX - pivot);
        // every picture rests on the ground by its own lowest visible pixel, whatever its canvas looks like
        setLayoutY(groundY + SpriteMetrics.bottomGap(image) * scale - h);
    }

    /** Puts the centre of the feet at (footX, groundY). */
    public void place(double footX, double groundY) {
        this.footX = footX;
        this.groundY = groundY;
        reanchor(getImage());
    }

    /** Draws every frame of this character at one fixed scale (screen pixels per picture pixel). */
    public void setScale(double scale) {
        this.scale = scale;
        reanchor(getImage());
    }

    /** Chooses the scale so that the visible body of the idle frame is this tall. */
    public void fitBodyHeight(double heightPx) {
        setScale(heightPx / SpriteMetrics.bodyHeight(idleFrame));
    }

    protected final void setPivotFraction(double fraction) {
        this.pivotFraction = fraction;
    }

    /** Use for pictures that are cropped tight around the pose, so the canvas middle means nothing. */
    protected final void setPivotOnFeet(boolean onFeet) {
        this.pivotOnFeet = onFeet;
    }

    public double getFootX() {
        return footX;
    }

    public double getGroundY() {
        return groundY;
    }

    public double getScale() {
        return scale;
    }

    /** Visible body height on screen. */
    public double bodyHeightPx() {
        return SpriteMetrics.bodyHeight(idleFrame) * scale;
    }

    /** Distance from the feet centre to the left tip of the visible pixels of a picture, on screen. */
    protected double reachLeft(Image image) {
        return (image.getWidth() * pivotFraction - SpriteMetrics.bounds(image)[0]) * scale;
    }

    /** Horizontal middle of the visible idle body on screen (where a health bar looks centred). */
    public double visibleCentreX() {
        int[] b = SpriteMetrics.bounds(idleFrame);
        double pivot = pivotOnFeet ? SpriteMetrics.feetCenterX(idleFrame) : idleFrame.getWidth() * pivotFraction;
        return footX + ((b[0] + b[2] + 1) / 2.0 - pivot) * scale;
    }

    /** The layer that holds this character, for effects. */
    protected Pane effects() {
        return Fx.layer();
    }

    // ------------------------------------------------------------------ life and look

    /** Flash and shake when the enemy hits this character. */
    public void hurt() {
        if (defeated) return;
        Fx.flash(this, 110);
        Fx.shake(this, 7, 240);
    }

    /** A harder hit (a critical from the boss): longer flash, bigger shake, ring. */
    public void hurtCritical() {
        if (defeated) return;
        Fx.flash(this, 170);
        Fx.shake(this, 14, 320);
        if (Fx.layer() != null) Fx.ring(Fx.layer(), footX, groundY - bodyHeightPx() * 0.5, Theme.CRIT, 90, 400);
    }

    /** Falls grey and faint when the character is out of the fight. */
    public void defeat() {
        if (defeated) return;
        defeated = true;
        removeGuardAura(false);
        setEffect(new ColorAdjust(0, -1, -0.35, 0));
        Timeline fall = new Timeline(
                new KeyFrame(Duration.millis(600),
                        new KeyValue(opacityProperty(), 0.4, Interpolator.EASE_OUT),
                        new KeyValue(translateYProperty(), 8, Interpolator.EASE_OUT)));
        Director.play(fall);
    }

    public boolean isDefeated() {
        return defeated;
    }

    /** Where the boss's strike should arrive: the hero's feet, or whatever stands guard in front of him. */
    public double getStrikeX() {
        return footX;
    }

    /** A thin ring at the feet while the hero's guard is up, so a guarding hero can be told from the others. */
    protected void raiseGuardAura() {
        Pane layer = Fx.layer();
        if (layer == null || guardAura != null || defeated) return;
        guardAura = new Ellipse(footX, groundY, 56, 13);
        guardAura.setFill(Theme.ALLY.deriveColor(0, 1, 1, 0.14));
        guardAura.setStroke(Theme.ALLY);
        guardAura.setStrokeWidth(2.5);
        guardAura.setMouseTransparent(true);
        layer.getChildren().add(guardAura);
    }

    private void removeGuardAura(boolean burst) {
        if (guardAura == null) return;
        Pane layer = Fx.layer();
        if (layer != null) {
            layer.getChildren().remove(guardAura);
            if (burst) Fx.ring(layer, footX, groundY - bodyHeightPx() * 0.5, Theme.ALLY, 70, 420);
        }
        guardAura = null;
    }

    /** The guard was used up by a hit. */
    public void guardBroken() {
        removeGuardAura(true);
    }

    /** Steps out of the way of a boss attack and comes back. */
    public void dodge() {
        if (defeated) return;
        double base = getTranslateX();
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(translateXProperty(), base), new KeyValue(opacityProperty(), 1.0)),
                new KeyFrame(Duration.millis(110), new KeyValue(translateXProperty(), base + DODGE_STEP, Interpolator.EASE_OUT),
                        new KeyValue(opacityProperty(), 0.55)),
                new KeyFrame(Duration.millis(330), new KeyValue(translateXProperty(), base + DODGE_STEP),
                        new KeyValue(opacityProperty(), 0.55)),
                new KeyFrame(Duration.millis(520), new KeyValue(translateXProperty(), base, Interpolator.EASE_BOTH),
                        new KeyValue(opacityProperty(), 1.0)));
        Director.play(t);
    }

    protected static void sfx(AudioClip clip) {
        Sfx.play(clip);
    }

    /** Runs {@code then} once it has been called {@code count} times. */
    protected static Runnable joinAll(int count, Runnable then) {
        int[] left = {count};
        return () -> {
            if (--left[0] == 0 && then != null) then.run();
        };
    }

    // ------------------------------------------------------------------ actions (X)

    /** X raises his hand and snaps (pictures 5 and 6, as in the original game). {@code onImpact} runs at the snap. */
    public void attack(EnemyModel boss, Runnable onImpact, Runnable onDone) {
        Sequence s = Sequence.create().frame(this, frames[5], 200).cue(attackSound).run(onImpact).frame(this, frames[6], 200);
        s.frame(this, frames[0], 0);
        s.play(onDone);
    }

    public void guard(Runnable onDone) {
        Sequence s = Sequence.create();
        for (int i = 0; i <= 4; i++) s.frame(this, frames[i], 200);
        s.cue(defenseSound).run(this::raiseGuardAura);
        s.frame(this, frames[0], 0);
        s.play(onDone);
    }

    /**
     * Ultimate. {@code onHit} receives the share (0..1) of the effect that has landed so far.
     * X's ultimate has no target: it heals and powers up himself.
     */
    public void ult(EnemyModel boss, DoubleConsumer onHit, Runnable onDone) {
        sfx(UltimateSound);
        Sequence s = Sequence.create().frame(this, frames[5], 350).cue(attackSound).frame(this, frames[6], 350);
        s.run(() -> {
            if (onHit != null) onHit.accept(1.0);
        });
        s.frame(this, frames[7], 1350).frame(this, frames[0], 0);
        s.play(onDone);
    }
}
