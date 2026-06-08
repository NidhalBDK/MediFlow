package com.mediflow.client.app;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.client.controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Ecran principal apres connexion. */
public class DashboardView {

    private final String subscriptionId;
    private final String level;
    private final DashboardController controller;

    /** Constructeur. */
    public DashboardView(String subscriptionId, String level, LoginController loginController) {
        this.subscriptionId = subscriptionId;
        this.level = level;
        this.controller = new DashboardController(loginController.getSubscriptionService());
    }

    /** Affiche le dashboard. */
    public void show(Stage stage) {
        Label title = new Label("Tableau de bord — " + level);
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label subLabel = new Label("Abonnement ID : " + subscriptionId);
        subLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: gray;");

        TextArea output = new TextArea();
        output.setEditable(false);
        output.setPrefHeight(200);
        output.setPromptText("Les resultats s'affichent ici...");

        Button analyzeBtn = new Button("Analyser un patient");
        analyzeBtn.setMaxWidth(Double.MAX_VALUE);
        analyzeBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        analyzeBtn.setOnAction(e -> {
            String result = controller.analyzePatient("patient-001", subscriptionId);
            output.appendText(result + "\n");
        });

        Button batchBtn = new Button("Traitement batch (Premium)");
        batchBtn.setMaxWidth(Double.MAX_VALUE);
        batchBtn.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");
        batchBtn.setOnAction(e -> {
            String result = controller.runBatch(subscriptionId);
            output.appendText(result + "\n");
        });

        Button exportBtn = new Button("Exporter en CSV");
        exportBtn.setMaxWidth(Double.MAX_VALUE);
        exportBtn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        exportBtn.setOnAction(e -> {
            String result = controller.exportLast("CSV", subscriptionId);
            output.appendText(result + "\n");
        });

        Button logoutBtn = new Button("Deconnexion");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> new MediFlowApp().start(stage));

        VBox root = new VBox(12, title, subLabel, analyzeBtn, batchBtn, exportBtn, output, logoutBtn);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5;");

        stage.setScene(new Scene(root, 450, 520));
    }
}