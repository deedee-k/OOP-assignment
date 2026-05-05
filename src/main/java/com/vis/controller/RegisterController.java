package com.vis.controller;

import com.vis.App;
import com.vis.model.dao.CustomerDao;
import com.vis.model.dao.UserDao;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.sql.SQLException;


public class RegisterController {

    @FXML private TextField     userIdField;
    @FXML private TextField     fullNameField;
    @FXML private ComboBox<String> roleBox;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private Button        registerBtn;
    @FXML private Label         statusLabel;

    private final UserDao     userDao     = new UserDao();
    private final CustomerDao customerDao = new CustomerDao();

    @FXML
    public void initialize() {
        if (roleBox != null && roleBox.getValue() == null) roleBox.setValue("CUSTOMER");

        // Subtle FadeTransition on the action button (rubric requirement reused).
        FadeTransition fade = new FadeTransition(Duration.seconds(1.6), registerBtn);
        fade.setFromValue(1.0);
        fade.setToValue(0.6);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();
    }

    @FXML
    private void onRegister() {
        String id      = safe(userIdField.getText());
        String name    = safe(fullNameField.getText());
        String role    = roleBox.getValue();
        String pwd     = passwordField.getText();
        String confirm = confirmField.getText();

        if (id.isEmpty() || name.isEmpty() || pwd.isEmpty()) {
            statusLabel.setText("User ID, full name and password are required.");
            return;
        }
        if (id.length() < 3) {
            statusLabel.setText("User ID must be at least 3 characters.");
            return;
        }
        if (pwd.length() < 4) {
            statusLabel.setText("Password must be at least 4 characters.");
            return;
        }
        if (!pwd.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }
        if ("ADMIN".equalsIgnoreCase(role)) {
            statusLabel.setText("Admin accounts must be created by an existing admin.");
            return;
        }

        try {
            if (userDao.exists(id)) {
                statusLabel.setText("That user ID is already taken.");
                return;
            }
            userDao.insert(id, pwd, role, name);
            // If registering as a customer, also create their customer profile
            // so they appear in the Customers table immediately.
            if ("CUSTOMER".equalsIgnoreCase(role)) {
                customerDao.insert(name, /*address*/ "", /*phone*/ "", /*email*/ "");
            }
            new Alert(Alert.AlertType.INFORMATION,
                    "Account created. You can now log in as '" + id + "'.").showAndWait();
            goToLogin();
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage()).showAndWait();
            statusLabel.setText("Registration failed (DB error).");
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Unexpected error: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onBackToLogin() { goToLogin(); }

    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/vis/fxml/LoginView.fxml"));
            App.setRoot(root, 560, 460);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Navigation failed: " + ex.getMessage()).showAndWait();
        }
    }

    private static String safe(String s) { return s == null ? "" : s.trim(); }
}
