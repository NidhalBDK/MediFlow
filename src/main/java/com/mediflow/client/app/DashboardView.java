package com.mediflow.client.app;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.medical.engine.MedicalProcessor;
import com.mediflow.medical.engine.MedicalProcessorImpl;
import com.mediflow.subscription.service.SubscriptionService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ecran principal apres connexion. */
public class DashboardView {

    private final String username;
    private final String subscriptionId;
    private final String level;
    private final SubscriptionService subscriptionService;
    private final DashboardController controller;
    private final MediFlowApp app;

    public DashboardView(String username, String subscriptionId,
                         String level, SubscriptionService subscriptionService, MediFlowApp app) {
        this.username = username;
        this.subscriptionId = subscriptionId;
        this.level = level;
        this.app = app;

        this.subscriptionService = subscriptionService;
        MedicalProcessor processor = new MedicalProcessorImpl(this.subscriptionService);
        this.controller = new DashboardController(processor);
    }

    public void show(Stage stage) {
        HBox root = new HBox();
        root.getStyleClass().add("dashboard-root");

        // --- SIDEBAR ---
        VBox sidebar = new VBox(20);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(280);
        sidebar.setPadding(new Insets(30, 20, 30, 20));

        javafx.scene.image.Image logoImg = new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"));
        javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(logoImg);
        logo.setFitWidth(120);
        logo.setPreserveRatio(true);

        VBox brandBox = new VBox(5);
        brandBox.setAlignment(Pos.CENTER);
        Label appName = new Label("MediFlow");
        appName.getStyleClass().add("sidebar-title");
        Label appSub = new Label("Healthcare Platform");
        appSub.getStyleClass().add("sidebar-subtitle");
        brandBox.getChildren().addAll(logo, appName, appSub);

        VBox userBox = new VBox(5);
        userBox.setAlignment(Pos.CENTER);
        userBox.getStyleClass().add("user-profile-box");
        userBox.setPadding(new Insets(15));
        Label userLabel = new Label("👤 " + username);
        userLabel.getStyleClass().add("user-label");
        Label badgeLabel = new Label(level);
        badgeLabel.getStyleClass().add("badge-" + level.toLowerCase());
        Label subId = new Label("ID: " + subscriptionId.substring(0, 8) + "...");
        subId.getStyleClass().add("sub-id-label");
        userBox.getChildren().addAll(userLabel, badgeLabel, subId);

        Label rightsTitle = new Label("VOS DROITS");
        rightsTitle.getStyleClass().add("section-header-sidebar");

        VBox rightsList = new VBox(10);
        rightsList.getChildren().addAll(
                rightItem("Analyse patients", level.equals("TRIAL") ? "10 max" : "Illimité"),
                rightItem("Export CSV", "OK"),
                rightItem("Export PDF", level.equals("TRIAL") ? "Non" : "OK"),
                rightItem("Export HL7/FHIR", level.equals("PREMIUM") ? "OK" : "Non"),
                rightItem("Traitement batch", level.equals("PREMIUM") ? "OK" : "Non")
        );

        Button logoutBtn = new Button("🚪 Déconnexion");
        logoutBtn.getStyleClass().addAll("btn", "btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> app.showLoginScreen());

        VBox.setVgrow(rightsList, Priority.ALWAYS);
        sidebar.getChildren().addAll(
                brandBox, new Separator(),
                userBox, new Separator(),
                rightsTitle, rightsList,
                logoutBtn
        );

        // --- MAIN CONTENT ---
        VBox content = new VBox(30);
        content.getStyleClass().add("main-content");
        content.setPadding(new Insets(40));
        HBox.setHgrow(content, Priority.ALWAYS);

        // Header
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label dashTitle = new Label("Tableau de bord");
        dashTitle.getStyleClass().add("page-title");
        headerBox.getChildren().add(dashTitle);

        // Card: Actions
        VBox actionsCard = new VBox(20);
        actionsCard.getStyleClass().add("card");
        actionsCard.setPadding(new Insets(25));

        Label actionsTitle = new Label("⚡ Actions Rapides");
        actionsTitle.getStyleClass().add("card-title");

        HBox primaryActionsBox = new HBox(15);
        Button analyzeBtn = makeBtn("🩺 Analyser un patient", "btn-primary", true);
        Button batchBtn = makeBtn(
                level.equals("PREMIUM") ? "🗂️ Traitement batch" : "🔒 Traitement batch (Premium)",
                level.equals("PREMIUM") ? "btn-secondary" : "btn-disabled",
                level.equals("PREMIUM"));
        primaryActionsBox.getChildren().addAll(analyzeBtn, batchBtn);

        Label exportTitle = new Label("Exports de données :");
        exportTitle.getStyleClass().add("field-label");

        HBox exportBox = new HBox(10);
        Button csvBtn = makeBtn("📊 CSV", "btn-outline", true);
        Button pdfBtn = makeBtn("📄 PDF", level.equals("TRIAL") ? "btn-disabled" : "btn-outline", !level.equals("TRIAL"));
        Button hl7Btn = makeBtn("🏥 HL7", level.equals("PREMIUM") ? "btn-outline" : "btn-disabled", level.equals("PREMIUM"));
        Button fhirBtn = makeBtn("🔥 FHIR", level.equals("PREMIUM") ? "btn-outline" : "btn-disabled", level.equals("PREMIUM"));
        exportBox.getChildren().addAll(csvBtn, pdfBtn, hl7Btn, fhirBtn);

        actionsCard.getChildren().addAll(actionsTitle, primaryActionsBox, new Separator(), exportTitle, exportBox);

        // Card: Output
        VBox outputCard = new VBox(15);
        outputCard.getStyleClass().add("card");
        outputCard.setPadding(new Insets(25));
        VBox.setVgrow(outputCard, Priority.ALWAYS);

        Label outputTitle = new Label("📈 Résultats d'analyse");
        outputTitle.getStyleClass().add("card-title");

        TextArea output = new TextArea();
        output.setEditable(false);
        output.getStyleClass().add("terminal-output");
        output.setPromptText("En attente d'instructions...");
        VBox.setVgrow(output, Priority.ALWAYS);

        outputCard.getChildren().addAll(outputTitle, output);

        // Button logic
        analyzeBtn.setOnAction(e -> {
            String result = controller.analyzePatient("patient-001", subscriptionId);
            output.appendText("> " + result + "\n");
        });

        batchBtn.setOnAction(e -> {
            List<String> patients = List.of("patient-001", "patient-002", "patient-003");
            String result = controller.runBatch(patients, subscriptionId);
            output.appendText("> " + result + "\n");
        });

        csvBtn.setOnAction(e -> exportToFile("CSV", output));
        pdfBtn.setOnAction(e -> exportToFile("PDF", output));
        hl7Btn.setOnAction(e -> exportToFile("HL7", output));
        fhirBtn.setOnAction(e -> exportToFile("FHIR", output));

        content.getChildren().addAll(headerBox, actionsCard, outputCard);
        root.getChildren().addAll(sidebar, content);

        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setScene(scene);
        Platform.runLater(() -> stage.setMaximized(true));
    }

    private void exportToFile(String format, TextArea output) {
        String result = controller.exportLast(format, subscriptionId);
        if (result.startsWith("ERREUR")) {
            output.appendText("[ERREUR] " + result + "\n");
            return;
        }
        try {
            String filename = "export_" + username + "_" + System.currentTimeMillis() + "." + format.toLowerCase();
            Files.writeString(Path.of(filename), result);
            output.appendText("[SUCCÈS] Fichier sauvegardé : " + filename + "\n");
        } catch (Exception ex) {
            output.appendText("[ERREUR] Sauvegarde impossible : " + ex.getMessage() + "\n");
        }
    }

    private Button makeBtn(String text, String styleClass, boolean enabled) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll("btn", styleClass);
        btn.setDisable(!enabled);
        return btn;
    }

    private HBox rightItem(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("right-label");
        lbl.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Label val = new Label(value);

        if (value.equals("OK") || value.equals("Illimité")) {
            val.getStyleClass().add("right-value-success");
        } else if (value.equals("Non")) {
            val.getStyleClass().add("right-value-danger");
        } else {
            val.getStyleClass().add("right-value-neutral");
        }

        row.getChildren().addAll(lbl, val);
        return row;
    }
}