package com.grading.ui;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class SceneNavigator {

    private static Stage primaryStage;
    private static boolean darkMode = false;
    private static final String CSS_PATH = "/com/grading/css/app.css";
    private static final String ICON_PATH = "/com/grading/images/dava.png";

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Dava - Student Grading System");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(660);

        InputStream iconStream = SceneNavigator.class.getResourceAsStream(ICON_PATH);
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }
    }

    public static Stage getStage() {
        return primaryStage;
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void toggleDarkMode() {
        darkMode = !darkMode;
        if (primaryStage != null && primaryStage.getScene() != null) {
            applyTheme(primaryStage.getScene().getRoot());
        }
    }

    private static void applyTheme(Parent root) {
        if (root == null) return;
        root.getStyleClass().remove("dark-mode");
        if (darkMode) {
            root.getStyleClass().add("dark-mode");
        }
    }

    public static void showLogin() {
        loadScene("/com/grading/fxml/login.fxml", "Dava - Sign In", 940, 660);
    }

    public static void showAdminDashboard() {
        loadScene("/com/grading/fxml/admin/AdminDashboard.fxml", "Dava - Administrator", 1220, 780);
    }

    public static void showInstructorDashboard() {
        loadScene("/com/grading/fxml/instructor/InstructorDashboard.fxml", "Dava - Instructor", 1220, 780);
    }

    public static void showStudentDashboard() {
        loadScene("/com/grading/fxml/student/StudentDashboard.fxml", "Dava - Student", 1160, 760);
    }

    private static void loadScene(String fxmlPath, String title, double width, double height) {
        try {
            URL resource = SceneNavigator.class.getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("FXML resource not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            applyTheme(root);
            Scene scene = new Scene(root, width, height);

            URL css = SceneNavigator.class.getResource(CSS_PATH);
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showError("Navigation Error", "Could not load view: " + fxmlPath + "\n" + e.getMessage());
        }
    }
}
