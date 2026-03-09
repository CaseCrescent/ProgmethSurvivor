package CardGame;

/**
 * Abstract base class for all card types in the game.
 * <p>
 * Stores the fundamental card statistics: attack power (strength) and
 * defensive power (defence).
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public abstract class Card {
    /** Attack power of this card. */
    private int strength;
    /** Defensive power of this card. */
    private int defence;

    /**
     * Constructs a new card with the given base statistics.
     *
     * @param strength Initial attack power.
     * @param defence  Initial defensive power.
     */
    public Card(int strength, int defence) {
        setStrength(strength);
        setDefence(defence);
    }

    /**
     * Returns the attack power of this card.
     * @return Attack power value (int).
     */
    public int getStrength() {
        return strength;
    }

    /**
     * Sets the attack power of this card.
     * @param strength New attack power value.
     */
    public void setStrength(int strength) {
        this.strength = strength;
    }

    /**
     * Returns the defensive power of this card.
     * @return Defensive power value (int).
     */
    public int getDefence() {
        return defence;
    }

    /**
     * Sets the defensive power of this card.
     * @param defence New defensive power value.
     */
    public void setDefence(int defence) {
        this.defence = defence;
    }
}
