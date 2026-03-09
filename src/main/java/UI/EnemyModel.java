package UI;

import character.Enemy;
import javafx.animation.ScaleTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Visual model of the enemy (Boss) displayed on the battle screen.
 * <p>
 * Acts as the click target for player attacks. Highlights with a red glow
 * when the mouse hovers over it to indicate it is interactable.
 * </p>
 */
public class EnemyModel extends Pane {
    private ImageView charImageView;

    /**
     * Constructs the enemy model and sets up hover effects.
     *
     * @param enemy The logical {@link Enemy} object (reserved for future stat display).
     */
    public EnemyModel(Enemy enemy) {
        Image charImage = new Image(getClass().getResource("/Progmeth.png").toExternalForm());
        charImageView = new ImageView(charImage);
        charImageView.setFitHeight(140);
        charImageView.setFitWidth(140);
        getChildren().add(charImageView);
        setPosition(100, 380);

        DropShadow dangerGlow = new DropShadow(40, Color.RED);

        // Scale up and show red glow on mouse enter
        this.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), charImageView);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();
            charImageView.setEffect(dangerGlow);
        });

        // Restore scale and remove glow on mouse exit
        this.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), charImageView);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            charImageView.setEffect(null);
        });
    }

    /**
     * Positions the enemy image at the specified coordinates.
     *
     * @param x X-axis position.
     * @param y Y-axis position.
     */
    public void setPosition(double x, double y) {
        charImageView.setX(x);
        charImageView.setY(y);
    }
}
