package UI;

import CardGame.Card;
import javafx.animation.ScaleTransition;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Visual representation of a game card on screen.
 * <p>
 * Linked to a logical {@link Card} object and provides interactive
 * hover effects (scale and gold glow) to indicate it can be clicked.
 * </p>
 */
public class CardUI extends StackPane {
    private ImageView imageView;
    /** The logical card object this UI element represents. */
    private Card logicalCard;
    /** Gold glow drop-shadow applied when the mouse hovers over the card. */
    private final DropShadow glowEffect;

    /**
     * Constructs a card UI element.
     *
     * @param logicalCard The logical card to bind (e.g. {@link CardGame.CardAtk}).
     * @param imagePath   Resource path to the card's artwork image.
     */
    public CardUI(Card logicalCard, String imagePath) {
        this.logicalCard = logicalCard;

        Image image = new Image(getClass().getResourceAsStream(imagePath));
        imageView = new ImageView(image);
        imageView.setFitWidth(140);
        imageView.setFitHeight(300);
        imageView.setPreserveRatio(true);

        getChildren().add(imageView);

        // Gold glow effect shown on hover
        glowEffect = new DropShadow(30, Color.GOLD);

        // Scale up and glow when the mouse enters
        setOnMouseEntered(e -> {
            this.toFront();
            ScaleTransition st = new ScaleTransition(Duration.millis(150), this);
            st.setToX(1.15);
            st.setToY(1.15);
            st.play();
            this.setEffect(glowEffect);
        });

        // Restore size and remove glow when the mouse leaves
        setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), this);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            this.setEffect(null);
        });
    }

    /**
     * Returns the logical card currently bound to this UI element.
     * @return The bound {@link Card}, or {@code null} if none is set.
     */
    public Card getLogicalCard() { return logicalCard; }

    /**
     * Replaces the logical card bound to this UI element.
     * Called when a different character is selected and their cards must be shown.
     *
     * @param logicalCard The new {@link Card} to bind, or {@code null} to clear.
     */
    public void setLogicalCard(Card logicalCard) {
        this.logicalCard = logicalCard;
    }

    /**
     * Positions this card UI at the specified coordinates within its parent pane.
     *
     * @param x X-axis position (layout x).
     * @param y Y-axis position (layout y).
     */
    public void setPosition(double x, double y) {
        this.setLayoutX(x);
        this.setLayoutY(y);
    }
}
