package com.grading.ui.viewcontroller;

import com.grading.config.ControllerConfig;
import com.grading.config.Seeder;
import com.grading.models.enums.Role;
import com.grading.security.Session;
import com.grading.ui.SceneNavigator;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginViewController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button themeToggleBtn;

    @FXML
    public void initialize() {
        updateThemeButtonText();
    }

    @FXML
    private void handleToggleTheme() {
        SceneNavigator.toggleDarkMode();
        updateThemeButtonText();
    }

    private void updateThemeButtonText() {
        if (themeToggleBtn != null) {
            themeToggleBtn.setText(SceneNavigator.isDarkMode() ? "Light Mode" : "Dark Mode");
        }
    }

    @FXML
    private void handleFillAdmin() {
        emailField.setText(Seeder.ADMIN_EMAIL);
        passwordField.setText(Seeder.ADMIN_PASSWORD);
    }

    @FXML
    private void handleFillInstructor() {
        emailField.setText(Seeder.INSTRUCTOR_EMAIL);
        passwordField.setText(Seeder.INSTRUCTOR_PASSWORD);
    }

    @FXML
    private void handleFillStudent() {
        emailField.setText(Seeder.STUDENT_EMAIL);
        passwordField.setText(Seeder.STUDENT_PASSWORD);
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }

        try {
            Session session = ControllerConfig.auth.authenticate(email, password);
            Role role = session.getRole();
            if (role == Role.ADMINISTRATOR) {
                SceneNavigator.showAdminDashboard();
            } else if (role == Role.INSTRUCTOR) {
                SceneNavigator.showInstructorDashboard();
            } else if (role == Role.STUDENT) {
                SceneNavigator.showStudentDashboard();
            } else {
                showError("Unsupported user role: " + role);
            }
        } catch (Exception e) {
            showError(e.getMessage() != null ? e.getMessage() : "Invalid email or password.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
