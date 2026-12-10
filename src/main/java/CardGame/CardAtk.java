package CardGame;

import character.Character;
import character.CombatDice;
import character.Operator;

/**
 * Attack card that deals damage to a target character.
 * <p>
 * Calculates actual damage as:
 * {@code actualDamage = max(0, cardStrength + operatorStrength - targetDefence)}.
 * Also awards 1 Ult Orb to the owning operator on each attack.
 * </p>
 * <p>Implements {@link Attackable}.</p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class CardAtk extends Card implements Attackable {
    /** A critical hit deals this many times the normal damage. */
    public static final double CRIT_MULTIPLIER = 1.5;

    private boolean critical;
    private int actualDamage;
    private final Operator operator;

    /**
     * Constructs an attack card and binds it to the owning operator.
     *
     * @param strength  Base attack power of the card (added to the operator's strength on attack).
     * @param defence   Defensive power (unused by the attack card; inherited from {@link Card}).
     * @param character The {@link Operator} that owns this card and provides its strength value.
     */
    public CardAtk(int strength, int defence, Operator character){
        super(strength, defence);
        this.operator = character;
    }

    /**
     * Calculates the actual damage and reduces the target's HP.
     * <p>
     * Formula: {@code actualDamage = max(0, (cardStrength + operatorStrength) - targetDefence)}.
     * The result is clamped to 0 to prevent accidentally healing the enemy.
     * Also grants 1 Ult Orb to the owning operator.
     * </p>
     *
     * @param target The {@link Character} that will receive the damage.
     */
    @Override
    public void attack(Character target){
        int baseDamage = Math.max(0, (this.getStrength() + operator.getStrength()) - target.getDefence());
        critical = baseDamage > 0 && CombatDice.roll(operator.getCritChance());
        actualDamage = critical ? (int) Math.round(baseDamage * CRIT_MULTIPLIER) : baseDamage;
        target.setHp(target.getHp() - actualDamage);
        operator.setUltOrbs(operator.getUltOrbs() + 1);
        System.out.println("show current obs: " + operator.getUltOrbs());
    }

    /**
     * Returns the actual damage dealt by the most recent attack.
     * <p>Call {@link #attack(Character)} first to update this value.</p>
     *
     * @return The last calculated actual damage value (0 if no attack has been made yet).
     */
    public int actualDamage(){
        return actualDamage;
    }

    /** True if the last attack was a critical hit. */
    public boolean wasCritical() {
        return critical;
    }
}
