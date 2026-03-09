package UI;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * UI component that displays whose turn it currently is.
 * <p>
 * Shows "YOUR TURN" with a green border during the player's turn
 * and "ENEMY TURN" with a red border during the enemy's turn.
 * </p>
 */
public class TurnIndicator extends StackPane {
    private Label turnLabel;
    private Rectangle background;

    /**
     * Constructs the turn indicator with default styling and initial text.
     */
    public TurnIndicator() {
        background = new Rectangle(300, 60);
        background.setFill(Color.web("#2c3e50", 0.8));
        background.setArcWidth(20);
        background.setArcHeight(20);
        background.setStroke(Color.GOLD);
        background.setStrokeWidth(2);

        turnLabel = new Label("STARTING GAME...");
        turnLabel.setTextFill(Color.WHITE);
        turnLabel.setFont(Font.font("Tahoma", FontWeight.BOLD, 24));

        this.getChildren().addAll(background, turnLabel);
        this.setAlignment(Pos.CENTER);
        this.setLayoutX(490);
        this.setLayoutY(50);
    }

    /**
     * Updates the indicator text and border colour based on whose turn it is.
     *
     * @param turn {@code 0} for the player's turn (green border),
     *             {@code 1} for the enemy's turn (red border).
     */
    public void updateTurn(int turn) {
        if (turn == 0) {
            turnLabel.setText("YOUR TURN");
            background.setStroke(Color.LIMEGREEN);
        } else {
            turnLabel.setText("ENEMY TURN");
            background.setStroke(Color.ORANGERED);
        }
    }

    /**
     * Positions this indicator within its parent pane.
     *
     * @param x X-axis position (layout x).
     * @param y Y-axis position (layout y).
     */
    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
