package GameLogic;

import UI.CharacterHpBar;
import UI.XAnimate;
import character.Operator;
import character.Enemy;

/**
 * Manages the execution of skill actions and combat calculations.
 * <p>
 * Handles damage calculation, special effects (armour reduction, bleed),
 * healing, and triggers the corresponding animation for each action.
 * </p>
 */
public class SkillManager {

    /** Private constructor — this is a static utility class and should not be instantiated. */
    private SkillManager() {}

    /**
     * Executes the ultimate skill of the specified operator.
     * <p>
     * Skill effects by operator:
     * <ul>
     *   <li><b>King Noctis</b> — Reduces boss armour by 30, applies 3-turn bleed,
     *       and deals 650 direct damage.</li>
     *   <li><b>Kujo Jotaro</b> — Deals 550 direct damage.</li>
     *   <li><b>X (default)</b> — Calls {@link Operator#ult()} to buff strength
     *       and restore HP.</li>
     * </ul>
     * Always plays the operator's ultimate animation via {@link XAnimate#ult()}.
     *
     * @param operatorName  Name of the operator using the ultimate skill.
     * @param activePlayer  The player {@link Operator} performing the skill.
     * @param enemy         The {@link Enemy} boss that may receive damage or debuffs.
     * @param activeHpBar   The player's HP bar (updated if healing occurs).
     * @param enemyHpBar    The enemy's HP bar (updated if damage is dealt).
     * @param activeAnimate The player's animation component used to play the ultimate animation.
     */
    public static void castUltimate(String operatorName, Operator activePlayer, Enemy enemy,
                                    CharacterHpBar activeHpBar, CharacterHpBar enemyHpBar, XAnimate activeAnimate) {

        if (operatorName.equals("King Noctis")) {
            // Reduce boss armour by 30 and apply 3-turn bleed
            enemy.setDefence(Math.max(0, enemy.getDefence() - 30));
            enemy.setBleedTurns(3);
            int damage = 700;

            // Clamp damage so the boss HP cannot go below 0
            int actualDamage = Math.min(enemy.getHp(), damage);
            enemy.setHp(enemy.getHp() - actualDamage);
            enemyHpBar.takeDamage(actualDamage);
            System.out.println("Noctis's Garuda ULT! Boss armor reduced & bleeding for 3 turns!");

        } else if (operatorName.equals("Kujo Jotaro")) {
            // Heavy direct damage
            int damage = 550;
            int actualDamage = Math.min(enemy.getHp(), damage);
            enemy.setHp(enemy.getHp() - actualDamage);
            enemyHpBar.takeDamage(actualDamage);

        } else {
            // X (default): heal self via CardUlt logic
            int before = activePlayer.getHp();
            activePlayer.ult(); // CardUlt handles strength buff and HP restore
            int after  = activePlayer.getHp();
            // Passing a negative value to takeDamage signals a HP increase in the UI
            activeHpBar.takeDamage(before - after);
        }

        // Play the ultimate animation
        activeAnimate.ult();
    }

    /**
     * Handles a normal attack: updates the enemy HP bar and plays the attack animation.
     * <p>
     * Note: The actual HP deduction and damage calculation are performed in
     * {@code GameLogic#attackEnemy()} before this method is called.
     * This method is responsible only for UI updates and animation.
     * </p>
     *
     * @param activePlayer  The attacking {@link Operator} (used for context).
     * @param enemy         The {@link Enemy} that was attacked.
     * @param damage        The pre-calculated actual damage value to display.
     * @param enemyHpBar    The enemy's HP bar to update.
     * @param activeAnimate The player's animation component used to play the attack animation.
     */
    public static void castAttack(Operator activePlayer, Enemy enemy, int damage, CharacterHpBar enemyHpBar, XAnimate activeAnimate) {
        // HP deduction already occurred in GameLogic.attackEnemy(); only update UI here
        enemyHpBar.takeDamage(damage);
        activeAnimate.attack();
    }
}
