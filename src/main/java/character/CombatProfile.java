package character;

/**
 * How lucky each operator is in a fight.
 * <p>Noctis is quick and dangerous but fragile, so he dodges a lot and crits often. X is in the middle.
 * Jotaro leans on his health and armour (and his Stand's guard), so he dodges least. The boss crits
 * now and then (see {@link #BOSS_CRIT_CHANCE}) but never dodges, so its attacks stay readable.</p>
 */
public final class CombatProfile {
    /** Chance of a critical hit and of dodging a boss attack, both 0..1. */
    public record Luck(double crit, double dodge) {}

    private static final Luck NOCTIS = new Luck(0.15, 0.20);
    private static final Luck X = new Luck(0.10, 0.10);
    private static final Luck JOTARO = new Luck(0.10, 0.05);

    /** The boss crits too, but never dodges (it is too big), so its hits stay readable. */
    public static final double BOSS_CRIT_CHANCE = 0.10;

    private CombatProfile() {}

    public static Luck of(String operatorName) {
        return switch (operatorName) {
            case "King Noctis" -> NOCTIS;
            case "Kujo Jotaro" -> JOTARO;
            default -> X;
        };
    }

    /** Gives the operator the luck that belongs to its name. */
    public static void apply(String operatorName, Operator operator) {
        Luck luck = of(operatorName);
        operator.setCritChance(luck.crit());
        operator.setDodgeChance(luck.dodge());
    }
}
