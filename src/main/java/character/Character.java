package character;

/**
 * Abstract base class for all characters in the game.
 * <p>
 * Stores and validates fundamental stats: HP, MaxHP, Strength, and Defence.
 * Setters enforce data validation (clamping) to keep values within legal ranges.
 * </p>
 */
public abstract class Character {
    private int hp;
    private int maxHp;
    private int strength;

    /**
     * Defence value. Declared {@code protected} so subclasses such as
     * {@link Operator} and {@link Enemy} can access it directly when needed.
     */
    protected int defence;

    /**
     * Constructs a new character with the given base statistics.
     *
     * @param hp       Starting HP value.
     * @param maxHp    Maximum HP value.
     * @param strength Base attack power.
     * @param defence  Base defensive power.
     */
    public Character(int hp, int maxHp, int strength, int defence) {
        setMaxHp(maxHp);
        setHp(hp);
        setStrength(strength);
        setDefence(defence);
    }

    /**
     * Returns the character's current HP.
     * @return Current HP (always between 0 and MaxHP).
     */
    public int getHp() {
        return hp;
    }

    /**
     * Sets the character's HP, clamped to the range [0, MaxHP].
     * @param hp The desired HP value.
     */
    public void setHp(int hp) {
        if(hp > maxHp) {
            hp = maxHp;
        }
        if(hp < 0) {
            hp = 0;
        }
        this.hp = hp;
    }

    /**
     * Returns the character's maximum HP.
     * @return MaxHP value.
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Sets the character's maximum HP.
     * @param maxHp The new MaxHP value.
     */
    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    /**
     * Returns the character's attack power.
     * @return Strength value (minimum 1).
     */
    public int getStrength() {
        return strength;
    }

    /**
     * Sets the character's attack power, clamped to a minimum of 1.
     * @param strength The desired Strength value.
     */
    public void setStrength(int strength) {
        if(strength < 1) {
            strength = 1;
        }
        this.strength = strength;
    }

    /**
     * Returns the character's defensive power.
     * @return Defence value (minimum 0).
     */
    public int getDefence() {
        return defence;
    }

    /**
     * Sets the character's defensive power, clamped to a minimum of 0.
     * @param defence The desired Defence value.
     */
    public void setDefence(int defence) {
        if(defence < 0) {
            defence = 0;
        }
        this.defence = defence;
    }
}
