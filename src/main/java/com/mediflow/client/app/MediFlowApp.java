package com.mediflow.client.app;

import com.mediflow.client.controller.AdminDashboardController;
import com.mediflow.client.controller.LoginController;
import com.mediflow.client.controller.LoginResult;
import com.mediflow.security.AccessLogger;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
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

    private final LoginController loginController = new LoginController();
    private final Map<String, String[]> users = new HashMap<>();
    private Stage primaryStage;

    @Override
    public void stop() {
        // Libère le verrou SQLite avant que le processus se termine
        com.mediflow.persistence.DatabaseManager db =
            com.mediflow.persistence.DatabaseManager.getInstance();
        if (db != null) { db.close(); }
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        // Comptes par défaut — persistés en BDD si absents
        seedDefaultUser("admin",  "admin123", "PREMIUM");
        seedDefaultUser("user",   "user123",  "STANDARD");
        seedDefaultUser("trial",  "trial123", "TRIAL");
        // Charger tous les comptes depuis la BDD (inclut les comptes créés dynamiquement)
        users.putAll(loginController.loadAllCredentials());
        stage.setTitle("MediFlow Healthcare Platform");
        stage.setMaximized(true);
        showLoginScreen();
        stage.show();
    }

    private void seedDefaultUser(String username, String password, String level) {
        users.put(username, new String[]{password, level});
        loginController.saveCredentials(username, password, level);
    }

    /** Affiche l'ecran de connexion. */
    public void showLoginScreen() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox card = new VBox(16);
        card.setMaxWidth(440);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("login-container");

        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitWidth(130);
        logo.setPreserveRatio(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER);

        Label title = new Label("MediFlow");
        title.getStyleClass().add("title-label");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        Label subtitle = new Label("Healthcare Platform — Connexion sécurisée");
        subtitle.getStyleClass().add("subtitle-label");
        subtitle.setMaxWidth(Double.MAX_VALUE);
        subtitle.setAlignment(Pos.CENTER);

        Label userLabel = new Label("IDENTIFIANT");
        userLabel.getStyleClass().add("field-label");
        TextField userField = new TextField();
        userField.setPromptText("Entrez votre identifiant");
        userField.getStyleClass().add("text-field");
        userField.setMaxWidth(Double.MAX_VALUE);

        Label passLabel = new Label("MOT DE PASSE");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Entrez votre mot de passe");
        passField.getStyleClass().add("password-field");
        passField.setMaxWidth(Double.MAX_VALUE);

        Label keyLabel = new Label("CLÉ D'ABONNEMENT");
        keyLabel.getStyleClass().add("field-label");
        TextField keyField = new TextField();
        keyField.setPromptText("Vide = premier accès · Requis dès la 2ème connexion");
        keyField.getStyleClass().add("key-field");
        keyField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        Button loginBtn = new Button("Se connecter");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Button createBtn = new Button("Créer un compte");
        createBtn.getStyleClass().add("btn-secondary");
        createBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            String providedKey = keyField.getText().trim();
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
            LoginResult result = loginController.loginOrCreate(username, level);
            boolean isAdmin = loginController.ensureRegisteredAndCheckAdmin(
                username, result.getSubscriptionId());

            if (isAdmin) {
                // Admin : accès direct, pas de clé requise
                routeToCorrectDashboard(username, result.getSubscriptionId(), level, true);
            } else if (result.isFirstLogin()) {
                // Première connexion : clé générée, affichée une seule fois
                showFirstLoginKeyDialog(username, result.getClearKey());
                routeToCorrectDashboard(username, result.getSubscriptionId(), level, false);
            } else {
                // Reconnexion non-admin : la clé est obligatoire
                if (providedKey.isEmpty()) {
                    errorLabel.setText("Clé d'abonnement requise. Saisissez votre clé.");
                    return;
                }
                if (!loginController.verifyKey(result.getSubscriptionId(), providedKey)) {
                    try {
                        AccessLogger.getInstance().logUnauthorizedAccess(
                            result.getSubscriptionId(), "LOGIN", "Clé d'accès incorrecte");
                    } catch (Exception ex) {
                        // Log best-effort
                    }
                    errorLabel.setText("Clé d'abonnement incorrecte. Accès refusé.");
                    return;
                }
                routeToCorrectDashboard(username, result.getSubscriptionId(), level, false);
            }
        });

        createBtn.setOnAction(e -> showCreateAccount());
        passField.setOnAction(loginBtn.getOnAction());

        card.getChildren().addAll(
            logoBox, title, subtitle,
            userLabel, userField,
            passLabel, passField,
            keyLabel, keyField,
            errorLabel, loginBtn, createBtn
        );

        root.getChildren().add(card);
        applyScene(root);
    }

    private void showCreateAccount() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox card = new VBox(16);
        card.setMaxWidth(440);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("login-container");

        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitWidth(100);
        logo.setPreserveRatio(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER);

        Label title = new Label("Créer un compte");
        title.getStyleClass().add("title-label");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);

        Label userLabel = new Label("IDENTIFIANT");
        userLabel.getStyleClass().add("field-label");
        TextField userField = new TextField();
        userField.setPromptText("Choisissez un identifiant");
        userField.getStyleClass().add("text-field");
        userField.setMaxWidth(Double.MAX_VALUE);

        Label passLabel = new Label("MOT DE PASSE");
        passLabel.getStyleClass().add("field-label");
        PasswordField passField = new PasswordField();
        passField.setPromptText("6 caractères minimum");
        passField.getStyleClass().add("password-field");
        passField.setMaxWidth(Double.MAX_VALUE);

        Label levelLabel = new Label("NIVEAU D'ABONNEMENT");
        levelLabel.getStyleClass().add("field-label");
        ComboBox<String> levelBox = new ComboBox<>();
        levelBox.getItems().addAll("TRIAL", "STANDARD", "PREMIUM");
        levelBox.setValue("TRIAL");
        levelBox.setMaxWidth(Double.MAX_VALUE);
        levelBox.getStyleClass().add("combo-box");

        Label errorLabel = new Label("");
        errorLabel.getStyleClass().add("error-label");

        Button createBtn = new Button("Créer le compte");
        createBtn.getStyleClass().add("btn-primary");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        Button backBtn = new Button("Retour");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setMaxWidth(Double.MAX_VALUE);

        createBtn.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs.");
                return;
            }
            if (users.containsKey(username)) {
                errorLabel.setText("Cet identifiant existe déjà.");
                return;
            }
            if (password.length() < 6) {
                errorLabel.setText("Mot de passe trop court (6 caractères min).");
                return;
            }
            String level = levelBox.getValue();
            users.put(username, new String[]{password, level});
            loginController.saveCredentials(username, password, level);
            showLoginScreen();
        });

        backBtn.setOnAction(e -> showLoginScreen());

        card.getChildren().addAll(
            logoBox, title,
            userLabel, userField,
            passLabel, passField,
            levelLabel, levelBox,
            errorLabel, createBtn, backBtn
        );

        root.getChildren().add(card);
        primaryStage.getScene().setRoot(root);
    }

    private void showFirstLoginKeyDialog(String username, String clearKey) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Clé d'abonnement générée");
        alert.setHeaderText("Bienvenue " + username + " — Première connexion détectée");
        TextArea ta = new TextArea(clearKey != null ? clearKey : "Erreur de génération");
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setPrefRowCount(2);
        ta.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px;");
        alert.getDialogPane().setContent(new VBox(10,
            new Label("Votre clé d'abonnement (copiez-la, elle ne sera plus affichée) :"),
            ta,
            new Label("Elle sera requise à chaque prochaine connexion.")
        ));
        alert.showAndWait();
    }

    private void routeToCorrectDashboard(String username, String subscriptionId,
            String level, boolean isAdmin) {
        if (isAdmin) {
            showAdminDashboard();
        } else {
            showDashboard(username, subscriptionId, level);
        }
    }

    private void showAdminDashboard() {
        AdminDashboardController adminController = new AdminDashboardController(
            loginController.getSubscriptionService(), loginController);
        new AdminDashboardView(adminController, this).show(primaryStage);
    }

    private void showDashboard(String username, String subscriptionId, String level) {
        new DashboardView(username, subscriptionId, level, loginController, this)
            .show(primaryStage);
    }

    private void applyScene(VBox root) {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(root, 1280, 800);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }
}
