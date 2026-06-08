package com.mediflow.client.app;

import com.mediflow.client.controller.LoginController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Application JavaFX principale - ecran de login. */
public class MediFlowApp extends Application {

    private final LoginController loginController = new LoginController();

    @Override
    public void start(Stage stage) {
        stage.setTitle("MediFlow Healthcare Platform");

        Label title = new Label("MediFlow Healthcare Platform");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label subLabel = new Label("Identifiant utilisateur :");
        TextField userField = new TextField();
        userField.setPromptText("ex: user-123");

        Label levelLabel = new Label("Niveau d'abonnement :");
        ComboBox<String> levelBox = new ComboBox<>();
        levelBox.getItems().addAll("TRIAL", "STANDARD", "PREMIUM");
        levelBox.setValue("TRIAL");

        Button loginBtn = new Button("Se connecter");
        loginBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px;");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> {
            String userId = userField.getText().trim();
            String level = levelBox.getValue();
            if (userId.isEmpty()) {
                showAlert("Erreur", "Veuillez saisir un identifiant.");
                return;
            }
            String subscriptionId = loginController.login(userId, level);
            new DashboardView(subscriptionId, level, loginController).show(stage);
        });

        VBox root = new VBox(15, title, subLabel, userField, levelLabel, levelBox, loginBtn);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5;");

        stage.setScene(new Scene(root, 400, 350));
        stage.show();
    }

    /** Affiche une alerte. */
    public static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}