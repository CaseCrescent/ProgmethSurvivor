package character;

import CardGame.CardAtk;

/**
 * The numbers that several parts of the game must agree on. The rules, the cards, the hover text
 * and the deploy screen all read them from here, so what the player is told can never drift from
 * what the game does.
 */
public final class GameRules {
    /** Ultimate orbs a hero needs before the Ultimate card works. */
    public static final int ORBS_FOR_ULTIMATE = 3;
    /** Actions the whole team has in one player turn. */
    public static final int ACTIONS_PER_TURN = 2;

    /** Power the Attack card adds to the operator's STR, and the DEF the Guard card adds until the boss hits. */
    public static final int ATTACK_CARD_POWER = 10;
    public static final int GUARD_DEF_BONUS = 20;

    /** Damage of King Noctis's ultimate, how far it lowers the boss's DEF, and how long the bleed lasts. */
    public static final int NOCTIS_ULT_DAMAGE = 700;
    public static final int NOCTIS_DEF_BREAK = 30;
    public static final int NOCTIS_BLEED_TURNS = 3;
    /** Damage of Kujo Jotaro's ultimate barrage. */
    public static final int JOTARO_ULT_DAMAGE = 550;
    /** X's ultimate: STR gained for the rest of the fight, and HP healed. */
    public static final int X_ULT_BOOST = 50;

    /** An operator's starting numbers. */
    public record Stats(int hp, int strength, int defence) {
        /** The line the deploy cards show, e.g. "HP 150   STR 150   DEF 10". */
        public String line() { return "HP " + hp + "   STR " + strength + "   DEF " + defence; }
    }

    private GameRules() {}

    public static Stats baseStats(String operatorName) {
        return switch (operatorName) {
            case "King Noctis" -> new Stats(100, 200, 5);
            case "Kujo Jotaro" -> new Stats(200, 100, 15);
            default -> new Stats(150, 150, 10);
        };
    }

    /** One line that explains the abbreviations on the deploy cards. */
    public static final String STAT_LEGEND = "HP health  |  STR attack power  |  DEF cuts damage taken  |  CRIT chance of a x" + CardAtk.CRIT_MULTIPLIER + " hit  |  DODGE chance to avoid a boss hit";

    /** The rules page: {keyword, explanation} pairs, written from the live numbers above. */
    public static String[][] howToPlay() {
        return new String[][] {
            {"YOUR TURN", "Pick an operator, then a card. The team gets " + ACTIONS_PER_TURN + " actions each turn."},
            {"ATTACK", "Pick the card, then click the boss. Damage = STR + " + ATTACK_CARD_POWER + " - the boss's DEF. A CRIT hits x" + CardAtk.CRIT_MULTIPLIER + " harder."},
            {"GUARD", "+" + GUARD_DEF_BONUS + " DEF until the boss hits you (it cannot stack)."},
            {"ORBS", "Every Attack or Guard gives +1 orb. With " + ORBS_FOR_ULTIMATE + " orbs the Ultimate card lights up."},
            {"BLEED", "Noctis's ultimate makes the boss bleed: " + BLEED_DAMAGE_PER_TURN + " damage at the start of its turn, " + NOCTIS_BLEED_TURNS + " times."},
                {"BOSS TURN", "After your actions the boss hits one living operator at random: its STR - your DEF. It can CRIT too (x" + CardAtk.CRIT_MULTIPLIER + ", " + Math.round(CombatProfile.BOSS_CRIT_CHANCE * 100) + "%). A DODGE avoids the hit."},
            {"STATS", "HP is health. STR is attack power. DEF cuts damage taken. CRIT is the chance of a hit x" + CardAtk.CRIT_MULTIPLIER + " harder. DODGE is the chance to avoid a boss hit."},
            {"WIN / LOSE", "Empty the boss's HP to win. If every operator falls, you lose. Esc pauses the game."},
        };
    }

    /** Damage the boss takes from bleeding at the start of each of its turns. */
    public static final int BLEED_DAMAGE_PER_TURN = 100;

    /** One short line about what an operator's ultimate does (deploy cards and hover text share it). */
    public static String ultimateSummary(String operatorName) {
        return switch (operatorName) {
            case "King Noctis" -> NOCTIS_ULT_DAMAGE + " damage, -" + NOCTIS_DEF_BREAK + " boss DEF for good, bleed " + BLEED_DAMAGE_PER_TURN + " x " + NOCTIS_BLEED_TURNS + " turns";
            case "Kujo Jotaro" -> JOTARO_ULT_DAMAGE + " damage (ORA ORA barrage)";
            default -> "+" + X_ULT_BOOST + " STR for good (stacks), heal " + X_ULT_BOOST + " HP up to max";
        };
    }
}
