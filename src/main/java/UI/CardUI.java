package UI;

import CardGame.Card;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Cursor;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * A clickable skill card. It can look unavailable (greyed), ready (glowing) or chosen.
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class CardUI extends StackPane {
    private final ImageView imageView;
    private Card logicalCard;
    private final DropShadow hoverGlow = new DropShadow(30, Theme.GOLD);
    private final DropShadow readyGlow = new DropShadow(26, Theme.ALLY);
    private final DropShadow chosenGlow = new DropShadow(34, Theme.GOLD);
    private final ColorAdjust greyed = new ColorAdjust(0, -0.85, -0.25, 0);
    private boolean available = true;
    private boolean ready;
    private boolean chosen;
    private boolean hovered;
    private java.util.function.Consumer<Boolean> hoverListener;

    public CardUI(Card logicalCard, String imagePath) {
        this.logicalCard = logicalCard;

        Image image = Images.get(imagePath);
        imageView = new ImageView(image);
        imageView.setFitWidth(140);
        imageView.setFitHeight(300);
        imageView.setPreserveRatio(true);
        getChildren().add(imageView);
        setCursor(Cursor.HAND);

        setOnMouseEntered(e -> {
            hovered = true;
            if (hoverListener != null) hoverListener.accept(true);
            settle(140);
            applyLook();
        });
        setOnMouseExited(e -> {
            hovered = false;
            if (hoverListener != null) hoverListener.accept(false);
            settle(120);
            applyLook();
        });
    }

    // ------------------------------------------------------------------ motion
    // One timeline per card, always stopped before the next one starts, and run through Director so Pause freezes it.

    private static final double HOVER_LIFT = -18, HOVER_SCALE = 1.10, HOVER_SCALE_UNUSABLE = 1.03;
    private static final double CHOSEN_LIFT = -24, CHOSEN_SCALE = 1.08;
    private static final double SUNK_DROP = 6, SUNK_SCALE = 0.94; // set back, without leaving the screen
    private Timeline motion;
    private boolean busy;   // a one-off motion (played, dealt in) is running; resting poses wait for it
    private boolean sunk;   // lowered while the boss has its turn
    private boolean popping; // showing the "used" pop

    private double restLift() {
        if (sunk) return SUNK_DROP;
        if (chosen) return CHOSEN_LIFT;
        return hovered && available ? HOVER_LIFT : 0;
    }

    private double restScale() {
        if (sunk) return SUNK_SCALE;
        if (chosen) return CHOSEN_SCALE;
        if (!hovered) return 1.0;
        return available ? HOVER_SCALE : HOVER_SCALE_UNUSABLE;
    }

    /** Moves to the pose the current state asks for. */
    private void settle(double millis) {
        if (busy) return;
        run(null, pose(millis, restLift(), restScale(), Interpolator.EASE_OUT));
    }

    private KeyFrame pose(double at, double lift, double scale, Interpolator ip) {
        return new KeyFrame(Duration.millis(at), new KeyValue(translateYProperty(), lift, ip),
                new KeyValue(scaleXProperty(), scale, ip), new KeyValue(scaleYProperty(), scale, ip));
    }

    private void run(Runnable after, KeyFrame... frames) {
        if (motion != null) motion.stop();
        motion = new Timeline(frames);
        if (after != null) motion.setOnFinished(e -> after.run());
        Director.play(motion);
    }

    /** A short pop when the card is used. */
    public void playUsed() {
        busy = true;
        popping = true; // keeps its colour until the pop is over, then greys
        run(this::doneBusy, pose(90, -30, 1.18, Interpolator.EASE_OUT), pose(250, 0, 1.0, Interpolator.EASE_IN));
    }

    /** Rises into place at the start of the player's turn, {@code delay} ms after the first card. */
    public void dealIn(double delay) {
        sunk = false;
        busy = true;
        setTranslateY(60);
        run(this::doneBusy, pose(delay, 60, 1.0, Interpolator.DISCRETE), pose(delay + 220, 0, 1.0, Interpolator.EASE_OUT));
    }

    /** Lowers the card out of the way for the boss's turn. */
    public void sink() {
        sunk = true;
        busy = false;
        popping = false;
        applyLook();
        settle(200);
    }

    private void doneBusy() {
        busy = false;
        if (popping) {
            popping = false;
            applyLook();
        }
        settle(100);
    }

    /** A "no" shake for a click on a card that cannot be used right now. */
    public void refuse() {
        setTranslateX(0); // a second click mid-shake must not push the card sideways for good
        Fx.shake(this, 6, 220);
    }

    public boolean isAvailable() {
        return available;
    }

    /** Called with true when the pointer enters the card and false when it leaves (used for the explanation line). */
    public void setHoverListener(java.util.function.Consumer<Boolean> listener) {
        this.hoverListener = listener;
    }

    /** False greys the card out: it cannot be used right now. */
    public void setAvailable(boolean available) {
        this.available = available;
        applyLook();
    }

    /** True makes the card glow: it is a special card that is ready (the ultimate with 3 orbs). */
    public void setReady(boolean ready) {
        this.ready = ready;
        applyLook();
    }

    /** One pop to mark that the ultimate has filled up. False if the card is mid-motion and it should be tried again. */
    public boolean popReady() {
        if (busy) return false;
        busy = true;
        run(this::doneBusy, pose(130, -12, 1.12, Interpolator.EASE_OUT), pose(260, 0, 1.0, Interpolator.EASE_IN));
        return true;
    }

    /** True marks the card as the one the player has chosen. */
    public void setChosen(boolean chosen) {
        boolean changed = chosen != this.chosen;
        this.chosen = chosen;
        applyLook();
        if (changed) settle(140);
    }

    private void applyLook() {
        Effect effect = null;
        boolean lit = available || popping;
        if (!lit) {
            effect = greyed;
        } else if (hovered) {
            effect = hoverGlow;
        } else if (chosen) {
            effect = chosenGlow;
        } else if (ready) {
            effect = readyGlow;
        }
        setEffect(effect);
        setOpacity(lit ? 1.0 : 0.6);
    }

    public Card getLogicalCard() { return logicalCard; }

    public void setLogicalCard(Card logicalCard) {
        this.logicalCard = logicalCard;
    }

    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
