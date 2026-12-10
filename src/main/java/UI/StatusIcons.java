package UI;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

/**
 * The row of small symbols under a health bar: armour (whole, cracked, broken), guard shield, bleeding and
 * attack boost. Drawn as shapes, so there are no picture files, and each one has a number and a tooltip so
 * colour is never the only clue.
 */
public class StatusIcons extends HBox {
    private static final String SHIELD = "M12 2L20 5V11C20 16.5 16.6 20.6 12 22C7.4 20.6 4 16.5 4 11V5Z";
    private static final String SHIELD_LEFT = "M12 2L4 5V11C4 16.5 7.4 20.6 12 22L11 16L13 11.5L10.5 9L12 3Z";
    private static final String SHIELD_RIGHT = "M12 2L20 5V11C20 16.5 16.6 20.6 12 22L11 16L13 11.5L10.5 9L12 3Z";
    private static final String CRACK = "M12 3L10.5 9L13 11.5L11 16L12.5 21";
    private static final String CRACK_SIDE = "M5 8L8.5 10L7.5 13";
    private static final String DROP = "M12 3C12 3 6 10.5 6 14.5A6 6 0 0 0 18 14.5C18 10.5 12 3 12 3Z";
    private static final String ARROW = "M12 3L19 11H15V21H9V11H5Z";
    private static final Color ARMOUR = Color.web("#9aa4ae");
    private static final Color ARMOUR_BROKEN = Color.web("#5d6670");
    private static final double SIZE = 21;

    private String shown = "";
    private Node guardEntry;

    public StatusIcons(double width) {
        super(6);
        setAlignment(Pos.CENTER_RIGHT);
        setPrefWidth(width);
        setPickOnBounds(false);
    }

    /** A hero: the blue shield while guarding, an arrow for attack gained above the starting value. */
    public void showHero(boolean guarding, int guardBonus, int attackBoost) {
        if (unchanged("h " + guarding + attackBoost)) return;
        if (attackBoost > 0) add(shape(ARROW, Theme.GOLD), "+" + attackBoost, "Attack +" + attackBoost);
        guardEntry = guarding ? add(shape(SHIELD, Theme.ALLY), "+" + guardBonus, "Guard: +" + guardBonus + " defence until hit") : null;
    }

    /** A hit has broken the guard: the shield goes at that moment. */
    public void endGuard() {
        if (guardEntry == null) return;
        getChildren().remove(guardEntry);
        guardEntry = null;
        shown = "";
    }

    /** The boss: its armour with the defence it has left, and the turns of bleeding still to come. */
    public void showBoss(int defence, int startingDefence, int bleedTurns) {
        if (unchanged("b " + defence + " " + startingDefence + " " + bleedTurns)) return;
        if (bleedTurns > 0) add(shape(DROP, Theme.BLEED), String.valueOf(bleedTurns), "Bleeding: " + bleedTurns + " turns left");
        add(armour(defence, startingDefence), String.valueOf(defence),
                "Defence " + defence + " of " + startingDefence
                        + (defence <= 0 ? " (armour broken)" : defence < startingDefence ? " (armour cracked)" : ""));
    }

    private boolean unchanged(String state) {
        if (state.equals(shown)) return true;
        shown = state;
        getChildren().clear();
        return false;
    }

    private static Node armour(int defence, int startingDefence) {
        if (defence <= 0) {
            SVGPath left = shape(SHIELD_LEFT, ARMOUR_BROKEN);
            SVGPath right = shape(SHIELD_RIGHT, ARMOUR_BROKEN);
            left.setStroke(Theme.ENEMY);
            right.setStroke(Theme.ENEMY);
            left.setTranslateX(-2.5);
            left.setRotate(-12);
            right.setTranslateX(2.5);
            right.setRotate(12);
            return new Group(left, right);
        }
        SVGPath plate = shape(SHIELD, ARMOUR);
        if (defence >= startingDefence) return plate;
        Group cracked = new Group(plate, line(CRACK));
        if (defence * 2 < startingDefence) cracked.getChildren().add(line(CRACK_SIDE));
        return cracked;
    }

    private static SVGPath shape(String path, Color fill) {
        SVGPath s = new SVGPath();
        s.setContent(path);
        s.setFill(fill);
        s.setStroke(Color.BLACK);
        s.setStrokeWidth(1.8);
        return s;
    }

    private static SVGPath line(String path) {
        SVGPath s = shape(path, Color.TRANSPARENT);
        s.setStrokeWidth(2);
        return s;
    }

    private Node add(Node symbol, String number, String help) {
        symbol.setScaleX(SIZE / 22);
        symbol.setScaleY(SIZE / 22);
        Text value = Theme.outlined(number, 14, Theme.TEXT);
        HBox entry = new HBox(2, new Group(symbol), value);
        entry.setAlignment(Pos.CENTER);
        Tooltip.install(entry, new Tooltip(help));
        getChildren().add(entry);
        return entry;
    }
}
