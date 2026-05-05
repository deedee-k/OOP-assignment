package com.vis.controller;

import com.vis.App;
import com.vis.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;

public class MainController {

    @FXML private Label             titleLabel;
    @FXML private Label             userLabel;
    @FXML private ProgressBar       progressBar;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private ScrollPane        contentScroll;

    public void setUser(User user) {
        titleLabel.setText(user.dashboardTitle());
        userLabel.setText("Signed in as " + user.getFullName() + "  ·  " + user.role());
        try {
            Parent dashboard = FXMLLoader.load(getClass().getResource(user.dashboardFxml()));
            contentScroll.setContent(dashboard);
            // Stop the indeterminate progress once content is loaded.
            progressBar.setProgress(1.0);
            progressIndicator.setProgress(1.0);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR,
                    "Failed to load dashboard: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/vis/fxml/LoginView.fxml"));
            App.setRoot(root, 560, 460);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Logout failed: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML private void onExit() { Platform.exit(); }

    @FXML
    private void onAbout() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("About");
        a.setHeaderText("Vehicle Identification System");
        a.setContentText("JavaFX + PostgreSQL (JDBC)\nMVC architecture with FXML views\n© Educational project");
        a.showAndWait();
    }
}
