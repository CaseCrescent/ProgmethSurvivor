package character;

import CardGame.Card;
import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;

/**
 * Player-controlled character (Operator).
 * <p>
 * Extends {@link Character} with a card deck ({@link CardAtk}, {@link CardDf}, {@link CardUlt}),
 * an Ult Orb gauge (max 3), and a guard status that temporarily boosts defence.
 * </p>
 */
public class Operator extends Character {
    private CardAtk atkCard;
    private CardDf dfCard;
    private CardUlt Ult;
    private Enemy target;
    private int ultOrbs;
    private boolean isGuard = false;
    private int initDef; // stores the base defence for guard reset
    private double critChance;
    private double dodgeChance;

    /**
     * Constructs a new Operator and records the initial defence value
     * so it can be restored when the guard state is cleared.
     *
     * @param hp       Starting HP value.
     * @param maxHp    Maximum HP value.
     * @param strength Base attack power.
     * @param defence  Base defensive power (stored as {@code initDef} for guard reset).
     */
    public Operator(int hp, int maxHp, int strength, int defence) {
        super(hp, maxHp, strength, defence);
        initDef = defence;
    }

    /**
     * Uses the attack card against the currently set target.
     */
    public void attack() {
        this.atkCard.attack(this.target);
    }

    /**
     * Uses the defense card to enter the guard state and gain a temporary defence bonus.
     */
    public void guard(){
        this.dfCard.guard();
    }

    /**
     * Uses the ultimate card (requires 3 Ult Orbs).
     */
    public void ult(){
        this.Ult.attack(this.target);
    }

    /**
     * Sets the enemy target that this operator will attack.
     * @param enemy The {@link Enemy} to target.
     */
    public void setTarget(Enemy enemy) {
        this.target = enemy;
    }

    /**
     * Equips the three card slots for this operator.
     *
     * @param atkCard The attack card (must be a {@link CardAtk}).
     * @param dfCard  The defense card (must be a {@link CardDf}).
     * @param Ult     The ultimate card (must be a {@link CardUlt}).
     */
    public void setAll(Card atkCard, Card dfCard, Card Ult){
        this.atkCard = (CardAtk) atkCard;
        this.dfCard  = (CardDf)  dfCard;
        this.Ult     = (CardUlt) Ult;
    }

    /**
     * Returns the attack card equipped to this operator.
     * @return The equipped {@link CardAtk}.
     */
    public Card getAtkCard() { return atkCard; }

    /**
     * Returns the defense card equipped to this operator.
     * @return The equipped {@link CardDf}.
     */
    public Card getDfCard() { return dfCard; }

    /**
     * Returns the ultimate card equipped to this operator.
     * @return The equipped {@link CardUlt}.
     */
    public Card getUlt() { return Ult; }

    /**
     * Sets the number of Ult Orbs, capped at a maximum of 3.
     * @param orbs Desired orb count.
     */
    public void setUltOrbs(int orbs) {
        if(orbs > GameRules.ORBS_FOR_ULTIMATE) {
            this.ultOrbs = GameRules.ORBS_FOR_ULTIMATE;
        } else {
            this.ultOrbs = orbs;
        }
    }

    /**
     * Returns the current Ult Orb count.
     * @return Number of orbs (0 – 3).
     */
    public int getUltOrbs() {
        return ultOrbs;
    }

    /**
     * Sets the guard status. When set to {@code false}, resets the defence
     * value back to the initial base ({@code initDef}).
     *
     * @param isGuard {@code true} to enter guard state; {@code false} to exit
     *                and restore the base defence value.
     */
    public void setIsGuard(boolean isGuard) {
        this.isGuard = isGuard;
        if(!isGuard) {
            this.setDefence(initDef);
        }
    }

    /**
     * Returns whether this operator is currently in the guard state.
     * @return {@code true} if guarding, {@code false} otherwise.
     */
    public boolean isGuard() {
        return isGuard;
    }

    /** Chance (0..1) that a normal attack is a critical hit. */
    public double getCritChance() { return critChance; }

    public void setCritChance(double chance) { this.critChance = Math.max(0, Math.min(0.95, chance)); }

    /** Chance (0..1) to dodge a boss attack completely. */
    public double getDodgeChance() { return dodgeChance; }

    public void setDodgeChance(double chance) { this.dodgeChance = Math.max(0, Math.min(0.95, chance)); }
}
