package GameLogic;

import UI.Sfx;
import javafx.scene.media.AudioClip;
import UI.CharacterHpBar;
import UI.Director;
import UI.EnemyModel;
import UI.Fx;
import UI.Theme;
import UI.XAnimate;
import character.GameRules;
import character.Enemy;
import character.Operator;
import javafx.scene.layout.Pane;
import character.CombatDice;
import character.CombatProfile;
import CardGame.CardAtk;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * The boss's turn. The rules (bleed, random living target, damage = strength - defence) are exactly
 * as before; what changed is that the boss now visibly lunges and the hit lands on screen.
 */
public class EnemyAI {

    private static final double THINK_MS = 900;
    private static final double BLEED_VIEW_MS = 800;
    private static final double AFTER_ATTACK_MS = 600;
    private static final double LUNGE_DISTANCE = 110;
    /** Words above a hero rise only this far, so they stop before the health bar. */
    private static final double HERO_RISE = 26;
    /** The hero starts to step aside this long after the strike is launched. */
    private static final int STEP_ASIDE_MS = 90;
    private static final Color BLEED_COLOR = UI.Theme.BLEED;

    private EnemyAI() {}

    /**
     * Plays the enemy turn and calls {@code onTurnEnd} when everything has finished.
     */
    public static void executeEnemyTurn(Enemy enemy, CharacterHpBar enemyHpBar, EnemyModel boss,
                                        List<Operator> players, List<CharacterHpBar> playerHpBars,
                                        List<XAnimate> animates, Runnable onTurnEnd) {
        Director.after(THINK_MS, () -> {
            if (enemy.getBleedTurns() > 0) {
                int bleedDmg = GameRules.BLEED_DAMAGE_PER_TURN;
                int actualBleed = Math.min(enemy.getHp(), bleedDmg);
                enemy.setHp(enemy.getHp() - actualBleed);
                enemy.setBleedTurns(enemy.getBleedTurns() - 1);
                System.out.println("Boss takes " + actualBleed + " BLEED damage!");
                enemyHpBar.showHp(enemy.getHp(), 350);
                boss.hit();
                Sfx.play(Sfx.clip(HIT_SOUND));
                GameLogic.showBossStatus();
                if (enemy.getHp() <= 0) GameLogic.bossFell();
                if (Fx.layer() != null) {
                    Fx.floatText(Fx.layer(), "-" + actualBleed, boss.getHitX(), boss.getTopY() + 70, BLEED_COLOR, 32, 26); // on the body, below the health bar and chips
                }
                Director.after(BLEED_VIEW_MS, () -> attackIfAlive(enemy, boss, players, playerHpBars, animates, onTurnEnd));
            } else {
                attackIfAlive(enemy, boss, players, playerHpBars, animates, onTurnEnd);
            }
        });
    }

    private static void attackIfAlive(Enemy enemy, EnemyModel boss, List<Operator> players,
                                      List<CharacterHpBar> playerHpBars, List<XAnimate> animates,
                                      Runnable onTurnEnd) {
        List<Integer> aliveIndexes = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getHp() > 0) aliveIndexes.add(i);
        }
        if (enemy.getHp() <= 0 || aliveIndexes.isEmpty()) {
            Director.after(AFTER_ATTACK_MS, onTurnEnd);
            return;
        }

        int targetIndex = aliveIndexes.get(CombatDice.pick(aliveIndexes.size()));
        Operator targetPlayer = players.get(targetIndex);
        CharacterHpBar targetHpBar = playerHpBars.get(targetIndex);
        XAnimate targetAnimate = animates.get(targetIndex);

        boolean dodged = CombatDice.roll(targetPlayer.getDodgeChance()); // a dodged attack does nothing, the guard stays up
        int baseDamage = dodged ? 0 : Math.max(0, enemy.getStrength() - targetPlayer.getDefence());
        boolean critical = baseDamage > 0 && CombatDice.roll(CombatProfile.BOSS_CRIT_CHANCE);
        int enemyDamage = critical ? (int) Math.round(baseDamage * CardAtk.CRIT_MULTIPLIER) : baseDamage;
        int actualDamage = Math.min(targetPlayer.getHp(), enemyDamage);
        boolean wasGuarding = targetPlayer.isGuard();
        targetPlayer.setHp(targetPlayer.getHp() - actualDamage);
        if (!dodged) targetPlayer.setIsGuard(false);

        int[] pending = {2}; // the lunge and the hit must both be over
        Runnable oneDone = () -> {
            if (--pending[0] == 0) Director.after(AFTER_ATTACK_MS, onTurnEnd);
        };
        boss.lunge(LUNGE_DISTANCE, () -> {
            if (!dodged) soundOnArrival(wasGuarding || actualDamage <= 0 ? BLOCK_SOUND : HIT_SOUND);
            launchStrike(boss, targetAnimate, dodged, () -> {
                land(targetPlayer, targetHpBar, targetAnimate, actualDamage, wasGuarding, dodged, critical);
                oneDone.run();
            });
        }, oneDone);
    }

    private static void launchStrike(EnemyModel boss, XAnimate target, boolean dodged, Runnable onArrive) {
        Pane layer = Fx.layer();
        if (layer == null) {
            onArrive.run();
            return;
        }
        double toX = target.getStrikeX();
        if (dodged) Director.after(STEP_ASIDE_MS, target::dodge); // steps away while the strike is still flying
        double toY = target.getGroundY() - target.bodyHeightPx() * 0.5;
        Fx.streak(layer, boss.getFrontX() + LUNGE_DISTANCE, boss.getHitY(), toX, toY, Theme.ENEMY, STRIKE_MS, onArrive);
    }

    private static final int STRIKE_MS = 260;
    private static final String HIT_SOUND = "/sound/attack.wav";
    private static final String BLOCK_SOUND = "/sound/block_sound.wav";

    /** Times the effect so it is heard as the boss's strike reaches the hero. */
    private static void soundOnArrival(String resource) {
        AudioClip clip = Sfx.clip(resource);
        Director.after((int) Math.max(0, STRIKE_MS - Sfx.leadMillis(clip)), () -> Sfx.play(clip));
    }

    private static void land(Operator target, CharacterHpBar bar, XAnimate animate, int damage, boolean wasGuarding, boolean dodged, boolean critical) {
        if (dodged) {
            Pane missLayer = Fx.layer();
            if (missLayer != null) {
                Fx.floatText(missLayer, "DODGE", animate.getFootX(), animate.getGroundY() - animate.bodyHeightPx() + 16, Theme.ALLY, 30, HERO_RISE);
            }
            return;
        }
        bar.showHp(target.getHp(), 300);
        bar.statusIcons().endGuard(); // a hit ends the guard
        if (wasGuarding) animate.guardBroken();
        Pane layer = Fx.layer();
        double headY = animate.getGroundY() - animate.bodyHeightPx() - 8;
        if (damage > 0) {
            if (critical) animate.hurtCritical(); else animate.hurt();
            if (layer != null && critical) {
                Fx.floatText(layer, "CRITICAL", animate.getFootX(), headY + 2, Theme.CRIT, 22, HERO_RISE);
                Fx.floatText(layer, "-" + damage, animate.getFootX(), headY + 34, Theme.CRIT, 46, HERO_RISE);
            } else if (layer != null) {
                Fx.floatText(layer, "-" + damage, animate.getFootX(), headY + 24, Theme.ENEMY, 36, HERO_RISE);
            }
        } else if (layer != null) {
            Fx.ring(layer, animate.getFootX(), animate.getGroundY() - animate.bodyHeightPx() * 0.5, Theme.ALLY, 70, 420);
            Fx.floatText(layer, "BLOCKED", animate.getFootX(), headY + 20, Theme.ALLY, 26, HERO_RISE);
        } else if (wasGuarding) {
            System.out.println("Guard absorbed the hit");
        }
        if (target.getHp() <= 0) {
            animate.defeat();
            GameLogic.heroFell();
        }
    }
}
