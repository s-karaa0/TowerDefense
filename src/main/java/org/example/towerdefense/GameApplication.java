    package org.example.towerdefense;
    
    import javafx.application.Application;
    import javafx.fxml.FXMLLoader;
    import javafx.geometry.Rectangle2D;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.image.Image;
    import javafx.scene.input.KeyCode;
    import javafx.scene.input.KeyEvent;
    import javafx.scene.layout.*;
    import javafx.stage.Modality;
    import javafx.stage.Screen;
    import javafx.stage.Stage;
    import org.example.towerdefense.Controllers.*;
    import javafx.stage.StageStyle;
    import org.example.towerdefense.Controllers.ConclusionController;
    import org.example.towerdefense.Controllers.GameController;
    import org.example.towerdefense.Controllers.SettingsController;
    import org.example.towerdefense.Controllers.StartController;

    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;
    
    public class GameApplication extends Application {
        private static Stage stage;
        private static boolean isRunning = false;
        private static SceneState currentState = SceneState.start;
        private static GameController gameController;
        private String difficulty = "easy";
        private boolean conclusion;

        private static final int[] STEPS = {1, 2, 4};
        public enum SceneState {
            start,
            game,
            conclusion,
            map
        }
    
        public SceneState getCurrentState() {
            return currentState;
        }
    
        public boolean isStartState() {
            return currentState == SceneState.start;
        }
    
        public void start(Stage primaryStage) throws IOException {
            stage = primaryStage;
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));

            Screen screen = Screen.getPrimary();
            Rectangle2D bounds = screen.getVisualBounds();

            primaryStage.sceneProperty().addListener((obs, old, newScene) -> {
                if (newScene != null) {
                    newScene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                        if (event.getCode() == KeyCode.DELETE) {
                            System.exit(0);
                        }
                    });
                }
            });

            System.out.println("-----------------");
            switchScene("/fxml/start-game-view.fxml", "start");

            stage.setHeight(bounds.getHeight());
            stage.setWidth(bounds.getWidth());
            stage.initStyle(StageStyle.UNDECORATED);

            stage.setTitle("Tower Defense");
            stage.show();
        }
    
        public void switchScene(String fxml, String layout) throws IOException {
            try {
                switch (layout) {
                    case "settings": {
                        Stage settingsStage = new Stage();
                        settingsStage.initOwner(stage);
                        settingsStage.initModality(Modality.WINDOW_MODAL);
    
                        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
                        Parent root = fxmlLoader.load();
    
                        Scene settingsScene = new Scene(root);
                        settingsStage.setScene(settingsScene);
                        SettingsController settingsController = fxmlLoader.getController();
                        settingsController.setApplication(this);

                        settingsScene.setOnKeyPressed(event -> {
                            if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                                settingsStage.close();
                                resumeGame();
                            }
                        });

                        settingsStage.setTitle("Settings");
                        settingsStage.initStyle(StageStyle.UNDECORATED);
                        settingsStage.centerOnScreen();
                        settingsStage.show();
    
                        break;
                    }
    
                    case "start": {
                        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
                        Parent root = fxmlLoader.load();
    
                        StartController startController = fxmlLoader.getController();
                        startController.getApplication(this);
    
                        Scene scene = new Scene(root);
                        stage.setScene(scene);
                        stage.centerOnScreen();
                        isRunning = false;

                        scene.setOnKeyPressed(event -> {
                            if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                                try {
                                    switchScene("/fxml/settings-view.fxml", "settings"); // Make sure your path matches your FXML file name
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        });

                        currentState = SceneState.start;
                        MusicManager.playQueue(new ArrayList<>(List.of(
                                "/music/menu2.mp3",
                                "/music/menu.mp3",
                                "/music/menu3.mp3"
                        )), "menu");
                        break;
                    }
    
                    case "game": {
                        if (!isRunning) {
                            isRunning = true;
                            GameController controller = new GameController(difficulty);
                            Pane root = controller.getRoot();
                            controller.setApplication(this);
    
                            Image bgImage = null;
                            Image sideImage = null;


    
                            // why not difficulty.equals()? because if null throws nullpointerexception
                            if ("easy".equals(difficulty)) {
                                bgImage = new Image(getClass().getResource("/images/fields/field-easy_small.png").toExternalForm());
                                sideImage = new Image(getClass().getResource("/images/side-images/woodern_background_orange_lighting.png").toExternalForm());

                                MusicManager.playQueue(new ArrayList<>(List.of(
                                        "/music/game-easy2.mp3",
                                        "/music/game-easy3.mp3",
                                        "/music/game-easy4.mp3"
                                )), "easy");
                            } else if ("normal".equals(difficulty)) {
                                bgImage = new Image(getClass().getResource("/images/fields/field-normal_small.png").toExternalForm());
                                sideImage = new Image(getClass().getResource("/images/side-images/woodern_background_orange_lighting.png").toExternalForm());
                                MusicManager.playQueue(new ArrayList<>(List.of(
                                        "/music/game-normal.mp3",
                                        "/music/game-normal2.mp3",
                                        "/music/game-normal3.mp3"
                                )), "normal");
                            } else if ("hard".equals(difficulty)) {
                                bgImage = new Image(getClass().getResource("/images/fields/field-hard_small.png").toExternalForm());
                                sideImage = new Image(getClass().getResource("/images/side-images/woodern_background_orange_lighting.png").toExternalForm());
                                MusicManager.playQueue(new ArrayList<>(List.of(
                                        "/music/game-hard.mp3",
                                        "/music/game-hard2.mp3",
                                        "/music/game-hard3.mp3"
                                )), "hard");
                            }



                            /*ImageView bg = new ImageView(bgImage);
                            bg.setFitWidth(1000);
                            bg.setFitHeight(800);
                             */

                            controller.setBackgroundImage(bgImage);
                            controller.setSideImage(sideImage);

                            Scene scene = new Scene(root);
                            stage.setScene(scene);
                            stage.centerOnScreen();
                            stage.setTitle("Tower Defense Game");
                            controller.startLoop();

                            scene.setOnKeyPressed(event -> {
                                if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                                    try {
                                        stopGame();
                                        switchScene("/fxml/settings-view.fxml", "settings"); // Adjust path if needed
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }

                            });

                            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                                if (event.getCode() == KeyCode.RIGHT) {
                                    changeSpeed(+1);
                                    event.consume();
                                } else if (event.getCode() == KeyCode.LEFT) {
                                    changeSpeed(-1);
                                    event.consume();
                                }
                            });

                            setGameController(controller);
                        }
    
                        currentState = SceneState.game;
                        break;
                    }
    
                    case "conclusion": {


                        Stage conclusionStage = new Stage();
                        conclusionStage.initOwner(stage);
                        conclusionStage.initModality(Modality.WINDOW_MODAL);
                        conclusionStage.initStyle(StageStyle.UNDECORATED);

    
                        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
                        Parent root = fxmlLoader.load();
    
                        Scene conclusionScene = new Scene(root);
                        conclusionStage.setScene(conclusionScene);
                        ConclusionController conclusionController = fxmlLoader.getController();
                        conclusionController.setApplication(this);
                        conclusionStage.centerOnScreen();
                        conclusionStage.show();
                        isRunning = false;
    
                        conclusionController.getConclusion(conclusion);
    
                        currentState = SceneState.conclusion;
                        break;
                    }
                    case "map": {


                        Stage mapStage = new Stage();
                        mapStage.initOwner(stage);
                        mapStage.initModality(Modality.WINDOW_MODAL);


                        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
                        Parent root = fxmlLoader.load();

                        Scene mapScene = new Scene(root);
                        mapStage.setScene(mapScene);
                        MapController mapController = fxmlLoader.getController();
                        mapController.setApplication(this);
                        mapStage.centerOnScreen();
                        mapStage.show();
                        isRunning = false;

                        currentState = SceneState.map;
                        break;
                    }
                }
    
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
    
        }
    
        public void setGameController(GameController gameCtr) {
            this.gameController = gameCtr;
        }
    
        public void startGame() {
            gameController.startLoop();
        }
    
        public void stopGame() {
            gameController.stopLoop();
        }
    
        public void restartGame() {
            gameController.restartLoop();
        }




        public void changeSpeed(int direction) {
            double current = gameController.loop.getSpeed();

            int index = 0;
            for (int i = 0; i < STEPS.length; i++) {
                if (STEPS[i] <= current) index = i;
            }

            index = Math.max(0, Math.min(STEPS.length - 1, index + direction));
            gameController.loop.setSpeed(STEPS[index]);
        }

        public double getGameSpeed(){
            return gameController.loop.getSpeed();
        }

        public void resumeGame() {
            if (gameController != null) {
                gameController.resumeLoop();
            } else {
                System.out.println("GameController is nicht definiert");
            }
        }
    
        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
            System.out.println(difficulty);
        }
    
        public String getDifficulty() {
            return difficulty;
        }
    
        public void setConclusion(boolean conclusion) {
            this.conclusion = conclusion;
        }
    
        public boolean getConclusion() {
            return conclusion;
        }
    
    }
