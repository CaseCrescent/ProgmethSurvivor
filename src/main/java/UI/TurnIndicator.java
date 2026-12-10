package UI;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * The banner at the top of the battle: whose turn it is, how many actions are left this turn,
 * and a short hint telling the player what to click next.
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class TurnIndicator extends VBox {
    private static final int ACTIONS_PER_TURN = character.GameRules.ACTIONS_PER_TURN;

    private final Label turnLabel;
    private final Rectangle background;
    private final Circle[] pips = new Circle[ACTIONS_PER_TURN];
    private final Text hint;

    public TurnIndicator() {
        super(8);
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(300);
        setMaxWidth(300);

        background = new Rectangle(300, 60);
        background.setFill(Theme.PANEL);
        background.setArcWidth(20);
        background.setArcHeight(20);
        background.setStroke(Theme.GOLD);
        background.setStrokeWidth(2);

        turnLabel = new Label("STARTING GAME...");
        turnLabel.setTextFill(Theme.TEXT);
        turnLabel.setFont(Theme.font(24, true));
        StackPane banner = new StackPane(background, turnLabel);
        banner.setAlignment(Pos.CENTER);

        HBox actionRow = new HBox(8);
        actionRow.setAlignment(Pos.CENTER);
        Text actionLabel = Theme.text("ACTIONS", 14, Theme.TEXT_DIM);
        actionRow.getChildren().add(actionLabel);
        for (int i = 0; i < pips.length; i++) {
            pips[i] = new Circle(7);
            pips[i].setStroke(Theme.GOLD);
            pips[i].setStrokeWidth(2);
            actionRow.getChildren().add(pips[i]);
        }

        hint = Theme.outlined("", 18, Theme.TEXT);

        // The line sits in a box exactly as wide as the banner: a long explanation spreads out evenly to both sides
        // instead of widening this panel (which used to push the banner sideways while hovering a card).
        StackPane hintBox = new StackPane(hint);
        hintBox.setAlignment(Pos.CENTER);
        hintBox.setMinWidth(300);
        hintBox.setPrefWidth(300);
        hintBox.setMaxWidth(300);

        getChildren().addAll(banner, actionRow, hintBox);
        setLayoutX(490);
        setLayoutY(50);
        setActions(0);
    }

    /** Shows whose turn it is: 0 = the player's, anything else = the enemy's. */
    public void updateTurn(int turn) {
        if (turn == 0) {
            turnLabel.setText("YOUR TURN");
            background.setStroke(Theme.GOLD);
        } else {
            turnLabel.setText("ENEMY TURN");
            background.setStroke(Theme.ENEMY);
        }
    }

    /** Fills as many action markers as actions remain this turn. */
    public void setActions(int left) {
        for (int i = 0; i < pips.length; i++) {
            pips[i].setFill(i < left ? Theme.GOLD : Color.TRANSPARENT);
        }
    }

    /** One short line that says what to do next (empty hides it). */
    public void setHint(String text) {
        hint.setText(text);
    }

    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
