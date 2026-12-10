package application;

import CardGame.*;
import GameLogic.GameLogic;
import UI.*;
import character.Operator;
import character.Enemy;
import character.CombatProfile;
import character.GameRules;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Text;
import javafx.event.EventHandler;
import java.util.ArrayList;
import java.util.List;

/**
 * Main battle screen that assembles all gameplay components.
 * <p>
 * Combines characters, card UI, HP bars, and animations into a single scene
 * and initialises the {@link GameLogic} system.
 * </p>
 *
 * @author Purin Sukawas
 * @version 1.1
 */
public class Gameplay {
    /** Where every hero's feet stand. */
    private static final double GROUND_Y = 495;
    /** Visible height of every hero, so none looks bigger than the others. */
    private static final double HERO_HEIGHT = 185;
    /** The squad is centred on this x, so one, two or three heroes all look placed on purpose. The first picked stands closest to the boss. */
    private static final double FORMATION_CENTRE = 870;
    /** Distance between neighbouring heroes: wide enough for a full-size health bar over each and for Jotaro's Stand to guard in front of him. */
    private static final double SPACING = 190;
    private static final double HP_BAR_SCALE = 0.8;

    private StackPane root;
    private MediaPlayer bgmPlayer;
    private StackPane pauseOverlay;
    private VBox pauseBox;
    private VBox confirmBox;
    private SceneAndSoundManager sceneManager;

    /**
     * Constructs the gameplay screen with the selected team.
     *
     * @param sceneManager The scene manager for audio and screen transitions.
     * @param team         List of selected character names.
     */
    public Gameplay(SceneAndSoundManager sceneManager, List<String> team) {
        this.sceneManager = sceneManager;
        Director.stopAll(); // nothing from a previous battle may keep running
        Pane fxLayer = new Pane();
        fxLayer.setMouseTransparent(true);
        Fx.setLayer(fxLayer);

        root = new StackPane();
        Pane contentLayer = new Pane();

        Pane background = Theme.arenaBackground();

        // Boss scales with team size: 2500 HP per operator
        Enemy enemy = new Enemy(2500 * team.size(), 2500 * team.size(), 45, 40);
        EnemyModel eModel = new EnemyModel(enemy);
        CharacterHpBar enemyHpBar = new CharacterHpBar(enemy);
        enemyHpBar.setLabel("BOSS", Theme.ENEMY);
        enemyHpBar.setPosition(eModel.getHitX() - 100, eModel.getTopY() - 46);

        List<Operator> players = new ArrayList<>();
        List<XAnimate> animates = new ArrayList<>();
        List<CharacterHpBar> hpBars = new ArrayList<>();
        List<StandAnimate> stands = new ArrayList<>();
        List<javafx.scene.Node> shadows = new ArrayList<>();
        shadows.add(Fx.shadow(eModel.getHitX(), eModel.getFootY(), 130));

        for (int i = 0; i < team.size(); i++) {
            String opName = team.get(i);
            Operator operator;
            XAnimate animate;

            // Factory: create the correct operator and animation subclass
            if (opName.equals("King Noctis")) {
                operator = newOperator(opName);
                animate = new NoctisAnimate();
            } else if (opName.equals("Kujo Jotaro")) {
                operator = newOperator(opName);
                animate = new JotaroAnimate();

                // Create Stand and link it to Jotaro
                StandAnimate stand = new StandAnimate();
                ((JotaroAnimate) animate).setStand(stand);
                stands.add(stand);
            } else {
                operator = newOperator(opName);
                animate = new XAnimate();
            }

            // Equip cards
            CombatProfile.apply(opName, operator); // crit and dodge chances by character
            operator.setAll(new CardAtk(GameRules.ATTACK_CARD_POWER, 0, operator), new CardDf(0, GameRules.GUARD_DEF_BONUS, operator), new CardUlt(GameRules.X_ULT_BOOST, 0, operator));
            operator.setTarget(enemy);

            players.add(operator);
            double footX = FORMATION_CENTRE + (i - (team.size() - 1) / 2.0) * SPACING;
            animate.fitBodyHeight(HERO_HEIGHT);
            animate.place(footX, GROUND_Y);
            animates.add(animate);
            shadows.add(Fx.shadow(footX, GROUND_Y, 58));

            CharacterHpBar hpBar = new CharacterHpBar(operator);
            hpBar.setLabel(opName.toUpperCase(), Theme.ALLY);
            hpBar.setScaleX(HP_BAR_SCALE); hpBar.setScaleY(HP_BAR_SCALE);
            hpBar.setPosition(footX - 105, 240); // the frame (230 px wide, starts 10 px left of the track) is centred over the hero's feet
            hpBars.add(hpBar);
        }

        CardUI atkCardUI = new CardUI(null, "/skillcard1.png"); atkCardUI.setPosition(410, 500);
        CardUI guardCardUI = new CardUI(null, "/skillcard2.png"); guardCardUI.setPosition(570, 500);
        CardUI ultCardUI = new CardUI(null, "/skillcard3.png"); ultCardUI.setPosition(730, 500);

        TurnIndicator turnIndicator = new TurnIndicator();
        turnIndicator.setPosition(490, 50);

        pauseOverlay = createPauseMenu();

        // Initialise game logic
        GameLogic.init(team, players, enemy, atkCardUI, guardCardUI, ultCardUI, hpBars, enemyHpBar, animates, eModel, turnIndicator, sceneManager);

        // Layer order: back to front
        contentLayer.getChildren().add(background);
        contentLayer.getChildren().addAll(shadows);
        contentLayer.getChildren().addAll(eModel, enemyHpBar, atkCardUI, guardCardUI, ultCardUI, turnIndicator);
        // stands come after the boss so they punch in front of it, and before the heroes so they stay behind their master
        for (StandAnimate s : stands) contentLayer.getChildren().add(s);
        for (int i = 0; i < players.size(); i++) {
            contentLayer.getChildren().addAll(animates.get(i), hpBars.get(i));
        }

        Button pauseBtn = Theme.smallButton("PAUSE  (Esc)");
        pauseBtn.setLayoutX(1110); pauseBtn.setLayoutY(20);
        pauseBtn.setOnAction(ev -> pause());
        contentLayer.getChildren().add(pauseBtn);
        contentLayer.getChildren().add(fxLayer);

        root.getChildren().addAll(contentLayer, pauseOverlay);

        sceneManager.playBGM("/sound/game_bgm.mp3");

        EventHandler<KeyEvent> escapeKey = ev -> {
            if (ev.getCode() != KeyCode.ESCAPE) return;
            List<javafx.scene.Node> screens = sceneManager.getMainRoot().getChildren();
            if (screens.isEmpty() || screens.get(screens.size() - 1) != root) return; // a cutscene or the end screen is on top
            if (pauseOverlay.isVisible()) resume(); else pause();
            ev.consume();
        };
        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, escapeKey);
            if (newScene != null) newScene.addEventFilter(KeyEvent.KEY_PRESSED, escapeKey);
        });

        root.parentProperty().addListener((obs, o, n) -> {
            if (n == null && bgmPlayer != null) bgmPlayer.stop();
            if (n == null) Director.stopAll();
        });
    }

    /** An operator with its starting numbers from the one shared table. */
    private static Operator newOperator(String operatorName) {
        GameRules.Stats s = GameRules.baseStats(operatorName);
        return new Operator(s.hp(), s.hp(), s.strength(), s.defence());
    }

    private void pause() {
        if (SceneAndSoundManager.isLeaving(root)) return;
        Director.pauseAll();
        showPauseChoices();
        pauseOverlay.setVisible(true);
    }

    private void resume() {
        if (SceneAndSoundManager.isLeaving(root)) return; // Esc during the fade must not restart the fight
        pauseOverlay.setVisible(false);
        Director.resumeAll();
    }

    private void showPauseChoices() {
        confirmBox.setVisible(false);
        pauseBox.setVisible(true);
    }

    private StackPane createPauseMenu() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, " + UI.Theme.SCRIM_OVERLAY + ");");
        overlay.setVisible(false);

        pauseBox = new VBox(25);
        pauseBox.setAlignment(Pos.CENTER);

        Text title = Theme.text("GAME PAUSED", 60, Theme.GOLD);
        Button cont = Theme.button("CONTINUE");
        cont.setOnAction(e -> resume());
        Button how = Theme.button("HOW TO PLAY");
        how.setOnAction(e -> sceneManager.showHowToPlayScreen(() -> {}));
        Button settings = Theme.button("SETTINGS");
        settings.setOnAction(e -> sceneManager.showSettingsScreen(() -> {}));
        Button exit = Theme.button("BACK TO MAIN MENU");
        exit.setOnAction(e -> {
            pauseBox.setVisible(false);
            confirmBox.setVisible(true);
        });
        pauseBox.getChildren().addAll(title, cont, how, settings, exit);

        confirmBox = new VBox(25);
        confirmBox.setAlignment(Pos.CENTER);
        confirmBox.setVisible(false);
        Text question = Theme.text("Leave this battle?", 48, Theme.TEXT);
        Text warning = Theme.text("Your progress in this fight will be lost.", 22, Theme.TEXT_DIM);
        Button stay = Theme.button("KEEP PLAYING");
        stay.setOnAction(e -> showPauseChoices());
        Button leave = Theme.button("YES, LEAVE");
        leave.setOnAction(e -> sceneManager.fadeOutAndSwitch(root, sceneManager::showMainMenu));
        confirmBox.getChildren().addAll(question, warning, stay, leave);

        overlay.getChildren().addAll(pauseBox, confirmBox);
        return overlay;
    }

    /** @return the root node of the battle screen */
    public StackPane getRoot() { return root; }
}
