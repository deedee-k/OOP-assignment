package com.vis;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {

    private static final String STYLESHEET = "/com/vis/styles/app.css";

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Vehicle Identification System");
        Parent root = FXMLLoader.load(App.class.getResource("/com/vis/fxml/LoginView.fxml"));
        Scene scene = new Scene(root, 560, 460);
        applyStylesheet(scene);
        stage.setScene(scene);
        stage.show();
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    /** Replace the root scene (used when navigating between login and main shell). */
    public static void setRoot(Parent root, double w, double h) {
        Scene scene = new Scene(root, w, h);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
    }

    private static void applyStylesheet(Scene scene) {
        java.net.URL css = App.class.getResource(STYLESHEET);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    public static void main(String[] args) { launch(args); }
}
