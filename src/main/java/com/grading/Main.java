package com.grading;

import com.grading.config.Seeder;
import com.grading.ui.SceneNavigator;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Seeder.seed();
        SceneNavigator.init(stage);
        SceneNavigator.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
