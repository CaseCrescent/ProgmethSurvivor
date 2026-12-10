package CardGame;

import character.GameRules;
import character.Operator;

/**
 * Ultimate card that powers up the operator when 3 Ult Orbs are available.
 * <p>
 * On a successful activation, permanently increases the operator's strength
 * and restores HP (capped at max HP). Ult Orbs are always reset to 0 after
 * this method is called, regardless of whether the activation succeeded.
 * </p>
 * <p>Implements {@link Attackable}.</p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class CardUlt extends Card implements Attackable {
    private final Operator operator;

    /**
     * Constructs an ultimate card and binds it to the owning operator.
     *
     * @param strength The value added to the operator's strength on activation,
     *                 also used to calculate the heal amount.
     * @param defence  Combined with {@code strength} to calculate the heal amount
     *                 ({@code healAmount = strength + defence}).
     * @param operator The {@link Operator} that will receive the buff and healing.
     */
    public CardUlt(int strength, int defence, Operator operator) {
        super(strength, defence);
        this.operator = operator;
    }

    /**
     * Activates the ultimate skill if the operator has exactly 3 Ult Orbs.
     * <p>
     * Activation effects:
     * <ul>
     *   <li>Strength permanently increased by the card's {@link #getStrength()} value.</li>
     *   <li>HP restored by {@code (cardStrength + cardDefence)}, capped at max HP.</li>
     * </ul>
     * Ult Orbs are reset to 0 regardless of whether activation was successful.
     */
    @Override
    public void attack(character.Character c) {
        if(operator.getUltOrbs() == GameRules.ORBS_FOR_ULTIMATE) {
            System.out.println("Ult is using");
            operator.setStrength(operator.getStrength() + this.getStrength());
            operator.setHp(operator.getHp() + this.getStrength() + this.getDefence());
        }
        operator.setUltOrbs(0); // reset orb gauge
    }
}
