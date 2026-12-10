package GameLogic;

import CardGame.CardAtk;
import CardGame.CardDf;
import CardGame.CardUlt;
import UI.*;
import application.SceneAndSoundManager;
import character.Enemy;
import character.GameRules;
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
    /** The boss's armour when the battle began, to show when an ultimate has lowered it. */
    private static int bossBaseDefence;
    /** A message that replaces the usual hint until the player does something else. */
    private static String hintOverride;
    /** The card the pointer is over, so its explanation can be shown while the player decides. */
    private static CardUI hoveredCard;
    /** Heroes whose full ultimate has already been pointed out with the card pop. */
    private static final java.util.Set<Operator> announcedUlt = new java.util.HashSet<>();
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
    private static EnemyModel enemyModel;
    private static final double GAME_OVER_DELAY_MS = 1500;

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
        GameLogic.bossBaseDefence  = enemy.getDefence();
        GameLogic.playerHpBars     = playerHpBars;
        GameLogic.characterHpBar2  = characterHpBar2;
        GameLogic.playerAnimates   = playerAnimates;
        GameLogic.turnIndicator    = turnIndicator;
        GameLogic.app              = app;
        GameLogic.enemyModel       = enemyModel;

        GameLogic.atkCardUI   = atkCardUI;
        GameLogic.guardCardUI = guardCardUI;
        GameLogic.ultCardUI   = ultCardUI;

        currentAlivePlayers = players.size();
        isEnemyDead         = false;
        announcedUlt.clear();

        // Reset state for a fresh battle
        isGameEnded    = false;
        isProcessing   = false;
        hoveredCard    = null;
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
    // Each action below runs its original logic, then the HUD is refreshed from the new state.
    private static void startPlayerTurn() {
        hintOverride = null;
        startPlayerTurnCore();
        refreshHud();
    }

    private static void selectCharacter(int index, CardUI atk, CardUI guard, CardUI ult) {
        hintOverride = null;
        selectCharacterCore(index, atk, guard, ult);
        refreshHud();
    }

    private static void handleCardClick(CardUI cardUI) {
        hintOverride = null;
        handleCardClickCore(cardUI);
        refreshHud();
    }

    private static void attackEnemy() {
        hintOverride = null;
        attackEnemyCore();
        refreshHud();
    }

    private static void finishSingleAction() {
        hintOverride = null;
        finishSingleActionCore();
        showStatuses(); // also when this was the last action and the boss is up next
        refreshHud();
    }

    private static void announce(String text, javafx.scene.paint.Color color) {
        if (Fx.layer() != null) Fx.banner(Fx.layer(), text, color);
    }

    /** Writes who is guarding and what is hurting the boss under the health bars, so the rules can be seen. */
    static void showStatuses() {
        if (players == null || enemy == null) return;
        for (int i = 0; i < players.size(); i++) {
            Operator op = players.get(i);
            boolean alive = op.getHp() > 0;
            int boost = op.getStrength() - GameRules.baseStats(teamNames.get(i)).strength();
            playerHpBars.get(i).statusIcons().showHero(op.isGuard() && alive, op.getDfCard().getDefence(), alive ? boost : 0);
        }
        showBossStatus();
    }

    static void showBossStatus() {
        if (enemy == null || characterHpBar2 == null) return;
        characterHpBar2.statusIcons().showBoss(enemy.getDefence(), bossBaseDefence, enemy.getBleedTurns());
    }

    /** The boss falls at the blow that kills it, not when the whole animation has ended. */
    static void bossFell() {
        if (isEnemyDead || enemyModel == null || app == null) return;
        isEnemyDead = true;
        app.playDeathSound();
        enemyModel.die(null);
    }

    /** The same for a hero, at the moment the strike lands. */
    static void heroFell() {
        if (app == null || currentAlivePlayers <= 0) return;
        currentAlivePlayers--;
        app.playDeathSound();
    }

    /** Brings the action markers, hint line, card looks and boss glow in line with the current state. */
    private static void refreshHud() {
        if (turnIndicator == null || enemyModel == null) return;
        boolean playerPhase = currentState != ActionState.ENEMY_TURN && currentState != ActionState.GAME_OVER;
        turnIndicator.setActions(playerPhase ? actionsLeft : 0);

        String hint = "";
        if (!isProcessing) {
            // (a pending override is shown instead of the usual line)
            if (currentState == ActionState.PLAYER_SELECT_CHARACTER) hint = "Select an operator";
            else if (currentState == ActionState.PLAYER_SELECT_CARD) hint = "Choose a card";
            else if (currentState == ActionState.PLAYER_SELECT_TARGET) hint = "Click the boss to attack";
        }
        String explanation = hoveredCard != null && !isProcessing ? describeCard(hoveredCard) : "";
        turnIndicator.setHint(hintOverride != null && !isProcessing ? hintOverride : !explanation.isEmpty() ? explanation : hint);
        // mid-action the rules are already ahead of the picture: the hit itself updates the symbols then
        if (!isProcessing && currentState != ActionState.ENEMY_TURN) showStatuses();
        enemyModel.setTargetable(!isProcessing && currentState == ActionState.PLAYER_SELECT_TARGET);

        boolean canChoose = !isProcessing && activePlayer != null
                && (currentState == ActionState.PLAYER_SELECT_CARD || currentState == ActionState.PLAYER_SELECT_TARGET);
        boolean ultReady = canChoose && activePlayer.getUltOrbs() == GameRules.ORBS_FOR_ULTIMATE;
        atkCardUI.setAvailable(canChoose);
        guardCardUI.setAvailable(canChoose);
        ultCardUI.setAvailable(ultReady);
        ultCardUI.setReady(ultReady);
        for (Operator op : players) {
            if (op.getUltOrbs() < GameRules.ORBS_FOR_ULTIMATE) announcedUlt.remove(op);
        }
        if (ultReady && !announcedUlt.contains(activePlayer) && ultCardUI.popReady()) announcedUlt.add(activePlayer);
        atkCardUI.setChosen(!isProcessing && currentState == ActionState.PLAYER_SELECT_TARGET && selectedCardUI == atkCardUI);
    }

    /** What a card would do for the chosen operator right now, from the live numbers. */
    private static String describeCard(CardUI card) {
        if (activePlayer == null) return "Select an operator to see what this card does";
        int orbs = activePlayer.getUltOrbs();
        if (card == atkCardUI) {
            int damage = Math.max(0, activePlayer.getAtkCard().getStrength() + activePlayer.getStrength() - enemy.getDefence());
            int crit = (int) Math.round(activePlayer.getCritChance() * 100);
            return "Attack: " + damage + " damage, " + crit + "% chance of x" + CardAtk.CRIT_MULTIPLIER + orbGain(orbs);
        }
        if (card == guardCardUI) {
            int bonus = activePlayer.getDfCard().getDefence();
            return activePlayer.isGuard()
                    ? "Guard: already up (+" + bonus + " DEF until the boss hits you)" + orbGain(orbs)
                    : "Guard: +" + bonus + " DEF until the boss hits you" + orbGain(orbs);
        }
        String name = teamNames.get(players.indexOf(activePlayer));
        return "Ultimate: " + GameRules.ultimateSummary(name) + " (needs " + GameRules.ORBS_FOR_ULTIMATE + " orbs, you have " + orbs + ")";
    }

    /** ", +1 orb", or a note that the orbs are already full (the count stops at the cap, so promising +1 would be wrong). */
    private static String orbGain(int orbs) {
        return orbs >= GameRules.ORBS_FOR_ULTIMATE ? ", orbs already full" : ", +1 orb";
    }

    private static void startPlayerTurnCore() {
        if (currentState == ActionState.GAME_OVER) return;

        actionsLeft  = GameRules.ACTIONS_PER_TURN;
        turnIndicator.updateTurn(0);
        announce("YOUR TURN", Theme.GOLD);
        atkCardUI.dealIn(0);
        guardCardUI.dealIn(60);
        ultCardUI.dealIn(120);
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
    private static void selectCharacterCore(int index, CardUI atk, CardUI guard, CardUI ult) {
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
        for (CardUI ui : new CardUI[]{atkUI, guardUI, ultUI}) {
            ui.setHoverListener(inside -> {
                hoveredCard = inside ? ui : (hoveredCard == ui ? null : hoveredCard);
                refreshHud();
            });
        }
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
    private static void handleCardClickCore(CardUI cardUI) {
        if (currentState == ActionState.PLAYER_SELECT_TARGET && !isProcessing) {
            // the player changed their mind: go back to choosing a card
            currentState = ActionState.PLAYER_SELECT_CARD;
            selectedCardUI = null;
        }
        if (currentState != ActionState.PLAYER_SELECT_CARD || isProcessing) return;

        var logicalCard = cardUI.getLogicalCard();

        if (logicalCard instanceof CardAtk) {
            selectedCardUI = cardUI;
            currentState = ActionState.PLAYER_SELECT_TARGET; // wait for target click

        } else if (logicalCard instanceof CardDf) {
            isProcessing = true;
            cardUI.playUsed();
            activePlayer.guard();
            activeHpBar.updateOrbs(activePlayer.getUltOrbs());
            activeAnimate.guard(GameLogic::finishSingleAction);

        } else if (logicalCard instanceof CardUlt) {
            if (activePlayer.getUltOrbs() == GameRules.ORBS_FOR_ULTIMATE) {
                isProcessing = true;
                cardUI.playUsed();
                String opName = teamNames.get(players.indexOf(activePlayer));
                // Play cutscene before applying the skill
                app.playUltimateCutscene(opName, () -> {
                    SkillManager.castUltimate(opName, activePlayer, enemy, activeHpBar, characterHpBar2,
                            activeAnimate, enemyModel, GameLogic::finishSingleAction);
                    activePlayer.setUltOrbs(0);
                    activeHpBar.updateOrbs(0);
                });
            } else {
                cardUI.refuse();
                System.out.println("Not enough Ult Orbs!");
                hintOverride = "Ultimate needs " + GameRules.ORBS_FOR_ULTIMATE + " orbs (you have " + activePlayer.getUltOrbs() + ")";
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
    private static void attackEnemyCore() {
        if (currentState == ActionState.PLAYER_SELECT_TARGET && selectedCardUI != null && !isProcessing) {
            if (selectedCardUI.getLogicalCard() instanceof CardAtk) {
                isProcessing = true;
                selectedCardUI.playUsed();
                int enemyHpBefore = enemy.getHp();
                activePlayer.attack();
                boolean critical = ((CardAtk) activePlayer.getAtkCard()).wasCritical();
                activeHpBar.updateOrbs(activePlayer.getUltOrbs());
                SkillManager.castAttack(enemy, enemyHpBefore, characterHpBar2, activeAnimate, enemyModel, critical,
                        GameLogic::finishSingleAction);
            }
        }
    }

    /**
     * Finalises one action, decrements the remaining action count, and either
     * continues the player's turn or hands control to the enemy.
     */
    private static void finishSingleActionCore() {
        selectedCardUI = null;
        checkEndGame();

        if (currentState != ActionState.GAME_OVER) {
            actionsLeft--;
            if (actionsLeft <= 0) {
                // No actions remaining — start the enemy's turn
                currentState = ActionState.ENEMY_TURN;
                turnIndicator.updateTurn(1);
                announce("ENEMY TURN", Theme.ENEMY);
                atkCardUI.sink();
                guardCardUI.sink();
                ultCardUI.sink();

                EnemyAI.executeEnemyTurn(enemy, characterHpBar2, enemyModel, players, playerHpBars, playerAnimates, () -> {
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
                playerAnimates.get(i).defeat(); // fall grey and faint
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
            Director.after(GAME_OVER_DELAY_MS, () -> app.showGameOver("YOU LOSE!"));
        }
        // Win condition: enemy defeated
        else if (enemy.getHp() <= 0 && currentState != ActionState.GAME_OVER) {
            currentState = ActionState.GAME_OVER;
            isGameEnded  = true;
            enemyModel.die(null);
            Director.after(GAME_OVER_DELAY_MS, () -> app.showGameOver("YOU WON!"));
        }
    }
}
