package UI;

import application.SceneAndSoundManager;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;
import java.util.function.DoubleConsumer;

/**
 * Jotaro's Stand. It floats behind him, rushes to the boss to punch, and barrages on the ultimate.
 * Its pictures come in different canvas sizes, so each action fixes one scale and places the
 * picture by its feet.
 */
public class StandAnimate extends ImageView {
    /** The idle pictures are 31 px wide and drawn 100 px wide. */
    private static final double IDLE_SCALE = 100.0 / 31;
    /** Punch pictures show a smaller body inside the same canvas, so they are drawn larger (158 px). */
    private static final double ATTACK_SCALE = 158.0 / 31;
    /** The ultimate pictures are drawn larger inside their canvas (64 px tall body against 61), so the scale is lowered to keep the Stand the same height. */
    private static final double ULT_SCALE = IDLE_SCALE * 61.0 / 64.0;
    /** The wind-up picture (ult_01) draws the body only 48 px tall inside its canvas, against 61 px for the idle pictures, so it is drawn larger to match. */
    private static final double ULT_WINDUP_SCALE = IDLE_SCALE * 61.0 / 48.0;
    /** The Stand hovers this far above the ground its master stands on. */
    private static final double IDLE_LIFT = 15;
    private static final double PUNCH_OVERLAP = 25;
    private static final int BARRAGE_ROUNDS = 12;
    /** How long the Stand takes to come down from its hover to the ground (and back up). */
    private static final double LIFT_MS = 140;

    private final Image[] idleFrames = new Image[3];
    private final Image[] attackFrames = new Image[4];
    private final Image[] ultFrames = new Image[11];
    private static final String PUNCH_SOUND = "/sound/attack.wav";
    private AudioClip attackSound;
    private AudioClip ultimateSound;

    private double footX;
    private double hostGround;
    private double groundY;
    private double scale = IDLE_SCALE;
    /** Empty rows under the feet of the current picture set (picture pixels). */
    private double gap;
    /** True: pivot on the feet centre of each picture; false: on the centre of the canvas. */
    private boolean pivotOnFeet;
    private Timeline idleLoop;
    /** Where the Stand stands while it guards: this far left of its idle spot, which is in front of its master. */
    private static final double FRONT_DX = -150;
    private boolean guarding;

    public StandAnimate() {
        for (int i = 0; i < idleFrames.length; i++) idleFrames[i] = load("/Stand/" + (i + 1) + ".png");
        for (int i = 0; i < attackFrames.length; i++) attackFrames[i] = load("/attack/frame_" + (i + 1) + ".png");
        for (int i = 0; i < ultFrames.length; i++) ultFrames[i] = load(String.format("/Stand/ult_%02d.png", i + 1));
        setPreserveRatio(true);
        imageProperty().addListener((o, was, now) -> reanchor(now));
        setOpacity(0.7);
        try {
            attackSound = Sfx.clip("/Stand/ora.wav");
            ultimateSound = Sfx.clip("/sound/oraora.wav");
        } catch (Exception e) {
            // a missing sound must never stop the game
        }
        setImage(idleFrames[0]);
        startIdle();
    }

    private static Image load(String path) {
        return Images.get(path);
    }

    // ------------------------------------------------------------------ placement

    /** Idle spot: the Stand's feet centre over footX, hovering above the ground of its master. */
    public void place(double footX, double hostGround) {
        this.footX = footX;
        this.hostGround = hostGround;
        enterIdlePose();
    }

    private void enterIdlePose() {
        scale = IDLE_SCALE;
        pivotOnFeet = false;
        gap = 0;
        groundY = hostGround - IDLE_LIFT;
        reanchor(getImage());
    }

    private void enterPose(double newScale, boolean feetPivot, double newGap, double ground) {
        scale = newScale;
        pivotOnFeet = feetPivot;
        gap = newGap;
        groundY = ground;
        reanchor(getImage());
    }

    private void reanchor(Image image) {
        if (image == null) return;
        double sc = image == ultFrames[0] ? ULT_WINDUP_SCALE : scale; // each picture is drawn at the scale that gives the Stand its true size
        double w = image.getWidth() * sc;
        double h = image.getHeight() * sc;
        double pivot = pivotOnFeet ? SpriteMetrics.feetCenterX(image) : image.getWidth() / 2.0;
        setFitWidth(w);
        setFitHeight(h);
        setLayoutX(footX - pivot * sc);
        setLayoutY(groundY + gap * sc - h);
    }

    private void startIdle() {
        stopIdle();
        idleLoop = new Timeline();
        for (int i = 0; i < idleFrames.length; i++) {
            Image image = idleFrames[i];
            idleLoop.getKeyFrames().add(new KeyFrame(Duration.millis(i * 200), e -> setImage(image)));
        }
        idleLoop.getKeyFrames().add(new KeyFrame(Duration.millis(idleFrames.length * 200)));
        idleLoop.setCycleCount(Animation.INDEFINITE);
        Director.play(idleLoop);
    }

    private void stopIdle() {
        if (idleLoop != null) idleLoop.stop();
    }

    /**
     * Back to hovering. The idle picture is set in the same instant as the idle size, so a punch picture is never
     * shown for a moment at the idle size. {@code fromGround}: the Stand was fighting on the ground, so it rises
     * to its hover instead of jumping up.
     */
    private void backToIdle(boolean fromGround) {
        setTranslateX(0);
        setOpacity(0.7);
        setImage(idleFrames[0]);
        enterIdlePose();
        startIdle();
        if (!fromGround) setTranslateY(0);
        // from the ground the caller adds {@link #riseFromGround} to its sequence, so the rise is part of the same timeline
    }

    /** Adds the rise from the ground back to the hover, after {@code backToIdle(true)}. Runs alongside, does not delay the end. */
    private static void riseFromGround(Sequence s, StandAnimate stand) {
        s.tween(stand.translateYProperty(), IDLE_LIFT, 0, LIFT_MS, Interpolator.EASE_BOTH);
    }

    private static void sfx(AudioClip clip) {
        Sfx.play(clip);
    }

    private Pane effects() {
        return Fx.layer();
    }

    // ------------------------------------------------------------------ actions

    /** Rushes to the boss and punches. {@code onImpact} runs when the fist lands. */
    public void attack(EnemyModel boss, Runnable onImpact, Runnable onDone) {
        double reach = attackFrames[0].getWidth() / 2.0 * ATTACK_SCALE;
        double dx = boss.getFrontX() - PUNCH_OVERLAP + reach - footX;
        double refGap = SpriteMetrics.bottomGap(attackFrames[0]);
        Sequence s = Sequence.create();
        s.run(() -> {
            stopIdle();
            setOpacity(1);
            enterPose(ATTACK_SCALE, false, refGap, hostGround);
        });
        s.tween(translateXProperty(), 0, dx, 180, Interpolator.EASE_OUT);
        s.tween(translateYProperty(), -IDLE_LIFT, 0, LIFT_MS, Interpolator.EASE_BOTH); // comes down from the hover
        s.frame(this, attackFrames[0], 180).frame(this, attackFrames[1], 150);
        s.cue(attackSound).cue(Sfx.clip(PUNCH_SOUND)).run(() -> {
            if (onImpact != null) onImpact.run();
            Pane layer = effects();
            if (layer != null) Fx.ring(layer, boss.getHitX(), boss.getHitY(), Theme.GOLD, 70, 380);
        });
        s.frame(this, attackFrames[2], 150).frame(this, attackFrames[3], 150);
        s.tween(translateXProperty(), dx, 0, 220, Interpolator.EASE_BOTH).pause(220);
        s.run(() -> backToIdle(true));
        riseFromGround(s, this);
        s.play(onDone);
    }

    public boolean isGuarding() {
        return guarding;
    }

    /** Where the Stand stands while it guards. */
    public double getFrontX() {
        return footX + FRONT_DX;
    }

    /** Steps in front of its master and stays there until the boss's hit lands on it. */
    public void guard(Runnable onDone) {
        Sequence s = Sequence.create();
        s.run(() -> {
            stopIdle();
            setOpacity(1);
        });
        if (!guarding) s.tween(translateXProperty(), 0, FRONT_DX, 140, Interpolator.EASE_OUT);
        for (Image image : idleFrames) s.frame(this, image, 200);
        s.run(() -> {
            Pane layer = effects();
            if (layer != null) Fx.ring(layer, footX + FRONT_DX, groundY - 90, Theme.ALLY, 80, 420);
            guarding = true;
            startIdle();
        });
        s.play(onDone);
    }

    /** Back in front after its master has acted (the guard is still up). */
    public void holdGuard() {
        guarding = true;
        stopIdle();
        setOpacity(1);
        Sequence s = Sequence.create();
        s.tween(translateXProperty(), getTranslateX(), FRONT_DX, 160, Interpolator.EASE_OUT);
        s.run(this::startIdle);
        s.play(() -> {});
    }

    /** Glides behind its master so an attack starts from the usual spot. The guard is still up. */
    public void stepBack(double millis) {
        stopIdle();
        Sequence s = Sequence.create();
        s.tween(translateXProperty(), getTranslateX(), 0, millis, Interpolator.EASE_BOTH);
        s.run(() -> {
            setOpacity(0.7);
            startIdle();
        });
        s.play(() -> {});
    }

    /** The boss's hit lands on the Stand in front: a red ring and flash, then it steps back. The guard is used up. */
    public void absorbHit() {
        guarding = false;
        Pane layer = effects();
        if (layer != null) Fx.ring(layer, footX + getTranslateX(), groundY - 90, Theme.ENEMY, 70, 380);
        Fx.flash(this, 120);
        Sequence s = Sequence.create();
        s.pause(260);
        s.tween(translateXProperty(), getTranslateX(), 0, 240, Interpolator.EASE_BOTH);
        s.run(() -> backToIdle(false));
        s.play(() -> {});
    }

    /** Steps aside with its master when the master dodges. */
    public void slide(double step) {
        double base = getTranslateX();
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(translateXProperty(), base)),
                new KeyFrame(Duration.millis(110), new KeyValue(translateXProperty(), base + step, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(330), new KeyValue(translateXProperty(), base + step)),
                new KeyFrame(Duration.millis(520), new KeyValue(translateXProperty(), base, Interpolator.EASE_BOTH)));
        Director.play(t);
    }

    /**
     * Barrage. {@code onHit} receives how much of the total damage has landed (0..1) after each
     * round of punches and 1.0 on the final blow.
     */
    public void ult(EnemyModel boss, DoubleConsumer onHit, Runnable onDone) {
        double maxReach = 0;
        for (Image image : ultFrames) maxReach = Math.max(maxReach, SpriteMetrics.feetCenterX(image) * ULT_SCALE);
        double ultDx = boss.getFrontX() - PUNCH_OVERLAP + maxReach - footX;
        double blowDx = boss.getFrontX() - PUNCH_OVERLAP + attackFrames[0].getWidth() / 2.0 * ATTACK_SCALE - footX;
        double blowGap = SpriteMetrics.bottomGap(attackFrames[0]);

        Sequence s = Sequence.create();
        s.run(() -> {
            stopIdle();
            setOpacity(1);
            sfx(ultimateSound);
            enterPose(ULT_SCALE, true, 0, hostGround);
        });
        s.tween(translateXProperty(), 0, ultDx, 320, Interpolator.EASE_OUT);
        s.tween(translateYProperty(), -IDLE_LIFT, 0, LIFT_MS, Interpolator.EASE_BOTH); // comes down from the hover
        s.frame(this, ultFrames[0], 400);
        for (int i = 0; i <= 2; i++) s.frame(this, ultFrames[i], 100);
        // it presses in towards the boss while it barrages, arriving exactly at the spot of the final blow
        s.tween(translateXProperty(), ultDx, blowDx, BARRAGE_ROUNDS * 250.0, Interpolator.LINEAR);
        for (int round = 0; round < BARRAGE_ROUNDS; round++) {
            for (int i = 1; i <= 10; i++) s.frame(this, ultFrames[i], 25);
            double share = 0.8 * (round + 1) / BARRAGE_ROUNDS;
            if (EnemyModel.isHeavyBlow(share)) s.cue(Sfx.clip(PUNCH_SOUND));
            s.run(() -> {
                if (onHit != null) onHit.accept(share);
            });
        }
        s.run(() -> {
            setTranslateX(blowDx);
            enterPose(ATTACK_SCALE, false, blowGap, hostGround);
        });
        s.frame(this, attackFrames[0], 150).frame(this, attackFrames[1], 150);
        s.cue(attackSound).cue(Sfx.clip(PUNCH_SOUND)).run(() -> {
            if (onHit != null) onHit.accept(1.0);
            Pane layer = effects();
            if (layer != null) Fx.ring(layer, boss.getHitX(), boss.getHitY(), Theme.GOLD, 110, 500);
        });
        s.frame(this, attackFrames[2], 150).frame(this, attackFrames[3], 150);
        s.tween(translateXProperty(), blowDx, 0, 250, Interpolator.EASE_BOTH).pause(250);
        s.run(() -> backToIdle(true));
        riseFromGround(s, this);
        s.play(onDone);
    }

    /** Fades away when its master is defeated. */
    public void vanish() {
        stopIdle();
        Timeline fade = new Timeline(new KeyFrame(Duration.millis(500),
                new javafx.animation.KeyValue(opacityProperty(), 0.0)));
        Director.play(fade);
    }
}
