package UI;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.value.WritableValue;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

/**
 * Builds one timed sequence (frames, actions, movements) that plays on the JavaFX clock,
 * can be paused, and reports when it is done. Replaces the old sleeping background threads.
 */
public final class Sequence {
    private final Timeline timeline = new Timeline();
    private double cursor;

    public static Sequence create() {
        return new Sequence();
    }

    /** Shows the picture now and moves the cursor forward by the hold time. */
    public Sequence frame(ImageView view, Image image, double holdMillis) {
        at(cursor, () -> view.setImage(image));
        cursor += holdMillis;
        return this;
    }

    /** Runs the action at the current moment. */
    public Sequence run(Runnable action) {
        if (action != null) at(cursor, action);
        return this;
    }

    public Sequence pause(double millis) {
        cursor += millis;
        return this;
    }

    /** Current position in milliseconds. */
    public double time() {
        return cursor;
    }

    /** Smoothly changes a number from the current moment; runs alongside, does not move the cursor. */
    public Sequence tween(WritableValue<Number> property, double from, double to, double millis, Interpolator interpolator) {
        // DISCRETE: until this moment the number keeps the value it had. (A plain value would make the timeline glide to
        // it from the previous tween's end, which is how a Stand once crept sideways for seconds.)
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(cursor), new KeyValue(property, from, Interpolator.DISCRETE)));
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(cursor + millis), new KeyValue(property, to, interpolator)));
        return this;
    }

    /**
     * Jumps a number to a value at the cursor. Written as a timeline value (not a {@link #run} action) so an
     * earlier {@link #tween} that ends at the same moment cannot put its own end value back afterwards.
     * Keep at least 1 ms after that tween (use {@code pause(1)}).
     */
    public Sequence snap(WritableValue<Number> property, double value) {
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(cursor), new KeyValue(property, value, Interpolator.DISCRETE)));
        return this;
    }

    /**
     * Plays an effect so that its loudest moment falls on the cursor, i.e. on the picture added next. It is
     * started earlier by the file's own lead-in time (see {@link Sfx#leadMillis}).
     */
    public Sequence cue(javafx.scene.media.AudioClip clip) {
        at(Math.max(0, cursor - Sfx.leadMillis(clip)), () -> Sfx.play(clip));
        return this;
    }

    private void at(double millis, Runnable action) {
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(millis), e -> action.run()));
    }

    /** Starts the sequence; {@code onDone} (may be null) runs when the cursor time is reached. */
    public Timeline play(Runnable onDone) {
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(cursor), e -> {
            if (onDone != null) onDone.run();
        }));
        return Director.play(timeline);
    }
}
