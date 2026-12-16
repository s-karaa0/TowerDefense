package org.example.towerdefense.Controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import org.example.towerdefense.GameApplication;

import java.io.IOException;

public class StartController {
    @FXML
    public ChoiceBox<String> fieldChoiceBox;
    public String difficulty;
    public  GameApplication gameApp;

    public void onCloseButtonClicked(ActionEvent actionEvent) {
        Platform.exit();
    }

    //public enum Difficulty {
    /*public enum Difficulty {
        EASY, MEDIUM, HARD
    }*/

    public void getApplication(GameApplication gameApp) {
        this.gameApp = gameApp;
    }

    public void initialize() {
        //fieldChoiceBox.getItems().addAll("easy", "normal", "hard");
        //fieldChoiceBox.setValue("easy");
    }

    public void choiceBoxClicked(ActionEvent actionEvent) {
       /* if (gameApp != null) {
            difficulty = fieldChoiceBox.getValue();
            gameApp.setDifficulty(difficulty);
        }*/
    }

    public void onStartButtonClicked(ActionEvent actionEvent) throws IOException {
        //difficulty = fieldChoiceBox.getValue();
        //gameApp.setDifficulty(difficulty);
        gameApp.switchScene("/maps-view.fxml", "map");
        //System.out.println(difficulty);
        //gameApp.switchScene("game", "game");
    }

    public void onSettingsButtonClicked(ActionEvent actionEvent) throws IOException {
        gameApp.switchScene("/fxml/settings-view.fxml", "settings");
    }

}
