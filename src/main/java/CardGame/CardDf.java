package CardGame;

import character.Operator;

/**
 * Defense card that temporarily raises the owning operator's defence stat.
 * <p>
 * Sets the operator's guard state to {@code true} and adds a defence bonus.
 * The bonus is removed when the operator is hit (via {@code setIsGuard(false)}).
 * Guard stacking is prevented: if the operator is already guarding,
 * no additional defence is added.
 * </p>
 * <p>Implements {@link Guardable}.</p>
 *
 * @author Purin Sukawas
 * @version 1.0
 */
public class CardDf extends Card implements Guardable {
    private final Operator operator;

    /**
     * Constructs a defense card and binds it to the owning operator.
     *
     * @param strength  Attack power (unused by the defense card; inherited from {@link Card}).
     * @param defence   The amount of defence to add to the operator temporarily.
     * @param character The {@link Operator} that will receive the defence buff.
     */
    public CardDf(int strength, int defence, Operator character){
        super(strength, defence);
        this.operator = character;
    }

    /**
     * Activates the guard state, adding a temporary defence bonus to the operator.
     * <p>
     * The {@code if(!operator.isGuard())} check prevents defence from stacking
     * when guard is triggered multiple times in a row. Ult Orbs are still gained
     * regardless of whether the defence buff was applied.
     * </p>
     */
    @Override
    public void guard() {
        operator.setUltOrbs(operator.getUltOrbs() + 1);
        if(!operator.isGuard()) {
            this.operator.setDefence(this.operator.getDefence() + this.getDefence());
            operator.setIsGuard(true);
        }
    }
}
