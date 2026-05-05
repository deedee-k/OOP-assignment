package com.vis.controller;

import com.vis.App;
import com.vis.model.User;
import com.vis.model.dao.UserDao;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField     userIdField;
    @FXML private PasswordField passwordField;
    @FXML private Button        loginBtn;
    @FXML private Label         statusLabel;

    private final UserDao userDao = new UserDao();

    @FXML
    public void initialize() {
        // Continuous fade-in/out on the Login button (rubric: FadeTransition)
        FadeTransition fade = new FadeTransition(Duration.seconds(1.4), loginBtn);
        fade.setFromValue(1.0);
        fade.setToValue(0.55);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();
    }

    @FXML
    private void onLogin() {
        String id  = userIdField.getText().trim();
        String pwd = passwordField.getText();
        if (id.isEmpty() || pwd.isEmpty()) {
            statusLabel.setText("Please enter both user ID and password.");
            return;
        }
        try {
            User user = userDao.authenticate(id, pwd);
            if (user == null) {
                statusLabel.setText("Invalid credentials or inactive account.");
                return;
            }
            // Load the main shell FXML and inject the user.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/vis/fxml/MainView.fxml"));
            Parent root = loader.load();
            MainController mc = loader.getController();
            mc.setUser(user);
            App.setRoot(root, 1024, 720);
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Database error: " + ex.getMessage()).showAndWait();
            statusLabel.setText("Login failed (DB error).");
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Unexpected error: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onGoToRegister() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/vis/fxml/RegisterView.fxml"));
            App.setRoot(root, 560, 560);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Cannot open register page: " + ex.getMessage()).showAndWait();
        }
    }
}
