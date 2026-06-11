package com.mediflow.client.app;

import com.mediflow.client.controller.LoginController;
import com.mediflow.subscription.service.SubscriptionService;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;

/** Application JavaFX principale. */
public class MediFlowApp extends Application {

    // 1. Instanciation du service principal
    private final SubscriptionService subscriptionService = new SubscriptionService();

    // 2. Injection du service dans le contrôleur (résolution de l'erreur ligne 23)
    private final LoginController loginController = new LoginController(subscriptionService);

    private final Map<String, String[]> users = new HashMap<>();
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        users.put("admin", new String[]{"admin123", "PREMIUM"});
        users.put("user", new String[]{"user123", "STANDARD"});
        users.put("trial", new String[]{"trial123", "TRIAL"});
        stage.setTitle("MediFlow Healthcare Platform");

        // On maximise la fenêtre une seule fois au démarrage
        stage.setMaximized(true);

        showLoginScreen();

        // On s'assure que la fenêtre s'affiche après l'initialisation
        stage.show();
    }

    /** Affiche l'écran de connexion. */
    public void showLoginScreen() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox card = new VBox(14);
        card.setMaxWidth(420);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("login-container");

        // Logo
        ImageView logo = new ImageView(
                new Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitWidth(130);
        logo.setPreserveRatio(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER);

        Label title = new Label("MediFlow");
        title.getStyleClass().add("title-label");
        Label subtitle = new Label("Healthcare Platform — Connexion");
        subtitle.getStyleClass().add("subtitle-label");

        Label userLabel = new Label("Identifiant");
        userLabel.getStyleClass().add("field-label");
        TextField userField = new TextField();
        userField.setPromptText("Entrez votre identifiant");
        userField.getStyleClass().add("text-field");
        userField.setMaxWidth(Double.MAX_VALUE);

        Label passLabel = new Label("Mot de passe");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Entrez votre mot de passe");
        passField.getStyleClass().add("password-field");
        passField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        Button loginBtn = new Button("Se connecter");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Button createBtn = new Button("Creer un compte");
        createBtn.getStyleClass().add("btn-secondary");
        createBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs.");
                return;
            }
            if (!users.containsKey(username)) {
                errorLabel.setText("Identifiant introuvable.");
                return;
            }
            String[] data = users.get(username);
            if (!data[0].equals(password)) {
                errorLabel.setText("Mot de passe incorrect.");
                return;
            }
            String level = data[1];
            String subscriptionId = loginController.login(username, level);
            showDashboard(username, subscriptionId, level);
        });

        createBtn.setOnAction(e -> showCreateAccount());

        card.getChildren().addAll(
                logoBox, title, subtitle,
                userLabel, userField,
                passLabel, passField,
                errorLabel, loginBtn, createBtn
        );

        root.getChildren().add(card);

        // Logique de Scene unique
        if (primaryStage.getScene() == null) {
            // Création de la scène au tout premier lancement
            Scene scene = new Scene(root, 1280, 800);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            // Remplacement fluide du contenu si la scène existe déjà
            primaryStage.getScene().setRoot(root);
        }
    }

    /** Affiche l'écran de création de compte. */
    private void showCreateAccount() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox card = new VBox(14);
        card.setMaxWidth(420);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("login-container");

        // Logo
        ImageView logo = new ImageView(
                new Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitWidth(100);
        logo.setPreserveRatio(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER);

        Label title = new Label("Creer un compte");
        title.getStyleClass().add("title-label");
        Label subtitle = new Label("Rejoindre MediFlow Healthcare Platform");
        subtitle.getStyleClass().add("subtitle-label");

        Label userLabel = new Label("Identifiant");
        userLabel.getStyleClass().add("field-label");
        TextField userField = new TextField();
        userField.setPromptText("Choisissez un identifiant");
        userField.getStyleClass().add("text-field");
        userField.setMaxWidth(Double.MAX_VALUE);

        Label passLabel = new Label("Mot de passe");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Choisissez un mot de passe");
        passField.getStyleClass().add("password-field");
        passField.setMaxWidth(Double.MAX_VALUE);

        Label levelLabel = new Label("Niveau d'abonnement");
        levelLabel.getStyleClass().add("field-label");
        ComboBox<String> levelBox = new ComboBox<>();
        levelBox.getItems().addAll("TRIAL", "STANDARD", "PREMIUM");
        levelBox.setValue("TRIAL");
        levelBox.setMaxWidth(Double.MAX_VALUE);
        levelBox.getStyleClass().add("combo-box");

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        Button createBtn = new Button("Creer le compte");
        createBtn.getStyleClass().add("btn-primary");
        createBtn.setMaxWidth(Double.MAX_VALUE);

        Button backBtn = new Button("Retour a la connexion");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setMaxWidth(Double.MAX_VALUE);

        createBtn.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            String level = levelBox.getValue();
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs.");
                return;
            }
            if (users.containsKey(username)) {
                errorLabel.setText("Cet identifiant existe deja.");
                return;
            }
            if (password.length() < 6) {
                errorLabel.setText("Mot de passe trop court (6 caracteres min).");
                return;
            }
            users.put(username, new String[]{password, level});
            showLoginScreen();
        });

        backBtn.setOnAction(e -> showLoginScreen());

        card.getChildren().addAll(
                logoBox, title, subtitle,
                userLabel, userField,
                passLabel, passField,
                levelLabel, levelBox,
                errorLabel, createBtn, backBtn
        );

        root.getChildren().add(card);

        // On injecte simplement la nouvelle vue (root) dans la scène existante
        primaryStage.getScene().setRoot(root);
    }

    /** Affiche le dashboard. */
    private void showDashboard(String username, String subscriptionId, String level) {
        // 3. On injecte le subscriptionService dans la vue au lieu du loginController
        new DashboardView(username, subscriptionId, level, subscriptionService, this)
                .show(primaryStage);
    }
}