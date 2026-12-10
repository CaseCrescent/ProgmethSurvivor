package UI;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.text.Text;
import javafx.util.Duration;

/** Small battle effects: hit flash, shake, floating numbers, rings, streaks and ground shadows. */
public final class Fx {
    private static Pane layer;

    private Fx() {}

    /** The top layer of the battle screen where effects are drawn. */
    public static void setLayer(Pane effectsLayer) {
        layer = effectsLayer;
    }

    public static Pane layer() {
        return layer;
    }

    /** Turns the node bright white for a moment. */
    public static void flash(Node node, double millis) {
        Effect previous = node.getEffect();
        ColorAdjust white = new ColorAdjust(0, -0.3, 0.55, 0);
        node.setEffect(white);
        Director.after(millis, () -> {
            if (node.getEffect() == white) node.setEffect(previous);
        });
    }

    /** Shakes the node sideways, settling back to where it started. */
    public static void shake(Node node, double amplitude, double millis) {
        double base = node.getTranslateX();
        double[] stops = {0.15, 0.30, 0.45, 0.60, 0.80, 1.0};
        double[] offsets = {1, -1, 0.7, -0.7, 0.35, 0};
        Timeline t = new Timeline();
        for (int i = 0; i < stops.length; i++) {
            t.getKeyFrames().add(new KeyFrame(Duration.millis(millis * stops[i]),
                    new KeyValue(node.translateXProperty(), base + amplitude * offsets[i])));
        }
        Director.play(t);
    }

    /** A number or word that pops up, rises and fades. (x, y) is the centre of its start. */
    public static void floatText(Pane layer, String content, double x, double y, Color color, double size) {
        floatText(layer, content, x, y, color, size, 60);
    }

    /** Same, rising only {@code rise} pixels (short, so words above a hero stop before the health bar). */
    public static void floatText(Pane layer, String content, double x, double y, Color color, double size, double rise) {
        Text t = Theme.outlined(content, size, color);
        t.setMouseTransparent(true);
        layer.getChildren().add(t);
        double width = t.getLayoutBounds().getWidth();
        t.setLayoutX(x - width / 2);
        t.setLayoutY(y);
        t.setScaleX(0.4);
        t.setScaleY(0.4);
        t.setOpacity(0);
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(t.opacityProperty(), 0), new KeyValue(t.scaleXProperty(), 0.4),
                        new KeyValue(t.scaleYProperty(), 0.4), new KeyValue(t.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(120), new KeyValue(t.opacityProperty(), 1), new KeyValue(t.scaleXProperty(), 1.3),
                        new KeyValue(t.scaleYProperty(), 1.3)),
                new KeyFrame(Duration.millis(240), new KeyValue(t.scaleXProperty(), 1.0), new KeyValue(t.scaleYProperty(), 1.0)),
                new KeyFrame(Duration.millis(650), new KeyValue(t.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(1050), new KeyValue(t.opacityProperty(), 0),
                        new KeyValue(t.translateYProperty(), -rise, Interpolator.EASE_OUT)));
        tl.setOnFinished(e -> layer.getChildren().remove(t));
        Director.play(tl);
    }

    /** A ring that grows and fades, for guards and impacts. */
    public static void ring(Pane layer, double x, double y, Color color, double radius, double millis) {
        Circle c = new Circle(x, y, radius * 0.3);
        c.setFill(Color.TRANSPARENT);
        c.setStroke(color);
        c.setStrokeWidth(4);
        c.setMouseTransparent(true);
        c.setEffect(new DropShadow(14, color));
        layer.getChildren().add(c);
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(c.opacityProperty(), 0.95)),
                new KeyFrame(Duration.millis(millis), new KeyValue(c.radiusProperty(), radius, Interpolator.EASE_OUT),
                        new KeyValue(c.opacityProperty(), 0)));
        tl.setOnFinished(e -> layer.getChildren().remove(c));
        Director.play(tl);
    }

    /** A glowing dot flying in a straight line; {@code onArrive} runs when it lands. */
    public static void streak(Pane layer, double x1, double y1, double x2, double y2, Color color, double millis, Runnable onArrive) {
        Circle dot = new Circle(x1, y1, 9, color);
        dot.setMouseTransparent(true);
        dot.setEffect(new DropShadow(22, color));
        layer.getChildren().add(dot);
        Timeline tl = new Timeline(
                new KeyFrame(Duration.millis(millis), new KeyValue(dot.centerXProperty(), x2, Interpolator.EASE_IN),
                        new KeyValue(dot.centerYProperty(), y2, Interpolator.EASE_IN)));
        tl.setOnFinished(e -> {
            layer.getChildren().remove(dot);
            if (onArrive != null) onArrive.run();
        });
        Director.play(tl);
    }

    /** Big centred caption such as the turn announcement: pops in, holds, fades. */
    public static void banner(Pane layer, String content, Color color) {
        Text t = Theme.outlined(content, 56, color);
        t.setMouseTransparent(true);
        layer.getChildren().add(t);
        double width = t.getLayoutBounds().getWidth();
        t.setLayoutX(640 - width / 2);
        t.setLayoutY(222); // between the turn hint above and the health bars below
        t.setOpacity(0);
        t.setScaleX(1.4);
        t.setScaleY(1.4);
        Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(t.opacityProperty(), 0), new KeyValue(t.scaleXProperty(), 1.4), new KeyValue(t.scaleYProperty(), 1.4)),
                new KeyFrame(Duration.millis(180), new KeyValue(t.opacityProperty(), 1, Interpolator.EASE_OUT), new KeyValue(t.scaleXProperty(), 1.0, Interpolator.EASE_OUT), new KeyValue(t.scaleYProperty(), 1.0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(800), new KeyValue(t.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(1100), new KeyValue(t.opacityProperty(), 0)));
        tl.setOnFinished(e -> layer.getChildren().remove(t));
        Director.play(tl);
    }

    /** Soft dark ellipse that makes a character stand on the floor. */
    public static Ellipse shadow(double footX, double groundY, double halfWidth) {
        Ellipse e = new Ellipse(footX, groundY - 2, halfWidth, 9);
        e.setFill(Color.rgb(0, 0, 0, 0.42));
        e.setEffect(new GaussianBlur(7));
        e.setMouseTransparent(true);
        return e;
    }
}
