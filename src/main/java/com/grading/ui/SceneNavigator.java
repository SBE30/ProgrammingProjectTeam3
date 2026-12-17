package com.grading.ui;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneNavigator {

    private static Stage primaryStage;
    private static final String CSS_PATH = "/com/grading/css/app.css";

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Student Grading System");
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(640);
    }

    public static Stage getStage() {
        return primaryStage;
    }

    public static void showLogin() {
        loadScene("/com/grading/fxml/login.fxml", "Student Grading System - Login", 900, 620);
    }

    public static void showAdminDashboard() {
        loadScene("/com/grading/fxml/admin/AdminDashboard.fxml", "Student Grading System - Administrator", 1180, 760);
    }

    public static void showInstructorDashboard() {
        loadScene("/com/grading/fxml/instructor/InstructorDashboard.fxml", "Student Grading System - Instructor", 1180, 760);
    }

    public static void showStudentDashboard() {
        loadScene("/com/grading/fxml/student/StudentDashboard.fxml", "Student Grading System - Student", 1120, 740);
    }

    public static void showReportView() {
        loadScene("/com/grading/fxml/report/ReportView.fxml", "Student Grading System - Reports", 1120, 740);
    }

    private static void loadScene(String fxmlPath, String title, double width, double height) {
        try {
            URL resource = SceneNavigator.class.getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("FXML resource not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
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
