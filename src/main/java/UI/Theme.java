package UI;

import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.util.List;

/**
 * One place for the game's colours, font and button look, so every screen matches.
 * <p>The colours follow the arena art: warm dark panels with a gold accent, cyan for allies,
 * red for the enemy, and the usual green / amber / red for health.</p>
 */
public final class Theme {
    /** Gold accent used for titles, borders and highlights. */
    public static final Color GOLD = Color.web("#f1c40f");
    /** Dark warm panel background. */
    public static final Color PANEL = Color.web("#14100c", 0.86);
    /** Accent for allies, selection and ultimate energy. */
    public static final Color ALLY = Color.web("#33e1ff");
    /** Accent for the enemy and danger. */
    public static final Color ENEMY = Color.web("#ff5a4d");
    public static final Color HP_HIGH = Color.web("#2ecc71");
    public static final Color HP_MID = Color.web("#f39c12");
    public static final Color HP_LOW = Color.web("#e74c3c");
    public static final Color TEXT = Color.WHITE;
    public static final Color TEXT_DIM = Color.web("#c9c2b8");
    /** Floating damage numbers. */
    public static final Color DAMAGE = Color.web("#ffd54a");
    /** Critical hits. */
    public static final Color CRIT = Color.web("#ff9f1a");
    /** Bleed and other damage over time. */
    public static final Color BLEED = Color.web("#d35468");
    /** Empty part of a bar: health track, ultimate orbs, volume blocks. */
    public static final Color TRACK = Color.web("#3a3631");
    /** Muted border for things that are not selected or not available. */
    public static final String BORDER_DIM_CSS = "#5b5140";
    public static final String GOLD_CSS = "#f1c40f";
    public static final String PANEL_CSS = "rgba(20,16,12,0.86)";
    /** How dark the picture behind a screen is: main menu art, full screens, pause and game-over overlays. */
    public static final double SCRIM_MENU = 0.35;
    public static final double SCRIM_SCREEN = 0.72;
    public static final double SCRIM_OVERLAY = 0.85;

    /** First installed family of the list, else the system default. */
    public static final String FONT_FAMILY = pickFamily("Bahnschrift", "Segoe UI", "Tahoma");

    private static final String BUTTON_BASE =
            "-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1.5; -fx-cursor: hand; -fx-opacity: 1;"
                    + " -fx-font-family: '" + FONT_FAMILY + "'; -fx-font-weight: bold;";
    private static final String BUTTON_NORMAL =
            "-fx-background-color: " + PANEL_CSS + "; -fx-text-fill: white; -fx-border-color: " + GOLD_CSS + ";";
    private static final String BUTTON_HOVER =
            "-fx-background-color: " + GOLD_CSS + "; -fx-text-fill: #14100c; -fx-border-color: " + GOLD_CSS + ";";
    private static final String BUTTON_DISABLED =
            "-fx-background-color: rgba(20,16,12,0.55); -fx-text-fill: #7d776f; -fx-border-color: " + BORDER_DIM_CSS + "; -fx-cursor: default;";

    private Theme() {}

    private static Image arenaPicture;

    /** The arena picture (3:2) at the full width of the 16:9 screen without squashing it; the top is cropped so the floor circle sits where the heroes stand. */
    public static Pane arenaBackground() {
        if (arenaPicture == null) arenaPicture = Images.get("/background.png");
        ImageView view = new ImageView(arenaPicture);
        view.setFitWidth(1280);
        view.setPreserveRatio(true);
        view.setLayoutY(-100);
        Pane holder = new Pane(view);
        holder.setPrefSize(1280, 720);
        holder.setMinSize(1280, 720);
        holder.setMaxSize(1280, 720);
        holder.setClip(new Rectangle(1280, 720));
        return holder;
    }

    /** Black with the given strength, for darkening the picture behind a screen. */
    public static Color scrim(double strength) {
        return Color.rgb(0, 0, 0, strength);
    }

    private static String pickFamily(String... wanted) {
        List<String> installed = Font.getFamilies();
        for (String family : wanted) {
            if (installed.contains(family)) return family;
        }
        return Font.getDefault().getFamily();
    }

    /** The game font at the given size. */
    public static Font font(double size, boolean bold) {
        return Font.font(FONT_FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
    }

    /** CSS hex string such as {@code #f1c40f} for a colour. */
    public static String hex(Color c) {
        return String.format("#%02x%02x%02x", Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255), Math.round(c.getBlue() * 255));
    }

    /** Plain text in the game font. */
    public static Text text(String content, double size, Color fill) {
        Text t = new Text(content);
        t.setFont(font(size, true));
        t.setFill(fill);
        return t;
    }

    /** Text with a dark outline, readable on any background. */
    public static Text outlined(String content, double size, Color fill) {
        Text t = text(content, size, fill);
        // The outline is a solid shadow drawn by the graphics card. An OUTSIDE stroke looks the same but JavaFX builds
        // it with Area geometry on the CPU for every frame the text changes or moves: measured at about 90 % of the
        // render thread during attacks, which is what made the game stutter.
        t.setEffect(new DropShadow(BlurType.GAUSSIAN, Color.BLACK, OUTLINE_RADIUS, 1.0, 0, 0));
        t.setCache(true);
        return t;
    }

    private static final double OUTLINE_RADIUS = 3;

    /** Standard menu button: dark panel, gold border, gold fill on hover. Same width everywhere. */
    public static Button button(String label) {
        return styledButton(label, 24, "10 40", 360);
    }

    /** Compact button for in-game corners. */
    public static Button smallButton(String label) {
        return styledButton(label, 16, "6 18", 0);
    }

    private static Button styledButton(String label, int fontPx, String padding, double minWidth) {
        Button b = new Button(label);
        String sizeCss = "-fx-font-size: " + fontPx + "px; -fx-padding: " + padding + ";";
        Runnable normal = () -> b.setStyle(BUTTON_BASE + sizeCss + (b.isDisabled() ? BUTTON_DISABLED : BUTTON_NORMAL));
        normal.run();
        if (minWidth > 0) {
            b.setMinWidth(minWidth);
            b.setPrefWidth(minWidth);
        }
        b.setOnMouseEntered(e -> b.setStyle(BUTTON_BASE + sizeCss + (b.isDisabled() ? BUTTON_DISABLED : BUTTON_HOVER)));
        b.setOnMouseExited(e -> normal.run());
        b.disabledProperty().addListener((o, was, now) -> normal.run());
        return b;
    }
}
