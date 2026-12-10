package UI;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;
import java.util.function.DoubleConsumer;

/** Kujo Jotaro. He poses while his Stand ({@link StandAnimate}) does the fighting. */
public class JotaroAnimate extends XAnimate {
    /** The Stand floats this far to the right of him. */
    private static final double STAND_OFFSET_X = 73;

    private final Image[] idleFrames = {load("/Jotaro/frame_3.png"), load("/Jotaro/frame_4.png")};
    private final Image[] attackFrames = new Image[10];
    private final Image[] ultFrames = new Image[10];
    private AudioClip standAppearSound;
    private StandAnimate stand;
    private Timeline idleLoop;
    /** True from the guard card until the boss's hit lands: the Stand then stands in front of him. */
    private boolean guarding;

    public JotaroAnimate() {
        super(false);
        for (int i = 0; i < 10; i++) {
            attackFrames[i] = load(String.format("/Jotaro/attack_%02d.png", i + 1));
            ultFrames[i] = load(String.format("/Jotaro/ult_%02d.png", i + 1));
        }
        // ult_08..10 are the same poses as j_7..j_9 but shrunk to fit a small canvas; j_7..j_9 are at true size
        for (int i = 7; i < 10; i++) ultFrames[i] = load("/Jotaro/j_" + i + ".png");
        setPivotOnFeet(true);
        setIdleFrame(idleFrames[0]);
        try {
            attackSound = Sfx.clip("/sound/callstand.wav");
            defenseSound = attackSound;
            UltimateSound = attackSound;
            standAppearSound = Sfx.clip("/sound/s_ap.wav");
        } catch (Exception e) {
            // a missing sound must never stop the game
        }
        startIdle();
    }

    public void setStand(StandAnimate stand) {
        this.stand = stand;
        placeStand();
    }

    @Override
    public void place(double footX, double groundY) {
        super.place(footX, groundY);
        placeStand();
    }

    private void placeStand() {
        if (stand != null) stand.place(getFootX() + STAND_OFFSET_X, getGroundY());
    }

    private void startIdle() {
        stopIdle();
        idleLoop = new Timeline(
                new KeyFrame(Duration.ZERO, e -> setImage(idleFrames[0])),
                new KeyFrame(Duration.millis(250), e -> setImage(idleFrames[1])),
                new KeyFrame(Duration.millis(500)));
        idleLoop.setCycleCount(Animation.INDEFINITE);
        Director.play(idleLoop);
    }

    private void stopIdle() {
        if (idleLoop != null) idleLoop.stop();
    }

    private Runnable finishWhenBothDone(Runnable onDone) {
        return joinAll(2, () -> {
            startIdle();
            if (guarding && stand != null) stand.holdGuard();
            if (onDone != null) onDone.run();
        });
    }

    @Override
    public void attack(EnemyModel boss, Runnable onImpact, Runnable onDone) {
        stopIdle();
        if (stand != null && stand.isGuarding()) stand.stepBack(250); // the Stand attacks from its usual spot
        sfx(attackSound);
        sfx(standAppearSound);
        Runnable both = finishWhenBothDone(onDone);
        Sequence s = Sequence.create();
        for (int i = 0; i < attackFrames.length; i++) {
            if (i == 7) {
                s.run(() -> {
                    if (stand != null) {
                        stand.attack(boss, onImpact, both);
                    } else {
                        if (onImpact != null) onImpact.run();
                        both.run();
                    }
                });
            }
            s.frame(this, attackFrames[i], i == 7 ? 350 : 150);
        }
        s.play(both);
    }

    @Override
    public void guard(Runnable onDone) {
        stopIdle();
        guarding = true;
        sfx(defenseSound);
        sfx(standAppearSound);
        Runnable both = finishWhenBothDone(onDone);
        Sequence s = Sequence.create();
        for (int i = 0; i < 6; i++) {
            if (i == 1) {
                s.run(() -> {
                    if (stand != null) stand.guard(both);
                    else both.run();
                });
            }
            s.frame(this, attackFrames[i], 150);
        }
        s.play(both);
    }

    @Override
    public void ult(EnemyModel boss, DoubleConsumer onHit, Runnable onDone) {
        stopIdle();
        if (stand != null && stand.isGuarding()) stand.stepBack(250);
        sfx(UltimateSound);
        sfx(standAppearSound);
        Runnable both = finishWhenBothDone(onDone);
        Sequence s = Sequence.create();
        for (int i = 0; i < ultFrames.length; i++) {
            if (i == 7) {
                s.run(() -> {
                    if (stand != null) {
                        stand.ult(boss, onHit, both);
                    } else {
                        if (onHit != null) onHit.accept(1.0);
                        both.run();
                    }
                });
            }
            s.frame(this, ultFrames[i], 150);
        }
        s.play(both);
    }

    /** The boss's hit lands: the Stand in front takes it and steps back. */
    @Override
    public void guardBroken() {
        if (!guarding) return;
        guarding = false;
        if (stand != null) stand.absorbHit();
    }

    /** The strike arrives at the Stand while it guards, not at Jotaro behind it. */
    @Override
    public double getStrikeX() {
        return guarding && stand != null ? stand.getFrontX() : super.getStrikeX();
    }

    @Override
    public void dodge() {
        super.dodge();
        if (stand != null && !stand.isGuarding()) stand.slide(DODGE_STEP);
    }

    @Override
    public void defeat() {
        if (isDefeated()) return; // called again after every action: the Stand must not vanish twice
        stopIdle();
        guarding = false;
        super.defeat();
        setImage(idleFrames[0]);
        if (stand != null) stand.vanish();
    }
}
