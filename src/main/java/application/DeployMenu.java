package application;

import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * Character selection screen.
 * <p>
 * Allows the player to select up to 3 operators for the upcoming battle.
 * </p>
 */
public class DeployMenu {
    private VBox root;

    /**
     * Constructs the character selection screen.
     * @param sceneManager The scene manager used for screen transitions.
     */
    public DeployMenu(SceneAndSoundManager sceneManager) {
        root = new VBox(40);
        root.setStyle("-fx-alignment: center; -fx-background-color: #1a1a1a;");

        Text title = new Text("SELECT YOUR OPERATORS");
        title.setStyle("-fx-font-size: 50px; -fx-fill: white; -fx-font-weight: bold;");
        Text subtitle = new Text("Choose 1 to 3 Operators for this battle");
        subtitle.setStyle("-fx-font-size: 20px; -fx-fill: #bdc3c7;");

        HBox charBox = new HBox(50);
        charBox.setStyle("-fx-alignment: center;");

        // Create character slots
        VBox char1 = createCharacterSlot("X", "/char1.png");
        VBox char2 = createCharacterSlot("Kujo Jotaro", "/char2.png");
        VBox char3 = createCharacterSlot("King Noctis", "/char3.png");
        charBox.getChildren().addAll(char1, char2, char3);

        Button deployBtn = new Button("CONFIRM DEPLOYMENT");
        deployBtn.setStyle("-fx-font-size: 24px; -fx-padding: 15 50; -fx-background-color: gray; -fx-text-fill: white;");
        deployBtn.setDisable(true);

        List<String> selectedTeam = new ArrayList<>();
        setupCharacterSelection(char1, "X", selectedTeam, deployBtn);
        setupCharacterSelection(char2, "Kujo Jotaro", selectedTeam, deployBtn);
        setupCharacterSelection(char3, "King Noctis", selectedTeam, deployBtn);

        deployBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> sceneManager.showLoadingAndCutscene(selectedTeam)));
        root.getChildren().addAll(title, subtitle, charBox, deployBtn);
    }

    /**
     * Creates a single character slot with an image and name label.
     *
     * @param name      The character's display name.
     * @param imagePath Resource path to the character's portrait image.
     * @return A {@link VBox} representing the character slot.
     */
    private VBox createCharacterSlot(String name, String imagePath) {
        VBox slot = new VBox(15);
        slot.setStyle("-fx-alignment: center; -fx-padding: 20; -fx-border-color: #555; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-radius: 10; -fx-background-color: #2c3e50;");

        ImageView imgView = new ImageView();
        try {
            Image img = new Image(getClass().getResource(imagePath).toExternalForm());
            imgView.setImage(img);
        } catch (Exception ex) {
            System.out.println("Cannot load image: " + imagePath);
        }
        imgView.setFitWidth(150);
        imgView.setFitHeight(200);
        imgView.setPreserveRatio(true);

        Text nameText = new Text(name);
        nameText.setStyle("-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;");

        slot.getChildren().addAll(imgView, nameText);
        slot.setOnMouseEntered(e -> { slot.setScaleX(1.05); slot.setScaleY(1.05); });
        slot.setOnMouseExited(e -> { slot.setScaleX(1.0); slot.setScaleY(1.0); });
        return slot;
    }

    /**
     * Attaches click-to-select logic to a character slot.
     * <p>
     * Toggles selection state, limits the team to 3 characters, and enables
     * the deploy button when at least one character is selected.
     * </p>
     *
     * @param slot         The character slot {@link VBox}.
     * @param charName     The character's name used as the selection key.
     * @param selectedTeam The shared list tracking currently selected characters.
     * @param deployBtn    The deploy button to enable/disable based on selection state.
     */
    private void setupCharacterSelection(VBox slot, String charName, List<String> selectedTeam, Button deployBtn) {
        DropShadow selectedGlow = new DropShadow(40, Color.AQUA);
        slot.setOnMouseClicked(e -> {
            if (selectedTeam.contains(charName)) {
                // Deselect
                selectedTeam.remove(charName);
                slot.setEffect(null);
                slot.setStyle("-fx-alignment: center; -fx-padding: 20; -fx-border-color: #555; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-radius: 10; -fx-background-color: #2c3e50;");
            } else if (selectedTeam.size() < 3) {
                // Select (up to 3)
                selectedTeam.add(charName);
                slot.setEffect(selectedGlow);
                slot.setStyle("-fx-alignment: center; -fx-padding: 20; -fx-border-color: aqua; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-radius: 10; -fx-background-color: #34495e;");
            }
            // Update deploy button state
            if (selectedTeam.isEmpty()) {
                deployBtn.setDisable(true);
                deployBtn.setStyle("-fx-font-size: 24px; -fx-padding: 15 50; -fx-background-color: gray; -fx-text-fill: white;");
            } else {
                deployBtn.setDisable(false);
                deployBtn.setStyle("-fx-font-size: 24px; -fx-padding: 15 50; -fx-background-color: #2ecc71; -fx-text-fill: white;");
            }
        });
    }

    /**
     * Returns the root node of this screen.
     * @return The {@link VBox} root of the deploy menu.
     */
    public VBox getRoot() { return root; }
}
