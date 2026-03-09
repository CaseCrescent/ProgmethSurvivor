package character;

/**
 * Enemy (Boss) character controlled by the AI.
 * <p>
 * Extends {@link Character} with a bleed status effect that deals
 * damage over multiple turns.
 * </p>
 * <p>
 * Overrides {@link #setDefence(int)} to allow direct modification of the
 * {@code protected} defence field, bypassing the parent's validation.
 * This enables skills like Noctis's ultimate to reduce the boss's armour below
 * its initial value during combat.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class Enemy extends Character {
    /** Number of turns remaining on the bleed status effect. */
    private int bleedTurns = 0;

    /**
     * Constructs a new Enemy with the given base statistics.
     *
     * @param hp       Starting HP value.
     * @param maxHp    Maximum HP value.
     * @param strength Base attack power.
     * @param defence  Base defensive power.
     */
    public Enemy(int hp, int maxHp, int strength, int defence) {
        super(hp, maxHp, strength, defence);
    }

    /**
     * Returns the number of turns remaining on the bleed status effect.
     * @return Remaining bleed turns (0 means no bleed active).
     */
    public int getBleedTurns() { return bleedTurns; }

    /**
     * Sets the number of turns for the bleed status effect.
     * @param turns Desired bleed duration in turns (0 to remove the effect).
     */
    public void setBleedTurns(int turns) { this.bleedTurns = turns; }

    /**
     * Directly sets the enemy's defence value using the {@code protected} field,
     * bypassing the parent's non-negative validation.
     * <p>
     * Used when a player skill reduces the boss's armour during combat.
     * Callers are responsible for applying {@code Math.max(0, ...)} before passing
     * the value to prevent negative defence.
     * </p>
     *
     * @param def The new defence value to assign.
     */
    @Override
    public void setDefence(int def) { this.defence = def; }
}
