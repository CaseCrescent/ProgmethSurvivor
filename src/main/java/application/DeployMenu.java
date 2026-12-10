package application;

import UI.Theme;
import character.CombatProfile;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import character.GameRules;
import javafx.scene.text.TextAlignment;
import java.util.ArrayList;
import java.util.List;

/**
 * The operator selection screen. Shows each operator's numbers and ultimate, and the order in
 * which they were picked (the first one fights closest to the boss).
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class DeployMenu {
    private static final int MAX_TEAM = 3;
    private static final String SLOT_BASE = "-fx-alignment: center; -fx-padding: 18; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-radius: 10;";
    private static final String SLOT_IDLE = SLOT_BASE + " -fx-border-color: " + UI.Theme.BORDER_DIM_CSS + "; -fx-background-color: " + UI.Theme.PANEL_CSS + ";";
    private static final String SLOT_PICKED = SLOT_BASE + " -fx-border-color: " + UI.Theme.hex(UI.Theme.ALLY) + "; -fx-background-color: rgba(30,40,46,0.92);";

    private StackPane root;
    private final List<String> selectedTeam = new ArrayList<>();
    private final List<Text> orderBadges = new ArrayList<>();
    private final List<String> slotNames = new ArrayList<>();
    private Text countText;
    private Button deployBtn;

    /**
     * Builds the screen.
     *
     * @param sceneManager the manager used to move to the cutscene or back to the main menu
     */
    public DeployMenu(SceneAndSoundManager sceneManager) {
        sceneManager.playBGM("/sound/menu_bgm.mp3"); // same music here whether we came from the menu or a finished battle
        root = new StackPane();

        Pane background = UI.Theme.arenaBackground();
        Rectangle dim = new Rectangle(1280, 720, UI.Theme.scrim(UI.Theme.SCRIM_SCREEN));

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);

        Text title = Theme.text("SELECT YOUR OPERATORS", 50, Theme.GOLD);
        Text subtitle = Theme.text("Choose 1 to 3. The first one you pick stands closest to the boss (position only).", 20, Theme.TEXT_DIM);

        HBox charBox = new HBox(40);
        charBox.setAlignment(Pos.CENTER);
        charBox.getChildren().addAll(
                createCharacterSlot("X", "/char1.png", stats("X"), "Ultimate: " + GameRules.ultimateSummary("X")),
                createCharacterSlot("Kujo Jotaro", "/char2.png", stats("Kujo Jotaro"), "Ultimate: " + GameRules.ultimateSummary("Kujo Jotaro")),
                createCharacterSlot("King Noctis", "/char3.png", stats("King Noctis"), "Ultimate: " + GameRules.ultimateSummary("King Noctis")));

        Text legend = Theme.text(GameRules.STAT_LEGEND, 15, Theme.TEXT_DIM);

        countText = Theme.text("", 20, Theme.TEXT);

        deployBtn = Theme.button("CONFIRM DEPLOYMENT");
        deployBtn.setDisable(true);
        deployBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, () -> sceneManager.showLoadingAndCutscene(selectedTeam)));

        Button backBtn = Theme.button("BACK");
        backBtn.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, sceneManager::showMainMenu));

        HBox buttons = new HBox(24, backBtn, deployBtn);
        buttons.setAlignment(Pos.CENTER);

        content.getChildren().addAll(title, subtitle, charBox, legend, countText, buttons);
        root.getChildren().addAll(background, dim, content);
        refresh();
    }

    /** The stat line plus the luck line (critical hit and dodge chances). */
    private static String stats(String name) {
        CombatProfile.Luck luck = CombatProfile.of(name);
        return GameRules.baseStats(name).line() + "\nCRIT " + Math.round(luck.crit() * 100) + "%   DODGE " + Math.round(luck.dodge() * 100) + "%";
    }

    private VBox createCharacterSlot(String name, String imagePath, String stats, String ultimate) {
        VBox slot = new VBox(10);
        slot.setStyle(SLOT_IDLE);
        slot.setPrefWidth(260);
        slot.setMaxWidth(260);
        slot.setCursor(Cursor.HAND);

        ImageView imgView = new ImageView();
        try {
            imgView.setImage(UI.Images.get(imagePath));
        } catch (Exception ex) {
            System.out.println("Cannot load image: " + imagePath);
        }
        imgView.setFitWidth(150);
        imgView.setFitHeight(200);
        imgView.setPreserveRatio(true);
        // the pictures have different shapes; a fixed box keeps the names on one line
        StackPane imageBox = new StackPane(imgView);
        imageBox.setMinHeight(200);
        imageBox.setPrefHeight(200);
        imageBox.setMaxHeight(200);

        Text nameText = Theme.text(name, 24, Theme.TEXT);
        Text statText = Theme.text(stats, 15, Theme.GOLD);
        statText.setTextAlignment(TextAlignment.CENTER);
        Text ultText = Theme.text(ultimate, 14, Theme.TEXT_DIM);
        ultText.setWrappingWidth(220);
        ultText.setTextAlignment(TextAlignment.CENTER);

        // pick-order badge, shown only while selected
        Text badge = Theme.outlined("", 30, Theme.ALLY);
        badge.setManaged(false);
        badge.setLayoutX(10);
        badge.setLayoutY(34);
        orderBadges.add(badge);
        slotNames.add(name);

        StackPane ultBox = new StackPane(ultText); // room for two lines so every card has the same height
        ultBox.setMinHeight(40);
        slot.getChildren().addAll(imageBox, nameText, statText, ultBox, badge);
        slot.setOnMouseEntered(e -> { slot.setScaleX(1.04); slot.setScaleY(1.04); });
        slot.setOnMouseExited(e -> { slot.setScaleX(1.0); slot.setScaleY(1.0); });
        slot.setOnMouseClicked(e -> toggle(name, slot));
        return slot;
    }

    private void toggle(String name, VBox slot) {
        if (selectedTeam.contains(name)) {
            selectedTeam.remove(name);
            slot.setEffect(null);
            slot.setStyle(SLOT_IDLE);
        } else if (selectedTeam.size() < MAX_TEAM) {
            selectedTeam.add(name);
            slot.setEffect(new DropShadow(30, Theme.ALLY));
            slot.setStyle(SLOT_PICKED);
        }
        refresh();
    }

    private void refresh() {
        for (int i = 0; i < orderBadges.size(); i++) {
            int position = selectedTeam.indexOf(slotNames.get(i));
            orderBadges.get(i).setText(position < 0 ? "" : String.valueOf(position + 1));
        }
        deployBtn.setDisable(selectedTeam.isEmpty());
        countText.setText(selectedTeam.isEmpty() ? "Pick at least one operator" : "Selected " + selectedTeam.size() + " of " + MAX_TEAM);
    }

    /** @return the root node of this screen */
    public StackPane getRoot() { return root; }
}
