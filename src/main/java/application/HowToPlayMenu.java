package application;

import UI.Theme;
import character.GameRules;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * A short "How to play" page, reachable from the main menu and from the pause menu so a player can
 * look the rules up in the middle of a fight. Every number in it is read from {@link GameRules},
 * the same place the game itself reads them, so the page cannot go out of date.
 */
public class HowToPlayMenu {
    private static final double TEXT_WIDTH = 760;
    private final StackPane root = new StackPane();

    /**
     * Builds the page.
     *
     * @param sceneManager used to fade the page out
     * @param onBackAction what to do after the page closes
     */
    public HowToPlayMenu(SceneAndSoundManager sceneManager, Runnable onBackAction) {
        root.setStyle("-fx-background-color: rgba(0, 0, 0, " + Theme.SCRIM_SCREEN + ");");

        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(880, 640);
        panel.setStyle("-fx-background-color: #14100c; -fx-border-color: " + Theme.GOLD_CSS
                + "; -fx-border-width: 3; -fx-border-radius: 15; -fx-background-radius: 15;");
        panel.setPadding(new Insets(28, 40, 28, 40));

        Text title = Theme.text("HOW TO PLAY", 46, Theme.GOLD);
        panel.getChildren().add(title);
        for (String[] line : GameRules.howToPlay()) {
            panel.getChildren().add(row(line[0], line[1]));
        }

        Button back = Theme.button("GOT IT");
        back.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, onBackAction));
        VBox.setMargin(back, new Insets(10, 0, 0, 0));
        panel.getChildren().add(back);

        root.getChildren().add(panel);
    }

    /** One rule: a gold keyword followed by its plain explanation. */
    private TextFlow row(String keyword, String explanation) {
        Text key = Theme.text(keyword + "  ", 20, Theme.GOLD);
        Text body = Theme.text(explanation, 20, Theme.TEXT);
        TextFlow flow = new TextFlow(key, body);
        flow.setPrefWidth(TEXT_WIDTH);
        flow.setMaxWidth(TEXT_WIDTH);
        flow.setLineSpacing(2);
        return flow;
    }

    /** @return the root node of this screen */
    public StackPane getRoot() { return root; }
}
