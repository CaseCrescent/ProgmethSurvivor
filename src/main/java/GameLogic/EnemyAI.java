package GameLogic;

import UI.CharacterHpBar;
import UI.TurnIndicator;
import character.Operator;
import character.Enemy;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controls the artificial intelligence behaviour of the enemy character.
 * <p>
 * Runs on a separate thread to avoid blocking the JavaFX UI thread
 * during the enemy's decision delay and attack animation.
 * </p>
 */
public class EnemyAI {

    /** Private constructor — this is a static utility class and should not be instantiated. */
    private EnemyAI() {}

    /**
     * Executes the enemy's turn on a background daemon thread.
     * <p>
     * Sequence:
     * <ol>
     *   <li>Wait 1 second (thinking delay).</li>
     *   <li>Process bleed status effect if active.</li>
     *   <li>Randomly select a living player and deal damage.</li>
     *   <li>Wait 1 second, then invoke {@code onTurnEnd}.</li>
     * </ol>
     *
     * @param enemy          The enemy whose stats are used for attack calculation.
     * @param enemyHpBar     The enemy's HP bar used to verify the scene is still active.
     * @param players        List of player {@link Operator} objects.
     * @param playerHpBars   List of HP bars corresponding to each player.
     * @param turnIndicator  The turn indicator UI element.
     * @param onTurnEnd      Callback invoked on the JavaFX thread after the enemy's
     *                       turn completes, signalling {@link GameLogic} to proceed.
     */
    public static void executeEnemyTurn(Enemy enemy, CharacterHpBar enemyHpBar,
                                        List<Operator> players, List<CharacterHpBar> playerHpBars,
                                        TurnIndicator turnIndicator, Runnable onTurnEnd) {

        Thread t = new Thread(() -> {
            try {
                Thread.sleep(1000); // thinking delay

                Platform.runLater(() -> {
                    // Guard against NPE if the game is closed while the AI is thinking
                    if (enemyHpBar.getScene() == null) return;

                    // 1. Process bleed damage
                    if (enemy.getBleedTurns() > 0) {
                        int bleedDmg = 100;
                        int actualBleed = Math.min(enemy.getHp(), bleedDmg);
                        enemy.setHp(enemy.getHp() - actualBleed);
                        enemyHpBar.takeDamage(actualBleed);
                        enemy.setBleedTurns(enemy.getBleedTurns() - 1);
                        System.out.println("Boss takes " + actualBleed + " BLEED damage!");
                    }

                    // 2. Attack a random living player
                    if (enemy.getHp() > 0) {
                        List<Integer> aliveIndexes = new ArrayList<>();
                        for (int i = 0; i < players.size(); i++) {
                            if (players.get(i).getHp() > 0) aliveIndexes.add(i);
                        }

                        if (!aliveIndexes.isEmpty()) {
                            Random rand = new Random();
                            int targetIndex = aliveIndexes.get(rand.nextInt(aliveIndexes.size()));

                            Operator targetPlayer = players.get(targetIndex);
                            CharacterHpBar targetHpBar = playerHpBars.get(targetIndex);

                            // Damage is reduced by the target's current defence
                            int enemyDamage  = Math.max(0, enemy.getStrength() - targetPlayer.getDefence());
                            int actualDamage = Math.min(targetPlayer.getHp(), enemyDamage);

                            targetPlayer.setHp(targetPlayer.getHp() - actualDamage);
                            targetHpBar.takeDamage(actualDamage);

                            // Taking a hit removes the guard status
                            targetPlayer.setIsGuard(false);
                        }
                    }
                });

                Thread.sleep(1000); // post-attack delay

                Platform.runLater(() -> {
                    if (enemyHpBar.getScene() != null) {
                        onTurnEnd.run(); // signal turn end back to GameLogic
                    }
                });

            } catch (InterruptedException e1) {
                e1.printStackTrace();
            }
        });
        t.setDaemon(true); // daemon thread: closes automatically with the main application
        t.start();
    }
}
