package application;

import CardGame.*;
import GameLogic.GameLogic;
import UI.*;
import character.Operator;
import character.Enemy;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * Main battle screen that assembles all gameplay components.
 * <p>
 * Combines characters, card UI, HP bars, and animations into a single scene
 * and initialises the {@link GameLogic} system.
 * </p>
 */
public class Gameplay {
    private StackPane root;
    private MediaPlayer bgmPlayer;

    /**
     * Constructs the gameplay screen with the selected team.
     *
     * @param sceneManager The scene manager for audio and screen transitions.
     * @param team         List of selected character names.
     */
    public Gameplay(SceneAndSoundManager sceneManager, List<String> team) {
        root = new StackPane();
        Pane contentLayer = new Pane();

        // 1. Background
        Image bgImage = new Image(getClass().getResource("/background.png").toExternalForm());
        ImageView background = new ImageView(bgImage);
        background.setFitWidth(1280); background.setFitHeight(720);

        // 2. Enemy (Boss) — HP scales with team size
        Enemy enemy = new Enemy(2500 * team.size(), 2500 * team.size(), 45, 40);
        EnemyModel eModel = new EnemyModel(enemy);
        CharacterHpBar enemyHpBar = new CharacterHpBar(enemy);
        eModel.setPosition(100, 380);
        enemyHpBar.setPosition(90, 350);

        // 3. Player characters and their animations
        List<Operator> players = new ArrayList<>();
        List<XAnimate> animates = new ArrayList<>();
        List<CharacterHpBar> hpBars = new ArrayList<>();
        List<StandAnimate> stands = new ArrayList<>();

        double startX = 610;
        double spacing = 160;

        for (int i = 0; i < team.size(); i++) {
            String opName = team.get(i);
            Operator operator;
            XAnimate animate;

            // Factory: create the correct operator and animation subclass
            if (opName.equals("King Noctis")) {
                operator = new Operator(100, 100, 200, 5);
                animate = new NoctisAnimate();
                animate.setFitWidth(205);
            } else if (opName.equals("Kujo Jotaro")) {
                operator = new Operator(200, 200, 100, 15);
                animate = new JotaroAnimate();
                animate.setFitWidth(120);

                // Create Stand and link it to Jotaro
                StandAnimate stand = new StandAnimate();
                stand.setPosition(startX + (i * spacing) + 83, 270);
                ((JotaroAnimate) animate).setStand(stand);
                stands.add(stand);
            } else {
                operator = new Operator(150, 150, 150, 10);
                animate = new XAnimate();
                animate.setFitWidth(200);
            }
            animate.setPreserveRatio(true);

            // Equip cards
            operator.setAll(new CardAtk(10, 0, operator), new CardDf(0, 20, operator), new CardUlt(50, 0, operator));
            operator.setTarget(enemy);

            players.add(operator);
            animate.setPosition(startX + (i * spacing), 300);
            animates.add(animate);

            CharacterHpBar hpBar = new CharacterHpBar(operator);
            hpBar.setScaleX(0.7); hpBar.setScaleY(0.7);
            hpBar.setPosition(startX + (i * spacing) - 10, 240);
            hpBars.add(hpBar);
        }

        // 4. Card UI elements
        CardUI atkCardUI = new CardUI(null, "/skillcard1.png"); atkCardUI.setPosition(410, 500);
        CardUI guardCardUI = new CardUI(null, "/skillcard2.png"); guardCardUI.setPosition(570, 500);
        CardUI ultCardUI = new CardUI(null, "/skillcard3.png"); ultCardUI.setPosition(730, 500);

        TurnIndicator turnIndicator = new TurnIndicator();
        turnIndicator.setPosition(490, 50);

        // 5. Pause menu overlay
        StackPane pauseOverlay = createPauseMenu(sceneManager);

        // 6. Initialise game logic with all components
        GameLogic.init(team, players, enemy, atkCardUI, guardCardUI, ultCardUI, hpBars, enemyHpBar, animates, eModel, turnIndicator, sceneManager);

        // 7. Add all nodes to the scene
        contentLayer.getChildren().add(background);
        for (StandAnimate s : stands) contentLayer.getChildren().add(s);
        contentLayer.getChildren().addAll(eModel, enemyHpBar, atkCardUI, guardCardUI, ultCardUI, turnIndicator);
        for (int i = 0; i < players.size(); i++) {
            contentLayer.getChildren().addAll(animates.get(i), hpBars.get(i));
        }

        // Pause button (top-right corner)
        Button pauseBtn = new Button("<<PAUSE>>");
        pauseBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #2c3e50; -fx-text-fill: white; -fx-border-color: white;");
        pauseBtn.setLayoutX(1150); pauseBtn.setLayoutY(20);
        pauseBtn.setOnAction(ev -> pauseOverlay.setVisible(true));
        contentLayer.getChildren().add(pauseBtn);

        root.getChildren().addAll(contentLayer, pauseOverlay);

        // Start battle BGM
        sceneManager.playBGM("/sound/game_bgm.wav");

        // Stop BGM when this scene is removed from the hierarchy
        root.parentProperty().addListener((obs, o, n) -> {
            if (n == null && bgmPlayer != null) bgmPlayer.stop();
        });
    }

    /**
     * Creates the pause menu overlay shown when the player pauses the game.
     *
     * @param sm The scene manager used for navigation actions.
     * @return A {@link StackPane} overlay containing the pause menu.
     */
    private StackPane createPauseMenu(SceneAndSoundManager sm) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
        overlay.setVisible(false);

        VBox box = new VBox(25);
        box.setAlignment(Pos.CENTER);

        Text title = new Text("GAME PAUSED");
        title.setStyle("-fx-font-size: 60px; -fx-fill: white; -fx-font-weight: bold;");

        Button cont = sm.createStyledButton("CONTINUE");
        cont.setOnAction(e -> overlay.setVisible(false));

        Button exit = sm.createStyledButton("BACK TO MAIN MENU");
        exit.setOnAction(e -> sm.fadeOutAndSwitch(root, sm::showMainMenu));

        box.getChildren().addAll(title, cont, exit);
        overlay.getChildren().add(box);
        return overlay;
    }

    /**
     * Returns the root node of the gameplay screen.
     * @return The {@link StackPane} root of the battle scene.
     */
    public StackPane getRoot() { return root; }
}
