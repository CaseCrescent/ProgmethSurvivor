package GameLogic;

import character.GameRules;
import UI.CharacterHpBar;
import UI.EnemyModel;
import UI.Fx;
import UI.Theme;
import UI.XAnimate;
import character.Enemy;
import character.Operator;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/**
 * Applies the effect of ultimates and attacks to the fighters, then plays the matching animation.
 * The rules change the fighters' numbers right away; the health bar and damage number only follow
 * when the hit visibly lands.
 */
public class SkillManager {

    private static final Color DAMAGE_COLOR = UI.Theme.DAMAGE;
    private static final Color HEAL_COLOR = Theme.HP_HIGH;

    private SkillManager() {}

    /**
     * Casts the ultimate of the active operator and plays its animation.
     *
     * @param onDone runs when the whole animation has finished
     */
    public static void castUltimate(String operatorName, Operator activePlayer, Enemy enemy,
                                    CharacterHpBar activeHpBar, CharacterHpBar enemyHpBar,
                                    XAnimate activeAnimate, EnemyModel boss, Runnable onDone) {
        int enemyBefore = enemy.getHp();
        int selfBefore = activePlayer.getHp();
        int strengthBefore = activePlayer.getStrength();
        int armorBefore = enemy.getDefence();

        if (operatorName.equals("King Noctis")) {
            enemy.setDefence(Math.max(0, enemy.getDefence() - GameRules.NOCTIS_DEF_BREAK));
            enemy.setBleedTurns(GameRules.NOCTIS_BLEED_TURNS);
            int damage = GameRules.NOCTIS_ULT_DAMAGE;
            int actualDamage = Math.min(enemy.getHp(), damage);
            enemy.setHp(enemy.getHp() - actualDamage);
            System.out.println("Noctis's Garuda ULT! Boss armor reduced & bleeding for 3 turns!");
        } else if (operatorName.equals("Kujo Jotaro")) {
            int damage = GameRules.JOTARO_ULT_DAMAGE;
            int actualDamage = Math.min(enemy.getHp(), damage);
            enemy.setHp(enemy.getHp() - actualDamage);
        } else {
            activePlayer.ult(); // CardUlt handles strength buff and HP restore
        }

        int enemyAfter = enemy.getHp();
        int selfAfter = activePlayer.getHp();
        int strengthAfter = activePlayer.getStrength();
        int armorAfter = enemy.getDefence();

        activeAnimate.ult(boss, share -> {
            if (enemyAfter != enemyBefore) landOnBoss(enemyHpBar, boss, enemyBefore, enemyAfter, share, false);
            if (share < 1.0) return;
            GameLogic.showStatuses();
            if (selfAfter > selfBefore) {
                activeHpBar.showHp(selfAfter, 500);
                popAboveHero(activeAnimate, "+" + (selfAfter - selfBefore), HEAL_COLOR, 34);
            }
            if (strengthAfter > strengthBefore) popAboveHero(activeAnimate, "ATK UP", Theme.GOLD, 24);
            if (armorAfter < armorBefore) popAboveBoss(boss, "DEF -" + (armorBefore - armorAfter), Theme.ENEMY, 22, 116);
            if (enemy.getBleedTurns() > 0 && operatorName.equals("King Noctis")) popAboveBoss(boss, "BLEED", Theme.BLEED, 22, 142);
        }, onDone);
    }

    /**
     * Plays a normal attack. The hit lands (bar, number, boss reaction) when the animation reaches it.
     *
     * @param enemyHpBefore the boss's health before the attack was applied by the rules
     */
    public static void castAttack(Enemy enemy, int enemyHpBefore, CharacterHpBar enemyHpBar,
                                  XAnimate activeAnimate, EnemyModel boss, boolean critical, Runnable onDone) {
        int enemyAfter = enemy.getHp();
        activeAnimate.attack(boss, () -> landOnBoss(enemyHpBar, boss, enemyHpBefore, enemyAfter, 1.0, critical), onDone);
    }

    /** Moves the boss's health bar to where {@code share} of the damage has landed, and shows the hit. */
    private static void landOnBoss(CharacterHpBar bar, EnemyModel boss, int before, int after, double share, boolean critical) {
        double shown = before - (before - after) * share;
        bar.showHp(shown, share < 1.0 ? 160 : 320);
        boolean flash = EnemyModel.isHeavyBlow(share);
        if (critical) boss.hitCritical(); else if (flash) boss.hit(); else boss.hitLight();
        if (share < 1.0) return;
        GameLogic.showBossStatus(); // armour and bleeding change on the blow that causes them
        if (after <= 0) GameLogic.bossFell();
        if (critical) {
            popAboveBoss(boss, "CRITICAL", Theme.CRIT, 24, 40);
            popAboveBoss(boss, "-" + (before - after), Theme.CRIT, 54, 84);
        } else {
            popAboveBoss(boss, "-" + (before - after), DAMAGE_COLOR, 40, 70);
        }
    }

    /** Boss popups sit on the boss's body, below its health bar and status chips (which are above {@code getTopY()}), and rise only a little. */
    private static final double BOSS_POP_RISE = 26;

    private static void popAboveBoss(EnemyModel boss, String text, Color color, double size, double dy) {
        if (Fx.layer() != null) Fx.floatText(Fx.layer(), text, boss.getHitX(), boss.getTopY() + dy, color, size, BOSS_POP_RISE);
    }

    private static void popAboveHero(XAnimate hero, String text, Color color, double size) {
        if (Fx.layer() != null) {
            Fx.floatText(Fx.layer(), text, hero.getFootX(), hero.getGroundY() - hero.bodyHeightPx() + 16, color, size, 26);
        }
    }
}
