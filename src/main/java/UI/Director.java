package UI;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps track of every battle animation so the whole fight can really pause and resume,
 * and so nothing keeps running after the player leaves the battle.
 */
public final class Director {
    private static final List<Animation> ACTIVE = new ArrayList<>();
    private static boolean paused;

    private Director() {}

    /** Starts the animation and keeps it under control (it starts frozen while paused). */
    public static <T extends Animation> T play(T animation) {
        ACTIVE.add(animation);
        animation.statusProperty().addListener((o, was, now) -> {
            if (now == Animation.Status.STOPPED) ACTIVE.remove(animation);
        });
        animation.play();
        if (paused) animation.pause();
        return animation;
    }

    /** Runs the action once after the delay (pausable). */
    public static void after(double millis, Runnable action) {
        PauseTransition wait = new PauseTransition(Duration.millis(millis));
        wait.setOnFinished(e -> action.run());
        play(wait);
    }

    public static void pauseAll() {
        paused = true;
        Sfx.stopAll();
        for (Animation a : new ArrayList<>(ACTIVE)) {
            if (a.getStatus() == Animation.Status.RUNNING) a.pause();
        }
    }

    public static void resumeAll() {
        paused = false;
        for (Animation a : new ArrayList<>(ACTIVE)) {
            if (a.getStatus() == Animation.Status.PAUSED) a.play();
        }
    }

    public static boolean isPaused() {
        return paused;
    }

    /** Stops everything. Called when a battle is left or restarted. */
    public static void stopAll() {
        Sfx.stopAll();
        for (Animation a : new ArrayList<>(ACTIVE)) a.stop();
        ACTIVE.clear();
        paused = false;
    }
}
