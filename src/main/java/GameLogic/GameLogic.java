package GameLogic;

import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;
import UI.*;
import application.SceneAndSoundManager;
import character.Enemy;
import character.Operator;
import java.util.List;
import javafx.application.Platform;

/**
 * Core game controller implementing the turn-based battle system.
 * <p>
 * Manages the action state machine, character selection, card interactions,
 * win/lose condition checks, and coordinates between the UI layer and the
 * data/logic layer.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.5
 */
public class GameLogic {

    /** Private constructor — this is a static controller class and should not be instantiated. */
    private GameLogic() {}

    /**
     * Represents the possible states of the game's internal state machine.
     */
    public enum ActionState {
        /** Waiting for the player to select a character. */
        PLAYER_SELECT_CHARACTER,
        /** Waiting for the player to select a card. */
        PLAYER_SELECT_CARD,
        /** Waiting for the player to select a target (for attack). */
        PLAYER_SELECT_TARGET,
        /** The enemy is currently taking its turn. */
        ENEMY_TURN,
        /** The battle has ended. */
        GAME_OVER
    }

    private static ActionState currentState;
    private static CardUI selectedCardUI;

    private static List<String> teamNames;
    private static Enemy enemy;
    private static int actionsLeft;
    private static CharacterHpBar characterHpBar2;
    private static SceneAndSoundManager app;
    private static TurnIndicator turnIndicator;

    private static List<Operator> players;
    private static List<CharacterHpBar> playerHpBars;
    private static List<XAnimate> playerAnimates;

    private static Operator activePlayer;
    private static XAnimate activeAnimate;
    private static CharacterHpBar activeHpBar;

    private static CardUI atkCardUI;
    private static CardUI guardCardUI;
    private static CardUI ultCardUI;

    private static int currentAlivePlayers;
    private static boolean isEnemyDead;

    /** Prevents any game logic from running after the battle has ended. */
    private static boolean isGameEnded = false;
    /** Prevents rapid repeated inputs while an animation is in progress. */
    private static boolean isProcessing = false;

    /**
     * Initialises all game state and wires up event handlers.
     * <p>Must be called once per new battle session.</p>
     *
     * @param teamNames      List of character name strings for the player's team.
     * @param players        List of player {@link Operator} objects.
     * @param enemy          The {@link Enemy} boss for this battle.
     * @param atkCardUI      UI component for the attack card.
     * @param guardCardUI    UI component for the defense card.
     * @param ultCardUI      UI component for the ultimate card.
     * @param playerHpBars   List of HP bar components for each player.
     * @param characterHpBar2 HP bar component for the enemy.
     * @param playerAnimates List of animation components for each player.
     * @param enemyModel     The enemy model component (click target for attacks).
     * @param turnIndicator  The turn indicator UI element.
     * @param app            The {@link SceneAndSoundManager} for audio and scene navigation.
     */
    public static void init(List<String> teamNames, List<Operator> players, Enemy enemy,
                            CardUI atkCardUI, CardUI guardCardUI, CardUI ultCardUI,
                            List<CharacterHpBar> playerHpBars, CharacterHpBar characterHpBar2,
                            List<XAnimate> playerAnimates, EnemyModel enemyModel,
                            TurnIndicator turnIndicator, SceneAndSoundManager app) {

        GameLogic.teamNames        = teamNames;
        GameLogic.players          = players;
        GameLogic.enemy            = enemy;
        GameLogic.playerHpBars     = playerHpBars;
        GameLogic.characterHpBar2  = characterHpBar2;
        GameLogic.playerAnimates   = playerAnimates;
        GameLogic.turnIndicator    = turnIndicator;
        GameLogic.app              = app;

        GameLogic.atkCardUI   = atkCardUI;
        GameLogic.guardCardUI = guardCardUI;
        GameLogic.ultCardUI   = ultCardUI;

        currentAlivePlayers = players.size();
        isEnemyDead         = false;

        // Reset state for a fresh battle
        isGameEnded    = false;
        isProcessing   = false;
        selectedCardUI = null;
        currentState   = ActionState.PLAYER_SELECT_CHARACTER;

        startPlayerTurn();

        // Attach character selection listeners
        for (int i = 0; i < players.size(); i++) {
            final int index = i;
            playerAnimates.get(index).setOnMouseClicked(e -> selectCharacter(index, atkCardUI, guardCardUI, ultCardUI));
        }

        setupCardInteraction(atkCardUI, guardCardUI, ultCardUI);
        enemyModel.setOnMouseClicked(e -> attackEnemy());
    }

    /**
     * Begins the player's turn by resetting the action counter and refreshing input locks.
     * <p>
     * If only one player is still alive, that character is selected automatically.
     * </p>
     */
    private static void startPlayerTurn() {
        if (currentState == ActionState.GAME_OVER) return;

        actionsLeft  = 2; // 2 actions per player turn
        turnIndicator.updateTurn(0);
        isProcessing = false; // unlock input

        // Find all living player indices
        java.util.List<Integer> aliveIndexes = new java.util.ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getHp() > 0) {
                aliveIndexes.add(i);
            }
        }

        // Auto-select if only one player survives
        if (aliveIndexes.size() == 1) {
            currentState = ActionState.PLAYER_SELECT_CHARACTER;
            selectCharacter(aliveIndexes.get(0), atkCardUI, guardCardUI, ultCardUI);
        } else {
            currentState = ActionState.PLAYER_SELECT_CHARACTER;
            activePlayer = null;
            atkCardUI.setLogicalCard(null);
            guardCardUI.setLogicalCard(null);
            ultCardUI.setLogicalCard(null);
            for (CharacterHpBar hpBar : playerHpBars) {
                hpBar.showActiveIndicator(false);
            }
        }
    }

    /**
     * Selects the character at the given index as the active character for this action.
     *
     * @param index The index of the character in the players list.
     * @param atk   The attack card UI to update.
     * @param guard The defense card UI to update.
     * @param ult   The ultimate card UI to update.
     */
    private static void selectCharacter(int index, CardUI atk, CardUI guard, CardUI ult) {
        if (currentState == ActionState.GAME_OVER || isProcessing) return;

        if ((currentState == ActionState.PLAYER_SELECT_CHARACTER || currentState == ActionState.PLAYER_SELECT_CARD) && players.get(index).getHp() > 0) {
            activePlayer  = players.get(index);
            activeAnimate = playerAnimates.get(index);
            activeHpBar   = playerHpBars.get(index);

            // Update active indicator arrow
            for (CharacterHpBar hpBar : playerHpBars) {
                hpBar.showActiveIndicator(false);
            }
            activeHpBar.showActiveIndicator(true);
            activeHpBar.updateOrbs(activePlayer.getUltOrbs());

            // Bind the logical cards to their UI slots
            atk.setLogicalCard(activePlayer.getAtkCard());
            guard.setLogicalCard(activePlayer.getDfCard());
            ult.setLogicalCard(activePlayer.getUlt());

            currentState = ActionState.PLAYER_SELECT_CARD;
        }
    }

    /**
     * Attaches mouse-click event handlers to all three card UI components.
     *
     * @param atkUI   Attack card UI.
     * @param guardUI Defense card UI.
     * @param ultUI   Ultimate card UI.
     */
    private static void setupCardInteraction(CardUI atkUI, CardUI guardUI, CardUI ultUI) {
        atkUI.setOnMouseClicked(e -> handleCardClick(atkUI));
        guardUI.setOnMouseClicked(e -> handleCardClick(guardUI));
        ultUI.setOnMouseClicked(e -> handleCardClick(ultUI));
    }

    /**
     * Handles a click on a card UI component and executes the corresponding action.
     * <p>
     * Attack cards transition to {@code PLAYER_SELECT_TARGET} state.
     * Defense and ultimate cards execute immediately.
     * </p>
     *
     * @param cardUI The card UI that was clicked.
     */
    private static void handleCardClick(CardUI cardUI) {
        if (currentState != ActionState.PLAYER_SELECT_CARD || isProcessing) return;

        var logicalCard = cardUI.getLogicalCard();

        if (logicalCard instanceof CardAtk) {
            selectedCardUI = cardUI;
            currentState = ActionState.PLAYER_SELECT_TARGET; // wait for target click

        } else if (logicalCard instanceof CardDf) {
            isProcessing = true;
            activePlayer.guard();
            activeHpBar.updateOrbs(activePlayer.getUltOrbs());
            activeAnimate.guard();
            finishSingleAction();

        } else if (logicalCard instanceof CardUlt) {
            if (activePlayer.getUltOrbs() == 3) {
                isProcessing = true;
                String opName = teamNames.get(players.indexOf(activePlayer));
                // Play cutscene before applying the skill
                app.playUltimateCutscene(opName, () -> {
                    SkillManager.castUltimate(opName, activePlayer, enemy, activeHpBar, characterHpBar2, activeAnimate);
                    activePlayer.setUltOrbs(0);
                    activeHpBar.updateOrbs(0);
                    finishSingleAction();
                });
            } else {
                System.out.println("Not enough Ult Orbs!");
            }
        }
    }

    /**
     * Executes the attack against the enemy when the player clicks the enemy model.
     * <p>
     * Only triggers when the state is {@code PLAYER_SELECT_TARGET} and an attack card
     * is selected. Calls {@link Operator#attack()} first so that
     * {@link CardAtk#actualDamage()} returns the freshly calculated value.
     * </p>
     */
    private static void attackEnemy() {
        if (currentState == ActionState.PLAYER_SELECT_TARGET && selectedCardUI != null && !isProcessing) {
            if (selectedCardUI.getLogicalCard() instanceof CardAtk) {
                isProcessing = true;
                // Call attack() first so actualDamage() reflects this round's value
                activePlayer.attack();
                int damage = ((CardAtk) activePlayer.getAtkCard()).actualDamage();
                activeHpBar.updateOrbs(activePlayer.getUltOrbs());
                SkillManager.castAttack(activePlayer, enemy, damage, characterHpBar2, activeAnimate);
                finishSingleAction();
            }
        }
    }

    /**
     * Finalises one action, decrements the remaining action count, and either
     * continues the player's turn or hands control to the enemy.
     */
    private static void finishSingleAction() {
        selectedCardUI = null;
        checkEndGame();

        if (currentState != ActionState.GAME_OVER) {
            actionsLeft--;
            if (actionsLeft <= 0) {
                // No actions remaining — start the enemy's turn
                currentState = ActionState.ENEMY_TURN;
                turnIndicator.updateTurn(1);

                EnemyAI.executeEnemyTurn(enemy, characterHpBar2, players, playerHpBars, turnIndicator, () -> {
                    checkEndGame();
                    if (currentState != ActionState.GAME_OVER) startPlayerTurn();
                });

            } else {
                // Actions remaining — continue player's turn
                currentState = ActionState.PLAYER_SELECT_CARD;
                isProcessing = false;
            }
        }
    }

    /**
     * Checks win and lose conditions and triggers the game-over screen if met.
     * <p>
     * Lose condition: all players have 0 HP.
     * Win condition: the enemy has 0 HP.
     * </p>
     */
    private static void checkEndGame() {
        int aliveCount = 0;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getHp() > 0) {
                aliveCount++;
            } else {
                playerAnimates.get(i).setOpacity(0.3); // dim defeated characters
            }
        }

        // Play death sound when a character falls
        if (aliveCount < currentAlivePlayers) {
            Platform.runLater(() -> app.playDeathSound());
            currentAlivePlayers = aliveCount;
        }
        if (enemy.getHp() <= 0 && !isEnemyDead) {
            Platform.runLater(() -> app.playDeathSound());
            isEnemyDead = true;
        }

        // Lose condition: all players defeated
        if (aliveCount == 0 && currentState != ActionState.GAME_OVER) {
            currentState = ActionState.GAME_OVER;
            isGameEnded  = true;
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (Exception e) {}
                Platform.runLater(() -> app.showGameOver("YOU LOSE!"));
            }).start();
        }
        // Win condition: enemy defeated
        else if (enemy.getHp() <= 0 && currentState != ActionState.GAME_OVER) {
            currentState = ActionState.GAME_OVER;
            isGameEnded  = true;
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (Exception e) {}
                Platform.runLater(() -> app.showGameOver("YOU WON!"));
            }).start();
        }
    }
}
