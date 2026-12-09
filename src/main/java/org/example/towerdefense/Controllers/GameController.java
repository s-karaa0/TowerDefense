package org.example.towerdefense.Controllers;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.Group;
import javafx.scene.shape.Ellipse;
import javafx.scene.transform.Scale;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.*;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import org.example.towerdefense.*;
import org.example.towerdefense.Path.BuildSpots;
import org.example.towerdefense.Path.GamePath;
import org.example.towerdefense.Path.PathFactory;
import org.example.towerdefense.Tower.Projectile;
import org.example.towerdefense.Tower.Tower;
import org.example.towerdefense.Wave.Enemy;
import org.example.towerdefense.Wave.Wave;
import org.example.towerdefense.Wave.WaveLoader;
import org.example.towerdefense.Wave.WaveManager;

import static org.example.towerdefense.Tower.Tower.loadTowerOptions;


public class GameController {
    private final AnchorPane root = new AnchorPane();
    private final Group gameWorld = new Group();
    private final Scale worldScale = new Scale(1, 1, 0, 0);
    private final Map<Integer, Image> stainImages = new HashMap<>();

    // Bildbereich rechts neben dem Spielfeld (Bild später setzen!!)
    private final ImageView sideImageView = new ImageView();

    private static final String[] SHOP_TOWERS = {"Tower1", "Tower2", "Tower3", "Tower4"};
    private static final int[] SHOP_COSTS = {100, 150, 200, 300};
    private static final double SNAP_DISTANCE = 100; // in Spielfeld-Einheiten (1000 x 800)
    private final VBox shopBox = new VBox();
    private final List<ImageView> shopTiles = new ArrayList<>();
    private final Rectangle dragHighlight = new Rectangle(64, 64);
    private ImageView dragGhost;
    private GameApplication gameApp;
    private Game game;
    public Gameloop loop;
    private WaveManager waveManager;
    private boolean guiSetup = false;
    private boolean endOfGame = false;
    private boolean conclusion; // true = won | false = lost

    private static GameController gameController;

    //**************
    private HashSet<Enemy> enemyHashSet = new HashSet<>();
    //**************

    // FX:
    private ImageView backgroundimageView = new ImageView();
    private final Image buildSpotImg =
            new Image(getClass().getResourceAsStream("/images/buildspot_small.png"));

    private final Image tower1Img =
            new Image(getClass().getResourceAsStream("/images/towers/turm-lev1_small.png"));

    private final Image tower2Img =
            new Image(getClass().getResourceAsStream("/images/towers/turm-lev2_small.png"));

    private final Image tower3Img =
            new Image(getClass().getResourceAsStream("/images/towers/turm-lev3_small.png"));

    private final Image tower4Img =
            new Image(getClass().getResourceAsStream("/images/towers/turm-lev4_small.png"));

    private final Image projectileTower1Img =
            new Image(getClass().getResourceAsStream("/images/projectiles/projectile-tower1.png"));

    private final Image projectileTower2Img =
            new Image(getClass().getResourceAsStream("/images/projectiles/projectile-tower2.png"));

    private final Image projectileTower3Img =
            new Image(getClass().getResourceAsStream("/images/projectiles/projectile-tower3.png"));

    private final Image projectileTower4Img =
            new Image(getClass().getResourceAsStream("/images/projectiles/projectile4.png"));


    private final ContextMenu buildMenu = new ContextMenu();
    private final ContextMenu aimMenu = new ContextMenu();
    private final HBox upgradeHBox = new HBox();
    private final ChoiceBox<String> towerChoice = new ChoiceBox<>();
    private final ChoiceBox<String> aimChoice = new ChoiceBox<>();
    private final Map<Point2D, Tower> towerMap = new HashMap<>();
    private Point2D selectedSpot;
    private Tower selectedTower;

    private final Button stopButton = new Button("⚙ Settings");
    private final Button normalSpeedButton = new Button("1x");
    private final Button doubleSpeedButton = new Button("2x");
    private final Button quadroupleSpeedButton = new Button("4x");
    private final Button nextWaveButton = new Button("Nächste Welle");
    // bridge for the second level (2)
    private final Rectangle bridge = new Rectangle();
    private final Label hp = new Label();
    private Boolean next = false;
    private final ImageView healthHeart =
            new ImageView(new Image(getClass().getResourceAsStream("/images/hud/bright-red-pixel-heart-design-png.png")));
    private final HBox healthDisplay = new HBox(8);
    private final Label money = new Label();
    private final ImageView coinIcon =
            new ImageView(new Image(getClass().getResourceAsStream("/images/hud/coins.png")));
    private final HBox moneyDisplay = new HBox(8);
    private final HBox resourceBar = new HBox(18);
    private final HBox hBox = new HBox(6);
    private static String difficulty;
    private List<Point2D> buildSpots;

    public Map<Point2D, Tower> getTowerMap() {
        return towerMap;
    }

    public HashSet<Point2D> getUsedSpots() {
        return usedSpots;
    }

    public void setUsedSpots(HashSet<Point2D> usedSpots) {
        this.usedSpots = usedSpots;
    }

    private HashSet<Point2D> usedSpots = new HashSet<>();
    private GamePath path;

    // show tower stats on hover
    private final VBox hoverStatsBox = new VBox(3); // Abstand 3px
    private final Label hoverDamageLabel = new Label();
    private final Label hoverSpeedLabel = new Label();

    public Map<Point2D, ImageView> getSpotImageMap() {
        return spotImageMap;
    }

    public void setSpotImageMap(Map<Point2D, ImageView> spotImageMap) {
        this.spotImageMap = spotImageMap;
    }

    public Map<Point2D, Rectangle> getSpotMap() {
        return spotMap;
    }

    public void setSpotMap(Map<Point2D, Rectangle> spotMap) {
        this.spotMap = spotMap;
    }

    private Map<Point2D, Rectangle> spotMap = new HashMap<>();
    private Map<Point2D, ImageView> spotImageMap = new HashMap<>();

    private Image sideImage;

    public void setApplication(GameApplication gameApp) {
        this.gameApp = gameApp;
    }


    public GameController(String difficulty) {
        loadStainImages();
        gameController = this;
        root.getStylesheets().add(getClass().getResource("/style/style.css").toExternalForm());

        GameController.difficulty = difficulty;
        // Alle Elemente des eigentlichen Spielfeldes werden gemeinsam skaliert.
        gameWorld.getTransforms().add(worldScale);
        gameWorld.getChildren().add(backgroundimageView);

        // Die Basisgroesse der Map ist 1000 x 800.
        root.heightProperty().addListener((obs, oldHeight, newHeight) -> updateWorldAndSideImage());
        root.widthProperty().addListener((obs, oldWidth, newWidth) -> updateWorldAndSideImage());

        sideImageView.setPreserveRatio(false);
        sideImageView.setSmooth(true);
        sideImageView.setMouseTransparent(true);

        // Path
        path = PathFactory.createPath(difficulty);

        // Spots where you can place Buildings
        buildSpots = BuildSpots.createBuildSpots(difficulty);
        towerChoice.setItems(FXCollections.observableArrayList(loadTowerOptions()));

        aimChoice.setItems(FXCollections.observableArrayList("erster", "letzter", "staerkster", "schnellster"));
        CustomMenuItem aimItem = new CustomMenuItem(aimChoice);
        aimItem.setHideOnClick(false);

        CustomMenuItem towerItem = new CustomMenuItem(towerChoice);
        towerItem.setHideOnClick(false);

        String noBlue = "-fx-background-color: transparent;"
                + " -fx-padding: 0;"
                + "-fx-focus-color: transparent;"
                + " -fx-faint-focus-color: transparent;"
                + "-fx-selection-bar: transparent;"
                + " -fx-accent: transparent;";

        buildMenu.setStyle(noBlue);
        aimMenu.setStyle(noBlue);
        towerItem.setStyle(noBlue);
        aimItem.setStyle(noBlue);

        towerChoice.setPrefWidth(150);
        towerChoice.setMinWidth(150);
        aimChoice.setPrefWidth(150);
        aimChoice.setMinWidth(150);

        buildMenu.getItems().add(towerItem);
        aimMenu.getItems().add(aimItem);

        // init stat vbox
        hoverStatsBox.setId("hover-stats-box");
        hoverStatsBox.getChildren().addAll(hoverDamageLabel, hoverSpeedLabel);
        hoverStatsBox.setMouseTransparent(true);
        hoverStatsBox.setVisible(false);
        root.getChildren().add(hoverStatsBox);

        towerChoice.setOnAction(e -> {
            String value = towerChoice.getValue();
            if (value == null || selectedSpot == null) return;
            String selected = value.split(" ")[0];
            String match = value.replaceAll(".*\\((\\d+)\\).*", "$1");
            int cost = Integer.parseInt(match);
            boolean built = buildTower(cost, selected);

            if (built) {
                if (spotMap.get(selectedSpot) != null) spotMap.get(selectedSpot).setOpacity(0);
                if (spotImageMap.get(selectedSpot) != null) spotImageMap.get(selectedSpot).setOpacity(0);
            }

            Platform.runLater(() -> {
                buildMenu.hide();
                towerChoice.getSelectionModel().clearSelection();
            });
        });

        aimChoice.setOnAction(e -> {
            if (selectedTower == null) return;

            String selected = aimChoice.getValue();

            System.out.println("aim clicked");
            if (selected == null) return;
            selectedTower.getAim(selected);
            System.out.println("Target: " + selected);

            Platform.runLater(() -> {
                aimMenu.hide();
                aimChoice.getSelectionModel().clearSelection();   // so the same choice works again
            });

        });

        // problems, problems, PROBLEMS EVERYWHERE.
        for (Point2D p : buildSpots) {

            Rectangle spot = new Rectangle(64, 64);
            spot.setFill(Color.BLACK);
            spot.setLayoutX(p.getX() - 32);
            spot.setLayoutY(p.getY() - 32);

            ImageView spotImage = new ImageView(buildSpotImg);
            spotImage.setFitWidth(64);
            spotImage.setFitHeight(64);
            spotImage.setLayoutX(p.getX() - 32);
            spotImage.setLayoutY(p.getY() - 32);
            spotImage.setMouseTransparent(true);

            spot.setUserData(p);

            spotMap.put(p, spot);
            spotImageMap.put(p, spotImage);

            // Add BOTH to the same parent
            gameWorld.getChildren().addAll(spot, spotImage);

            spotImage.toFront();

            spot.setOnMouseClicked(e -> {

                selectedSpot = (Point2D) spot.getUserData();
                Tower tower = towerMap.get(selectedSpot);

                if (e.getButton() == MouseButton.PRIMARY) {

                    if (tower == null) {
                        aimMenu.hide();
                        buildMenu.hide();
                        towerChoice.hide();
                        towerChoice.setVisible(true);
                        buildMenu.show(spot, e.getScreenX(), e.getScreenY());
                    } else {
                        selectedTower = tower;
                        upgradeHboxToMousePosition(
                                e.getSceneX(),
                                e.getSceneY(),
                                selectedTower
                        );
                    }

                } else if (e.getButton() == MouseButton.SECONDARY) {

                    if (tower != null) {
                        selectedTower = tower;
                        buildMenu.hide();
                        aimMenu.hide();
                        aimChoice.hide();
                        aimMenu.show(spot, e.getScreenX(), e.getScreenY());
                    }
                }
            });

            spot.setOnMouseEntered(e -> {
                Tower tower = towerMap.get((Point2D) spot.getUserData());

                if (tower != null) {
                    tower.getRangeCircle().setVisible(true);

                    // !!! show tower stats
                    hoverDamageLabel.setText("Damage: " + tower.getDamage());
                    hoverSpeedLabel.setText("Speed: " + String.format("%.2f", tower.getCooldown()));
                    // show at mouse pos
                    hoverStatsBox.setLayoutX(e.getSceneX());
                    hoverStatsBox.setLayoutY(e.getSceneY());
                    // move in front of the tower image
                    hoverStatsBox.toFront();
                    hoverStatsBox.setVisible(true);

                }
                spot.setOnMouseExited(c -> {
                    if (tower != null) {
                        tower.getRangeCircle().setVisible(false);
                        hoverStatsBox.setVisible(false);
                    }
                });
            });

        }

        // Game
        game = new Game(path);
        game.setOnProjectileSpawned(p -> gameWorld.getChildren().add(p.getView()));
        game.setOnProjectileRemoved(p -> gameWorld.getChildren().remove(p.getView()));

        createShop();


        sideImageView.setSmooth(false);
        sideImageView.setPreserveRatio(false);

        root.widthProperty().addListener((obs, oldVal, newVal) -> updateSideImage());
        root.heightProperty().addListener((obs, oldVal, newVal) -> updateSideImage());

        // XML
        List<Wave> waves = WaveLoader.loadWaves();
        System.out.println("load waves: " + waves.size());

        // Wave manager
        waveManager = new WaveManager(game, waves);
        waveManager.startNextWave();

        // -------------------------------------------------
        // FXML \ Buttons \ onClicks
        stopButton.setOnAction(e -> {
            loop.pause();
            System.out.println("speed: " + loop.getSpeed());
            try {

                gameApp.switchScene("/settings-view.fxml", "settings");
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        nextWaveButton.setOnAction(e -> {
            waveManager.triggerNextWave();
        });

        // speedButtons to change GameLoop-Speed
        normalSpeedButton.setOnAction(e -> {
            loop.setSpeed(1);
        });
        doubleSpeedButton.setOnAction(e -> {
            loop.setSpeed(2);
        });
        quadroupleSpeedButton.setOnAction(e -> {
            loop.setSpeed(4);
        });
        root.setOnMouseClicked(e -> {
            if (e.getTarget() instanceof javafx.scene.shape.Rectangle) return;
            upgradeHBox.setVisible(false);
        });

        // --------------------------------------------------
        // Layout
        root.widthProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observableValue, Number number, Number t1) {
                System.out.println("size changed");
                guiSetup = false;
            }
        });

//        testing side image with a Picture
//        Image img = new Image(getClass().getResourceAsStream("/images/hud/coins.png"));
//        setSideImage(img);

        hBox.getChildren().addAll(stopButton, normalSpeedButton, doubleSpeedButton, quadroupleSpeedButton);
        nextWaveButton.getStyleClass().add("next-wave-button");
        hBox.getStyleClass().add("game-toolbar");
        stopButton.getStyleClass().add("settings-game-button");
        aimChoice.getStyleClass().add("tower-choice-box");
        towerChoice.getStyleClass().add("tower-choice-box");
        aimChoice.getStylesheets().add(getClass().getResource("/style/style.css").toExternalForm());
        towerChoice.getStylesheets().add(getClass().getResource("/style/style.css").toExternalForm());
        normalSpeedButton.getStyleClass().add("speed-button");
        doubleSpeedButton.getStyleClass().add("speed-button");
        quadroupleSpeedButton.getStyleClass().add("speed-button");
        resourceBar.getStyleClass().add("resource-bar");
        healthHeart.setFitWidth(28);
        healthHeart.setFitHeight(28);
        healthHeart.setPreserveRatio(true);
        healthDisplay.setAlignment(Pos.CENTER_LEFT);
        healthDisplay.getChildren().addAll(healthHeart, hp);
        coinIcon.setFitWidth(28);
        coinIcon.setFitHeight(28);
        coinIcon.setPreserveRatio(true);
        moneyDisplay.setAlignment(Pos.CENTER_LEFT);
        moneyDisplay.getChildren().addAll(coinIcon, money);
        resourceBar.setAlignment(Pos.CENTER_LEFT);
        resourceBar.getChildren().addAll(healthDisplay, moneyDisplay);
        AnchorPane.setLeftAnchor(resourceBar, 20.0);
        AnchorPane.setTopAnchor(resourceBar, 20.0);
        AnchorPane.setRightAnchor(hBox, 20.0);
        AnchorPane.setTopAnchor(hBox, 20.0);
        AnchorPane.setLeftAnchor(nextWaveButton, 30.0);
        AnchorPane.setBottomAnchor(nextWaveButton, 30.0);
        root.getChildren().addAll(gameWorld, sideImageView, shopBox);
        root.getChildren().add(resourceBar);
        root.getChildren().addAll(hBox, upgradeHBox);
        root.getChildren().add(nextWaveButton);
        // ----------------------------------------------------


        // Looop, very important
        loop = new Gameloop(game, waveManager) {
            @Override
            public void handle(long now) {
                super.handle(now);
                sync();
                updateGUI();
            }
        };
    }

    public static GameController getInstance() {
        if (gameController == null) {
            gameController = new GameController(difficulty);
            System.out.println(difficulty);
        }

        return gameController;
    }

    private void updateSideImage() {

        double scale = root.getHeight() / 800.0;

        double gameWidth = 1000 * scale;
        double availableWidth = root.getWidth() - gameWidth;
        double availableHeight = root.getHeight();

        if (availableWidth <= 0 || availableHeight <= 0) {
            sideImageView.setVisible(false);
            return;
        }

        Image scaledImage = resampleToFill(
                sideImage,
                availableWidth,
                availableHeight
        );

        sideImageView.setImage(scaledImage);

        sideImageView.setFitWidth(availableWidth);
        sideImageView.setFitHeight(availableHeight);

        sideImageView.setLayoutX(gameWidth);
        sideImageView.setLayoutY(0);

        sideImageView.setVisible(true);
    }

    public void updateGUI() {
        hp.setText(String.valueOf(game.getHp()));
        money.setText(String.valueOf(game.getMoney()));
        for (int i = 0; i < shopTiles.size(); i++) {
            shopTiles.get(i).setOpacity(game.getMoney() >= SHOP_COSTS[i] ? 1.0 : 0.5);
        }
        nextWaveButton.setVisible(next);

        if (!guiSetup) {
            double rootX = root.getLayoutBounds().getWidth();
            double rootY = root.getLayoutBounds().getHeight();

            double rootMaxX = root.getWidth();
            double rootMaxY = root.getHeight();

            System.out.println(rootX + " " + rootY);
            System.out.println(rootMaxX + " " + rootMaxY);

            hp.setFont(new Font("Arial", 20));
            hp.setTextAlignment(TextAlignment.LEFT);
            hp.setTextFill(Color.WHITE);

            nextWaveButton.setLayoutX(30);
            nextWaveButton.setLayoutY(500);

            money.setFont(new Font("Arial", 20));
            money.setTextFill(Color.WHITE);
            upgradeHBox.setVisible(false);

            guiSetup = true;
        }

    }

    private void loadStainImages() {
        loadStain(1, "/images/enemy-stains/normal-stain.png");
        loadStain(2, "/images/enemy-stains/fast-stain.png");
        loadStain(3, "/images/enemy-stains/strong-stain.png");
        loadStain(4, "/images/enemy-stains/kiwi-stain.png");
        loadStain(5, "/images/enemy-stains/snow-stain.png");
        loadStain(6, "/images/enemy-stains/slime-stain.png");
    }

    private void loadStain(int enemyId, String path) {
        Image image = new Image(
                Objects.requireNonNull(
                        getClass().getResourceAsStream(path),
                        "Stain image not found: " + path
                )
        );

        stainImages.put(enemyId, image);
    }

    private void spawnStainAt(double cx, double cy, int enemyId) {

        Image stainImg = stainImages.get(enemyId);

        // Falls es keinen passenden Fleck gibt
        if (stainImg == null) {
            return;
        }

        double angle = Math.random() * Math.PI * 2;
        double dist = 10;

        double sx = cx + Math.cos(angle) * dist;
        double sy = cy + Math.sin(angle) * dist;

        double size = 24;

        ImageView stain = new ImageView(stainImg);
        stain.setFitWidth(size);
        stain.setFitHeight(size);
        stain.setPreserveRatio(true);
        stain.setSmooth(false);

        stain.setRotate(Math.random() * 360);
        stain.setOpacity(0.8);
        stain.setMouseTransparent(true);

        stain.setLayoutX(sx - size / 2.0);
        stain.setLayoutY(sy - size / 2.0);

        gameWorld.getChildren().add(1, stain);

        PauseTransition wait = new PauseTransition(Duration.seconds(6));

        FadeTransition fade = new FadeTransition(Duration.seconds(1), stain);
        fade.setFromValue(0.8);
        fade.setToValue(0);

        SequentialTransition seq = new SequentialTransition(wait, fade);

        seq.setOnFinished(ev -> gameWorld.getChildren().remove(stain));
        seq.play();
    }

    public void sync() {
        // add enemies, to the Set
        for (Enemy e : game.getEnemies()) {
            if (!enemyHashSet.contains(e)) {
                gameWorld.getChildren().add(e.getView());
                enemyHashSet.add(e);
                // System.out.println("enemy " + e.getId() + "|" + e.getGroupID() + " added");
            }
        }

        if((waveManager .groupEnemyCount() * 0.8) <= waveManager.waveEnemyCount()){
            next=true;
        }else {
            next=false;
        }

        enemyHashSet.removeIf(e -> {
            if (!game.getEnemies().contains(e)) {
                var view = e.getView();
                var b = view.getBoundsInParent();
                gameWorld.getChildren().remove(view);

                if (e.getHealth() <= 0) {
                    SoundManager.play("death", 0.8, 0.1, 40);
                    spawnStainAt(
                            b.getMinX() + b.getWidth() / 2.0,
                            b.getMinY() + b.getHeight() / 2.0,
                            e.getEnemyType()
                    );
                }
                return true;
            }
            return false;
        });



        if (((waveManager.getEndOfAllWaves() && enemyHashSet.isEmpty()) || game.getHp() <= 0) && !endOfGame) {
            if (waveManager.getEndOfAllWaves() ) {
                conclusion = true; // is a win
            } else if (game.getHp() <= 0) {
                conclusion = false; // is a loss
            }

            try {
                endOfGameCheck();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void endOfGameCheck() throws IOException {
        endOfGame = true;
        gameApp.setConclusion(conclusion);
        stopLoop();
        SoundManager.play(conclusion ? "win" : "lose");
        gameApp.switchScene("/conclusion-view.fxml", "conclusion");
    }

    private void showNoMoney() {
        SoundManager.play("error");
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Cannot build tower");
        alert.setHeaderText(null);
        alert.setContentText("Not enough money!");

        alert.initStyle(StageStyle.UNDECORATED);
        DialogPane dP = alert.getDialogPane();
        dP.getStylesheets().add(
                getClass().getResource("/style/style.css").toExternalForm()
        );
        dP.getStyleClass().add("noMoneyAlert");

        ImageView coined = new ImageView(coinIcon.getImage());
        coined.setFitHeight(100);
        coined.setFitWidth(100);
        alert.setGraphic(coined);

        alert.showAndWait();
    }

    public void deleteAllEnemies() {
        for (Enemy e : game.getEnemies()) {
            gameWorld.getChildren().remove(e.getView());
        }
    }


    /**
     * private void addTowerMenu(ImageView view, Tower tower) {
     * <p>
     * ChoiceBox<Object> targetChoice = tower.getChoiceBox(); // dieselbe CB!
     * <p>
     * targetChoice.setItems(FXCollections.observableArrayList(
     * "erster", "letzter", "staerkster", "schnellster"));
     * <p>
     * ContextMenu targetMenu = new ContextMenu();
     * CustomMenuItem targetItem = new CustomMenuItem(targetChoice);
     * targetItem.setHideOnClick(false);
     * targetMenu.getItems().add(targetItem);
     * <p>
     * view.setOnContextMenuRequested(e ->
     * targetMenu.show(view, e.getScreenX(), e.getScreenY())
     * );
     * }
     **/

    public Pane getRoot() {
        return root;
    }

    public void stopLoop() {
        loop.stop();
    }

    public void startLoop() {
        loop.start();
    }

    public void resumeLoop() {
        loop.resume();
    }

    public double gameSpeed(){return loop.getSpeed();}

    public void restartLoop() {
        loop.stop();
        usedSpots.clear();
        deleteAllEnemies();
        game.resetGame();
        waveManager.resetAllWaves();
        waveManager.startNextWave();
        loop.start();
        loop.resume();
        upgradeHBox.setVisible(false);
    }

    public void setBackgroundImage(Image backgroundimg) {
        backgroundimageView.setImage(backgroundimg);
        backgroundimageView.setFitWidth(1000);
        backgroundimageView.setFitHeight(800);
        backgroundimageView.setPreserveRatio(false);
        sideImageView.setSmooth(false);
    }

    public void setSideImage(Image image) {
        this.sideImage = image;
        sideImageView.setImage(image);
        sideImageView.setSmooth(true);
        updateWorldAndSideImage();
    }

    // Hält Spielfeld und rechtes Bild bei jeder Fenstergrößenänderung passend.
    private void updateWorldAndSideImage() {
        double height = root.getHeight();
        double width = root.getWidth();
        if (height <= 0) return;

        double scale = height / 800.0;
        worldScale.setX(scale);
        worldScale.setY(scale);

        double mapWidth = 1000.0 * scale;
        double remainingWidth = Math.max(0, width - mapWidth);

        sideImageView.setLayoutX(mapWidth);
        sideImageView.setLayoutY(0);
        sideImageView.setFitWidth(remainingWidth);
        sideImageView.setFitHeight(height);

        if (remainingWidth < 40) {
            shopBox.setVisible(false);
        } else {
            double gapRatio = 0.15;
            double sizeByWidth = remainingWidth * 0.7;
            double sizeByHeight = (height * 0.8) / (4 + 3 * gapRatio);
            double size = Math.min(sizeByWidth, sizeByHeight);
            double gap = size * gapRatio;
            double totalHeight = 4 * size + 3 * gap;

            for (ImageView icon : shopTiles) {
                icon.setFitWidth(size);
                icon.setFitHeight(size);
            }
            shopBox.setSpacing(gap);
            shopBox.setLayoutX(mapWidth + (remainingWidth - size) / 2);
            shopBox.setLayoutY((height - totalHeight) / 2);
        }
    }



    private void createShop() {

        shopBox.setAlignment(Pos.TOP_CENTER);

        Image[] images = {tower1Img, tower2Img, tower3Img, tower4Img};
        for (int i = 0; i < SHOP_TOWERS.length; i++) {
            VBox tile = new VBox(4);
            tile.setAlignment(Pos.CENTER);

            ImageView icon = createShopTile(i, images[i]);

            Label price = new Label(SHOP_COSTS[i] + " Coins");
            price.getStyleClass().add("shop-price");

            tile.getChildren().addAll(icon, price);
            shopBox.getChildren().add(tile);
        }

        dragHighlight.setFill(Color.TRANSPARENT);
        dragHighlight.setStroke(Color.GREEN);
        dragHighlight.setStrokeWidth(3);
        dragHighlight.setMouseTransparent(true);
    }

    private ImageView createShopTile(int index, Image image) {
        ImageView icon = new ImageView(image);

        // bei false würde es aussehen wie ingame, aber so stark vergrößert sieht es besser aus
        icon.setPreserveRatio(true);
        // icon.setEffect(new DropShadow(8, Color.BLACK));
        icon.setCursor(Cursor.OPEN_HAND);

        icon.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) startShopDrag(image, e);
        });
        icon.setOnMouseDragged(this::updateShopDrag);
        icon.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) endShopDrag(index, e);
        });

        shopTiles.add(icon);

        return icon;
    }

    private void startShopDrag(Image image, MouseEvent e) {
        cancelShopDrag();
        buildMenu.hide();
        aimMenu.hide();
        upgradeHBox.setVisible(false);

        double size = 64 * worldScale.getX();
        dragGhost = new ImageView(image);
        dragGhost.setFitWidth(size);
        dragGhost.setFitHeight(size);
        dragGhost.setPreserveRatio(true);
        dragGhost.setOpacity(0.5);
        dragGhost.setMouseTransparent(true);
        root.getChildren().add(dragGhost);

        dragHighlight.setVisible(false);
        gameWorld.getChildren().add(dragHighlight);

        updateShopDrag(e);
    }

    private void updateShopDrag(MouseEvent e) {
        if (dragGhost == null) return;

        Point2D local = root.sceneToLocal(e.getSceneX(), e.getSceneY());
        double half = dragGhost.getFitWidth() / 2;
        dragGhost.setLayoutX(local.getX() - half);
        dragGhost.setLayoutY(local.getY() - half);

        Point2D spot = findFreeSpotNear(e.getSceneX(), e.getSceneY());
        if (spot != null) {
            dragHighlight.setLayoutX(spot.getX() - 32);
            dragHighlight.setLayoutY(spot.getY() - 32);
            dragHighlight.setVisible(true);
        } else {
            dragHighlight.setVisible(false);
        }
        e.consume();
    }

    private void endShopDrag(int index, MouseEvent e) {
        Point2D spot = findFreeSpotNear(e.getSceneX(), e.getSceneY());
        cancelShopDrag();
        if (spot == null) return;

        selectedSpot = spot;
        boolean built = buildTower(SHOP_COSTS[index], SHOP_TOWERS[index]);

        // Bauplatz nur ausblenden, wenn der Turm wirklich gebaut wurde (z. B. genug Geld)
        if (built) {
            if (spotMap.get(spot) != null) spotMap.get(spot).setOpacity(0);
            if (spotImageMap.get(spot) != null) spotImageMap.get(spot).setOpacity(0);
        }
    }

    private void cancelShopDrag() {
        if (dragGhost != null) {
            root.getChildren().remove(dragGhost);
            dragGhost = null;
        }
        gameWorld.getChildren().remove(dragHighlight);
    }

    private Point2D findFreeSpotNear(double sceneX, double sceneY) {
        Point2D world = gameWorld.sceneToLocal(sceneX, sceneY);
        if (world == null) return null;

        Point2D best = null;
        double bestDistance = SNAP_DISTANCE;
        for (Point2D spot : buildSpots) {
            if (usedSpots.contains(spot) || towerMap.containsKey(spot)) continue;
            double distance = world.distance(spot);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = spot;
            }
        }
        return best;
    }



    private String upgradeOption(String name, int cost) {
        return name + " (" + cost + ")";
    }

    private void upgradeHboxToMousePosition(double x, double y, Tower tower) {
        upgradeHBox.getChildren().clear();

        Button dmg = new Button();
        Button spd = new Button();
        Button rng = new Button();

        dmg.getStyleClass().add("upgrade-box");
        spd.getStyleClass().add("upgrade-box");
        rng.getStyleClass().add("upgrade-box");

        Runnable refreshLabels = () -> {
            dmg.setText(upgradeOption("Damage +", tower.getDamageCost()));
            spd.setText(upgradeOption("Speed +", tower.getSpeedCost()));
            rng.setText(upgradeOption("Range +", tower.getRangeCost()));
        };
        refreshLabels.run();

        dmg.setOnAction(e -> {
            if (!pay(tower.getDamageCost())) {
                return;
            }
            tower.upgradeDamage();
            tower.raiseDamageCost();
            SoundManager.play("upgrade");
            upgradeHBox.setVisible(false);
        });

        spd.setOnAction(e -> {
            if (!pay(tower.getSpeedCost())) {
                return;
            }
            ;
            tower.upgradeSpeed();
            tower.raiseSpeedCost();
            SoundManager.play("upgrade");
            upgradeHBox.setVisible(false);
        });

        rng.setOnAction(e -> {
            if (!pay(tower.getRangeCost())) {
                return;
            }
            tower.upgradeRange();
            tower.getRangeCircle().setRadius(tower.getRangeCircle().getRadius() + 10);
            tower.raiseRangeCost();
            SoundManager.play("upgrade");
            upgradeHBox.setVisible(false);
        });

        upgradeHBox.getChildren().addAll(dmg, spd, rng);
        upgradeHBox.setSpacing(2);
        upgradeHBox.setAlignment(Pos.CENTER);

        Point2D towerInRoot = gameWorld.localToParent(selectedSpot.getX(), selectedSpot.getY());
        double scale = worldScale.getX();

        upgradeHBox.setVisible(true);
        upgradeHBox.toFront();

        upgradeHBox.applyCss();
        upgradeHBox.autosize();

        double w = upgradeHBox.prefWidth(-1);
        upgradeHBox.setLayoutX(towerInRoot.getX() - w / 2.0);
        upgradeHBox.setLayoutY(towerInRoot.getY() + 32 * scale + 4);
    }

    private boolean pay(int cost) {
        if (game.getMoney() < cost) {
            showNoMoney();
            return false;
        }
        game.addMoney(-cost);
        return true;
    }

    private boolean buildTower(int cost, String selected) {
        int id = switch (selected) {
            case "Tower2" -> 1;
            case "Tower3" -> 2;
            case "Tower4" -> 3;
            default -> 0; // Tower1 is also 0
        };

        // maybe move to conf
        Image selectedImage = switch (selected) {
            case "Tower1" -> tower1Img;
            case "Tower2" -> tower2Img;
            case "Tower3" -> tower3Img;
            case "Tower4" -> tower4Img;
            default -> null;
        };

        Image projectileImage = switch (selected) {
            case "Tower1" -> projectileTower1Img;
            case "Tower2" -> projectileTower2Img;
            case "Tower3" -> projectileTower3Img;
            case "Tower4" -> projectileTower4Img;
            default -> null;
        };

        Color towerColor = switch (selected) {
            case "Tower1" -> Color.GREEN;
            case "Tower2" -> Color.BLUE;
            case "Tower3" -> Color.RED;
            case "Tower4" -> Color.WHITE;
            default -> null;
        };

        if (selectedImage == null) return false;

        Tower tower = new Tower(game, selectedImage, projectileImage, towerColor);
        tower.overwriteToType(id);

        if (game.getMoney() < tower.getBuildCost()) {
            System.out.println("Not enough money!");
            showNoMoney();
            return false;
        }

        game.addMoney(-tower.getBuildCost());

        game.addTower(tower);
        ImageView view = tower.getView();
        view.setLayoutX(selectedSpot.getX() - 32);
        view.setLayoutY(selectedSpot.getY() - 32);
        view.setMouseTransparent(true);

        Circle range = tower.getRangeCircle();
        range.setStroke(Color.BLACK);
        range.setFill(tower.getDerivedColor());
        range.setStrokeWidth(2);
        range.toFront();

        PauseTransition pause = new javafx.animation.PauseTransition(
                javafx.util.Duration.seconds(1)
        );
        pause.setOnFinished(e -> range.setVisible(false));
        pause.play();


        towerMap.put(selectedSpot, tower);
        usedSpots.add(selectedSpot);

        gameWorld.getChildren().addAll(view, range);
        towerChoice.setVisible(false);
        towerChoice.hide();

        System.out.println("Tower gebaut: " + selected);
        SoundManager.play("build");
        return true;
    }

    //
    public void spawnLoadedTower(Point2D spot, int id, int dmg, double range, double speed) {

        Image selectedImage = switch (id) {
            case 1 -> tower2Img;
            case 2 -> tower3Img;
            case 3 -> tower4Img;
            default -> tower1Img; // id 0
        };

        Image projectTileImage = switch (id) {
            case 1 -> projectileTower2Img;
            case 2 -> projectileTower3Img;
            case 3 -> projectileTower4Img;
            default -> projectileTower1Img; // id 0
        };

        Color towerColor = switch (id) {
            case 1 -> Color.BLUE;
            case 2 -> Color.RED;
            case 3 -> Color.WHITE;
            default -> Color.GREEN;
        };

        if (selectedImage == null || spot == null) return;

        Tower tower = new Tower(game, selectedImage, projectTileImage, towerColor);

        tower.overwriteToType(id);
        tower.setDamage(dmg);
        tower.setRange(range);
        tower.setCooldown(speed);
        System.out.println("Stats:" + dmg + range + speed);
        game.addTower(tower);

        ImageView view = tower.getView();
        view.setLayoutX(spot.getX() - 32);
        view.setLayoutY(spot.getY() - 32);
        view.setMouseTransparent(true);


        Circle rangeCircle = tower.getRangeCircle();
        rangeCircle.setRadius(range);
        rangeCircle.setStroke(Color.BLACK);
        rangeCircle.setFill(tower.getDerivedColor());
        rangeCircle.setStrokeWidth(2);
        rangeCircle.setVisible(false);

        towerMap.put(spot, tower);
        usedSpots.add(spot);

        if (spotMap.get(spot) != null) spotMap.get(spot).setOpacity(0);
        if (spotImageMap.get(spot) != null) spotImageMap.get(spot).setOpacity(0);

        //root.getChildren().addAll(view, rangeCircle);
        gameWorld.getChildren().addAll(view, rangeCircle);
    }

    // removes everything from the screen (towers, flying projectiles, ...)
    public void clearBoard() {
        deleteAllEnemies();
        enemyHashSet.clear();

        for (Tower tower : towerMap.values()) {
            root.getChildren().removeAll(tower.getView(), tower.getRangeCircle());
        }
        towerMap.clear();
        usedSpots.clear();

        for (Projectile p : game.getProjectiles()) {
            root.getChildren().remove(p.getView());
        }
        game.getProjectiles().clear();

        for (Rectangle spot : spotMap.values()) {
            spot.setOpacity(1.0);
        }
        for (ImageView spotImage : spotImageMap.values()) {
            spotImage.setOpacity(1.0);
        }

        upgradeHBox.setVisible(false);
    }

    /**
     * Source: Stack Overflow
     * https://stackoverflow.com/questions/16089304/javafx-imageview-without-any-smoothing
     */
    private Image resampleToFill(Image input, double targetWidth, double targetHeight) {

        int sourceWidth = (int) input.getWidth();
        int sourceHeight = (int) input.getHeight();

        int outputWidth = (int) Math.ceil(targetWidth);
        int outputHeight = (int) Math.ceil(targetHeight);

        WritableImage output = new WritableImage(outputWidth, outputHeight);

        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        // Automatischen Skalierungsfaktor berechnen
        double scale = Math.max(
                (double) outputWidth / sourceWidth,
                (double) outputHeight / sourceHeight
        );

        double visibleWidth = outputWidth / scale;
        double visibleHeight = outputHeight / scale;

        double offsetX = (sourceWidth - visibleWidth) / 2;
        double offsetY = (sourceHeight - visibleHeight) / 2;

        for (int y = 0; y < outputHeight; y++) {
            for (int x = 0; x < outputWidth; x++) {

                int sourceX = (int) (offsetX + x / scale);
                int sourceY = (int) (offsetY + y / scale);

                sourceX = Math.min(sourceX, sourceWidth - 1);
                sourceY = Math.min(sourceY, sourceHeight - 1);

                writer.setArgb(
                        x,
                        y,
                        reader.getArgb(sourceX, sourceY)
                );
            }
        }

        return output;
    }

    public String getDifficulty() {
        return difficulty;
    }

    /*
    private void towerSelectionHBox(double x, double y, Tower tower) {
        HBox.getChildren().clear();

        Button dmg = new Button(upgradeOption("Damage +", tower.getUpgradeCost()));
        Button spd = new Button(upgradeOption("Speed +", tower.getUpgradeCost()));
        Button rng = new Button(upgradeOption("Range +", tower.getUpgradeCost()));

        dmg.setOnAction(e -> {
            tower.addUpgradeCost(25);
            if (game.getMoney() < 50) {
                showNoMoney();
                return;
            }
            game.addMoney(-50);
            tower.upgradeDamage();
            upgradeHBox.setVisible(true);
        });

        spd.setOnAction(e -> {
            tower.addUpgradeCost(25);
            if (game.getMoney() < 75) {
                showNoMoney();
                return;
            }
            game.addMoney(-75);
            tower.upgradeSpeed();
            upgradeHBox.setVisible(false);
        });

        rng.setOnAction(e -> {
            tower.addUpgradeCost(25);
            if (game.getMoney() < 100) {
                showNoMoney();
                return;
            }
            game.addMoney(-100);
            tower.upgradeRange();
            tower.getRangeCircle().setRadius(tower.getRangeCircle().getRadius() + 10);
            upgradeHBox.setVisible(false);
        });

        upgradeHBox.getChildren().addAll(dmg, spd, rng);
        upgradeHBox.setLayoutX(x - 100);
        upgradeHBox.setLayoutY(y);
        upgradeHBox.toFront();
        upgradeHBox.setVisible(true);
    }

     */
}
