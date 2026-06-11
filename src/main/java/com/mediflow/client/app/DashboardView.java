package com.mediflow.client.app;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.client.controller.LoginController;
import javafx.geometry.Pos;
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

/** Ecran principal apres connexion. */
public class DashboardView {

    private final String username;
    private final String subscriptionId;
    private final String level;
    private final DashboardController controller;
    private final MediFlowApp app;

    /** Constructeur. */
    public DashboardView(String username, String subscriptionId,
                         String level, LoginController loginController, MediFlowApp app) {
        this.username = username;
        this.subscriptionId = subscriptionId;
        this.level = level;
        this.controller = new DashboardController(loginController.getSubscriptionService());
        this.app = app;
    }

    /** Affiche le dashboard. */
    public void show(Stage stage) {
        HBox root = new HBox();
        root.getStyleClass().add("dashboard-container");

        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);

        javafx.scene.image.Image logoImg = new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"));
        javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(logoImg);
        logo.setFitWidth(100);
        logo.setPreserveRatio(true);

        Label appName = new Label("MediFlow");
        appName.getStyleClass().add("sidebar-title");
        Label appSub = new Label("Healthcare Platform");
        appSub.getStyleClass().add("sidebar-subtitle");
        Label userLabel = new Label("Connecte : " + username);
        userLabel.getStyleClass().add("subtitle-label");
        Label badgeLabel = new Label(level);
        badgeLabel.getStyleClass().add("badge-" + level.toLowerCase());
        Label subId = new Label("ID: " + subscriptionId.substring(0, 8) + "...");
        subId.getStyleClass().add("sidebar-subtitle");

        Label rightsTitle = new Label("Vos droits");
        rightsTitle.getStyleClass().add("field-label");

        VBox rightsList = new VBox(6);
        rightsList.getChildren().addAll(
                rightItem("Analyse patients",
                        level.equals("TRIAL") ? "10 max" : "Illimite"),
                rightItem("Export CSV", "OK"),
                rightItem("Export PDF",
                        level.equals("TRIAL") ? "Non" : "OK"),
                rightItem("Export HL7/FHIR",
                        level.equals("PREMIUM") ? "OK" : "Non"),
                rightItem("Traitement batch",
                        level.equals("PREMIUM") ? "OK" : "Non"),
                rightItem("Epidemiologie",
                        level.equals("TRIAL") ? "Non"
                                : level.equals("STANDARD") ? "Basique" : "Avancee"),
                rightItem("Historique",
                        level.equals("TRIAL") ? "7 jours"
                                : level.equals("STANDARD") ? "1 an" : "Illimite")
        );

        Button logoutBtn = new Button("Deconnexion");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> app.showLoginScreen());

        VBox.setVgrow(rightsList, Priority.ALWAYS);
        sidebar.getChildren().addAll(
                logo, appName, appSub, userLabel, badgeLabel, subId,
                new Separator(), rightsTitle, rightsList,
                new Separator(), logoutBtn
        );

        VBox content = new VBox(20);
        content.getStyleClass().add("main-content");
        HBox.setHgrow(content, Priority.ALWAYS);

        Label dashTitle = new Label("Tableau de bord — " + level);
        dashTitle.getStyleClass().add("section-title");

        VBox actionsBox = new VBox(10);

        Button analyzeBtn = makeBtn("Analyser un patient", "btn-success", true);
        analyzeBtn.setMaxWidth(Double.MAX_VALUE);

        Button batchBtn = makeBtn(
                level.equals("PREMIUM") ? "Traitement batch" : "Traitement batch (Premium uniquement)",
                level.equals("PREMIUM") ? "btn-purple" : "btn-disabled",
                level.equals("PREMIUM"));
        batchBtn.setMaxWidth(Double.MAX_VALUE);

        Label exportTitle = new Label("Exports disponibles");
        exportTitle.getStyleClass().add("field-label");

        HBox exportBox = new HBox(10);
        Button csvBtn = makeBtn("CSV", "btn-success", true);
        Button pdfBtn = makeBtn("PDF",
                level.equals("TRIAL") ? "btn-disabled" : "btn-orange",
                !level.equals("TRIAL"));
        Button hl7Btn = makeBtn("HL7",
                level.equals("PREMIUM") ? "btn-orange" : "btn-disabled",
                level.equals("PREMIUM"));
        Button fhirBtn = makeBtn("FHIR",
                level.equals("PREMIUM") ? "btn-orange" : "btn-disabled",
                level.equals("PREMIUM"));
        exportBox.getChildren().addAll(csvBtn, pdfBtn, hl7Btn, fhirBtn);

        Label outputTitle = new Label("Resultats");
        outputTitle.getStyleClass().add("field-label");

        TextArea output = new TextArea();
        output.setEditable(false);
        output.getStyleClass().add("output-area");
        output.setPromptText("Les resultats s'affichent ici...");
        VBox.setVgrow(output, Priority.ALWAYS);

        analyzeBtn.setOnAction(e -> {
            String result = controller.analyzePatient("patient-001", subscriptionId);
            output.appendText(result + "\n");
        });
        batchBtn.setOnAction(e -> {
            String result = controller.runBatch(subscriptionId);
            output.appendText(result + "\n");
        });
        csvBtn.setOnAction(e -> exportToFile("CSV", output));
        pdfBtn.setOnAction(e -> exportToFile("PDF", output));
        hl7Btn.setOnAction(e -> exportToFile("HL7", output));
        fhirBtn.setOnAction(e -> exportToFile("FHIR", output));

        actionsBox.getChildren().addAll(analyzeBtn, batchBtn, exportTitle, exportBox);
        content.getChildren().addAll(dashTitle, actionsBox, outputTitle, output);
        root.getChildren().addAll(sidebar, content);

        // On injecte le dashboard dans la scène existante
        stage.getScene().setRoot(root);
    }

    /** Export vers un fichier avec choix du dossier. */
    private void exportToFile(String format, TextArea output) {
        String result = controller.exportLast(format, subscriptionId);
        if (result.startsWith("ERREUR")) {
            output.appendText(result + "\n");
            return;
        }
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Sauvegarder le fichier " + format);
        fileChooser.setInitialFileName(
                "export_" + username + "_" + System.currentTimeMillis()
                        + (format.equals("PDF") ? ".pdf"
                        : format.equals("CSV") ? ".csv"
                        : format.equals("HL7") ? ".hl7" : ".json")
        );
        if (format.equals("CSV")) {
            fileChooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("CSV", "*.csv"));
        } else if (format.equals("PDF")) {
            fileChooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        } else if (format.equals("HL7")) {
            fileChooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("HL7", "*.hl7"));
        } else if (format.equals("FHIR")) {
            fileChooser.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("FHIR JSON", "*.json"));
        }
        java.io.File file = fileChooser.showSaveDialog(
                javafx.stage.Window.getWindows().get(0));
        if (file != null) {
            try {
                if (format.equals("PDF")) {
                    // Vrai PDF avec iText
                    com.itextpdf.text.Document doc =
                            new com.itextpdf.text.Document();
                    com.itextpdf.text.pdf.PdfWriter.getInstance(
                            doc, new java.io.FileOutputStream(file));
                    doc.open();
                    doc.add(new com.itextpdf.text.Paragraph(
                            "MediFlow Healthcare Platform"));
                    doc.add(new com.itextpdf.text.Paragraph(
                            "Rapport d'analyse — " + username));
                    doc.add(new com.itextpdf.text.Paragraph(" "));
                    for (String line : result.split("\n")) {
                        doc.add(new com.itextpdf.text.Paragraph(line));
                    }
                    doc.close();
                } else {
                    java.nio.file.Files.writeString(file.toPath(), result);
                }
                output.appendText("Fichier sauvegarde : "
                        + file.getAbsolutePath() + "\n");
            } catch (Exception ex) {
                output.appendText("ERREUR : " + ex.getMessage() + "\n");
            }
        }
    }

    /** Cree un bouton style. */
    private Button makeBtn(String text, String style, boolean enabled) {
        Button btn = new Button(text);
        btn.getStyleClass().add(style);
        btn.setDisable(!enabled);
        return btn;
    }

    /** Cree une ligne de droits. */
    private HBox rightItem(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("field-label");
        lbl.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Label val = new Label(value);
        val.getStyleClass().add(
                value.equals("OK") || value.equals("Illimite") || value.equals("Avancee")
                        ? "success-label" : "sidebar-subtitle"
        );
        row.getChildren().addAll(lbl, val);
        return row;
    }
}