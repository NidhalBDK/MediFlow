package com.mediflow.client.app;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.medical.engine.MedicalProcessor;
import com.mediflow.medical.engine.MedicalProcessorImpl;
import com.mediflow.subscription.service.SubscriptionService;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

/** Vue du tableau de bord. */
public class DashboardView {

    private final String username;
    private final String subscriptionId;
    private final String level;
    private final SubscriptionService subscriptionService;
    private final MediFlowApp app;
    private final DashboardController dashboardController;

    /** * Initialise la vue en recevant le service injecté.
     */
    public DashboardView(String username, String subscriptionId, String level, SubscriptionService subscriptionService, MediFlowApp app) {
        this.username = username;
        this.subscriptionId = subscriptionId;
        this.level = level;
        this.subscriptionService = subscriptionService;
        this.app = app;

        // Construction de l'architecture interne propre
        MedicalProcessor processor = new MedicalProcessorImpl(this.subscriptionService);
        this.dashboardController = new DashboardController(processor);
    }

    /** Construit et affiche la vue. */
    public void show(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        Label welcomeLabel = new Label("Bienvenue, " + username + " (" + level + ")");
        welcomeLabel.getStyleClass().add("title-label");

        Label statusLabel = new Label("ID Abonnement: " + subscriptionId);
        statusLabel.getStyleClass().add("subtitle-label");

        Label resultLabel = new Label("Prêt pour l'analyse.");
        resultLabel.getStyleClass().add("field-label");

        Button analyzeBtn = new Button("Analyser un patient");
        analyzeBtn.setOnAction(e -> {
            String result = dashboardController.analyzePatient("patient-test", subscriptionId);
            resultLabel.setText(result);
        });

        Button batchBtn = new Button("Lancer le traitement par lots");
        batchBtn.setOnAction(e -> {
            // Utilisation d'une liste dynamique corrigée pour l'appel runBatch !
            List<String> patientsList = List.of("patient-001", "patient-002", "patient-003");
            String result = dashboardController.runBatch(patientsList, subscriptionId);
            resultLabel.setText(result);
        });

        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.setOnAction(e -> app.showLoginScreen());

        root.getChildren().addAll(welcomeLabel, statusLabel, resultLabel, analyzeBtn, batchBtn, logoutBtn);
        stage.getScene().setRoot(root);
    }
}