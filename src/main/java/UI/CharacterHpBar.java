package UI;

import character.Character;
import character.Operator;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Displays a character's health bar and status indicators on screen.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Animate the HP bar smoothly when health changes.</li>
 *   <li>Render a decorative frame around the bar.</li>
 *   <li>Show Ult Orb indicators for player characters.</li>
 *   <li>Show a bouncing arrow above the currently active character.</li>
 * </ul>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class CharacterHpBar extends Pane {

    /** The character whose health this bar represents. */
    private Character character;

    /** MaxHP value used for calculating bar fill percentage. */
    private double maxHP;

    /** The green/orange/red rectangle that represents current health. */
    private Rectangle hpBar;

    /** Standard width of the full health bar in pixels. */
    private double barWidth = 200;

    /** Decorative frame image drawn over the bar. */
    private Image barUI;

    /** Three circles representing the Ult Orbs (player characters only). */
    private Circle[] ultOrbs;

    /** Gold triangle arrow indicating which character is currently active. */
    private Polygon activeArrow;

    /**
     * Constructs an HP bar component and binds it to the given character.
     *
     * @param character The {@link Character} whose stats this bar will display.
     */
    public CharacterHpBar(Character character) {
        this.character = character;
        this.maxHP = character.getMaxHp();

        if (this.maxHP <= 0) this.maxHP = 1; // prevent division by zero

        // Load the decorative frame image
        try {
            barUI = new Image(getClass().getResourceAsStream("/HpBar/bar.png"));
        } catch (Exception e) {
            System.out.println("Warning: Cannot find HpBar/bar.png");
        }

        // 1. Grey background track
        Rectangle background = new Rectangle(200, 20);
        background.setFill(Color.DARKGRAY);

        // 2. Coloured health fill
        hpBar = new Rectangle(200, 20);
        hpBar.setFill(Color.LIMEGREEN);

        // 3. Decorative frame overlay
        ImageView bar = new ImageView(barUI);
        bar.setFitWidth(230);
        bar.setFitHeight(50);
        bar.setY(-15);
        bar.setX(-10);

        // Layer order: background → frame → health fill
        getChildren().addAll(background, bar, hpBar);

        // Ult Orb circles (players only)
        if (character instanceof Operator) {
            HBox orbBox = new HBox(6);
            orbBox.setLayoutX(10);
            orbBox.setLayoutY(28);

            ultOrbs = new Circle[3];
            for (int i = 0; i < 3; i++) {
                ultOrbs[i] = new Circle(6);
                ultOrbs[i].setFill(Color.GRAY);
                ultOrbs[i].setStroke(Color.BLACK);
                ultOrbs[i].setStrokeWidth(1.5);
                orbBox.getChildren().add(ultOrbs[i]);
            }
            getChildren().add(orbBox);
            updateOrbs(((Operator) character).getUltOrbs());
        }

        // Bouncing active indicator arrow (players only)
        if (character instanceof Operator) {
            activeArrow = new Polygon(0, 0, 20, 0, 10, 15);
            activeArrow.setFill(Color.GOLD);
            activeArrow.setStroke(Color.BLACK);
            activeArrow.setStrokeWidth(2);
            activeArrow.setLayoutX(90);
            activeArrow.setLayoutY(-40);
            activeArrow.setVisible(false);

            TranslateTransition bounce = new TranslateTransition(Duration.millis(500), activeArrow);
            bounce.setByY(10);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(Animation.INDEFINITE);
            bounce.play();

            getChildren().add(activeArrow);
        }

        updateBar();
    }

    /**
     * Shows or hides the active indicator arrow above this character.
     *
     * @param show {@code true} to show the arrow, {@code false} to hide it.
     */
    public void showActiveIndicator(boolean show) {
        if (activeArrow != null) {
            activeArrow.setVisible(show);
        }
    }

    /**
     * Triggers an HP bar update to reflect the latest HP value.
     * Call this method after any HP change (damage or healing).
     *
     * @param damage The amount of damage dealt (used for logging; bar reads HP directly).
     */
    public void takeDamage(double damage) {
        updateBar();
    }

    /**
     * Recalculates the bar width and colour based on the character's current HP
     * and animates the change over 0.4 seconds.
     * <p>
     * Colour thresholds:
     * <ul>
     *   <li>HP &gt; 50% → green ({@link Color#LIMEGREEN})</li>
     *   <li>HP &gt; 25% → orange ({@link Color#ORANGE})</li>
     *   <li>HP &le; 25% → red ({@link Color#RED})</li>
     * </ul>
     */
    public void updateBar() {
        double realHP = character.getHp();
        if (realHP < 0) realHP = 0;
        if (realHP > maxHP) realHP = maxHP;

        double percentage  = realHP / maxHP;
        double targetWidth = barWidth * percentage;

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(0.4),
                        new KeyValue(hpBar.widthProperty(), targetWidth)
                )
        );
        timeline.play();

        if (percentage > 0.5) {
            hpBar.setFill(Color.LIMEGREEN);
        } else if (percentage > 0.25) {
            hpBar.setFill(Color.ORANGE);
        } else {
            hpBar.setFill(Color.RED);
        }
    }

    /**
     * Updates the Ult Orb display to reflect the current orb count.
     * Lit orbs are shown in cyan with a glow; empty orbs are shown in grey.
     *
     * @param currentOrbs Current number of filled orbs (0 – 3).
     */
    public void updateOrbs(int currentOrbs) {
        if (ultOrbs == null) return;

        for (int i = 0; i < 3; i++) {
            if (i < currentOrbs) {
                ultOrbs[i].setFill(Color.CYAN);
                ultOrbs[i].setEffect(new DropShadow(10, Color.CYAN));
            } else {
                ultOrbs[i].setFill(Color.GRAY);
                ultOrbs[i].setEffect(null);
            }
        }
    }

    /**
     * Positions this component within its parent pane.
     *
     * @param x X-axis position (layout x).
     * @param y Y-axis position (layout y).
     */
    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
