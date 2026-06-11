package com.mediflow.client.app;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.client.controller.LoginController;
import com.mediflow.history.AnalysisHistoryEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

/** Ecran principal après connexion — analyses, exports, historique. */
public class DashboardView {

    private final String username;
    private final String subscriptionId;
    private final String level;
    private final DashboardController controller;
    private final LoginController loginController;
    private final MediFlowApp app;

    /** Constructeur. */
    public DashboardView(String username, String subscriptionId,
                         String level, LoginController loginController, MediFlowApp app) {
        this.username = username;
        this.subscriptionId = subscriptionId;
        this.level = level;
        this.loginController = loginController;
        this.controller = new DashboardController(
            loginController.getSubscriptionService(),
            loginController.getHistoryRepository());
        this.app = app;
    }

    /** Affiche le dashboard dans la scène existante. */
    public void show(Stage stage) {
        HBox root = new HBox();
        root.getStyleClass().add("dashboard-container");

        TextArea output = buildOutputArea();

        VBox sidebar = buildSidebar(output);
        VBox content = buildMainContent(output);
        HBox.setHgrow(content, Priority.ALWAYS);

        root.getChildren().addAll(sidebar, content);
        stage.getScene().setRoot(root);
    }

    private VBox buildSidebar(TextArea output) {
        VBox sidebar = new VBox(14);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(272);

        javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(
            new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitWidth(90);
        logo.setPreserveRatio(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPadding(new Insets(0, 0, 8, 0));

        Label appName = new Label("MediFlow");
        appName.getStyleClass().add("sidebar-title");
        appName.setAlignment(Pos.CENTER);
        appName.setMaxWidth(Double.MAX_VALUE);

        Label appSub = new Label("Healthcare Platform");
        appSub.getStyleClass().add("sidebar-subtitle");
        appSub.setAlignment(Pos.CENTER);
        appSub.setMaxWidth(Double.MAX_VALUE);

        Label userLabel = new Label("Connecté : " + username);
        userLabel.getStyleClass().add("sidebar-subtitle");

        Label badgeLabel = new Label(level);
        badgeLabel.getStyleClass().add("badge-" + level.toLowerCase());

        // Clé masquée
        String maskedKey = tryGetMaskedKey();
        if (maskedKey != null && !maskedKey.isEmpty()) {
            Label keyTitle = new Label("Clé d'accès");
            keyTitle.getStyleClass().add("field-label");
            Label keyDisplay = new Label(maskedKey);
            keyDisplay.getStyleClass().add("key-display");
            sidebar.getChildren().addAll(logoBox, appName, appSub,
                new Separator(), userLabel, badgeLabel,
                new Separator(), keyTitle, keyDisplay);
        } else {
            sidebar.getChildren().addAll(logoBox, appName, appSub,
                new Separator(), userLabel, badgeLabel, new Separator());
        }

        Label rightsTitle = new Label("VOS DROITS");
        rightsTitle.getStyleClass().add("field-label");
        VBox rightsList = buildRightsList();

        Button historyBtn = new Button("Voir l'historique");
        historyBtn.getStyleClass().add("btn-secondary");
        historyBtn.setMaxWidth(Double.MAX_VALUE);
        historyBtn.setOnAction(e -> showHistory());

        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> app.showLoginScreen());

        Label spacer = new Label();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
            new Separator(), rightsTitle, rightsList,
            spacer, historyBtn, logoutBtn
        );
        return sidebar;
    }

    private VBox buildMainContent(TextArea output) {
        VBox content = new VBox(24);
        content.getStyleClass().add("main-content");

        Label dashTitle = new Label("Tableau de bord — " + level);
        dashTitle.getStyleClass().add("section-title");

        Label analysisTitle = new Label("TYPES D'ANALYSES");
        analysisTitle.getStyleClass().add("field-label");
        GridPane cardsGrid = buildAnalysisCards(output);

        Label exportsTitle = new Label("EXPORTS");
        exportsTitle.getStyleClass().add("field-label");
        HBox exportsBox = buildExportsBar(output);

        Label outputTitle = new Label("RÉSULTATS");
        outputTitle.getStyleClass().add("field-label");
        VBox.setVgrow(output, Priority.ALWAYS);

        content.getChildren().addAll(
            dashTitle,
            analysisTitle, cardsGrid,
            exportsTitle, exportsBox,
            outputTitle, output
        );

        if (level.equals("PREMIUM")) {
            Label batchTitle = new Label("TRAITEMENT PAR LOT");
            batchTitle.getStyleClass().add("field-label");
            Button batchBtn = new Button("Lancer le traitement batch (3 patients)");
            batchBtn.getStyleClass().add("btn-purple");
            batchBtn.setOnAction(e -> output.appendText(controller.runBatch(subscriptionId)));
            content.getChildren().add(3, batchTitle);
            content.getChildren().add(4, batchBtn);
        }

        return content;
    }

    private GridPane buildAnalysisCards(TextArea output) {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints col = new ColumnConstraints();
        col.setHgrow(Priority.ALWAYS);
        col.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col, col);

        boolean isStandardPlus = !level.equals("TRIAL");
        boolean isPremium = level.equals("PREMIUM");

        grid.add(buildCard(
            "DIABETES", "Analyse Diabète",
            "Glucose, IMC, grossesses." + (level.equals("TRIAL") ? " (Max 10 dossiers)" : ""),
            true, output
        ), 0, 0);

        grid.add(buildCard(
            "CARDIO", "Analyse Cardio",
            isStandardPlus ? "Tension artérielle, âge, IMC." : "Réservé aux niveaux Standard et Premium.",
            isStandardPlus, output
        ), 1, 0);

        grid.add(buildCard(
            "EPIDEMIO_BASIC", "Épidémio Basique",
            isStandardPlus ? "Prévalence et statistiques de cohorte."
                : "Réservé aux niveaux Standard et Premium.",
            isStandardPlus, output
        ), 0, 1);

        grid.add(buildCard(
            "EPIDEMIO_ADVANCED", "Épidémio Avancée",
            isPremium ? "Corrélations de Pearson (glucose, IMC, âge / DT2)."
                : "Réservé au niveau Premium.",
            isPremium, output
        ), 1, 1);

        return grid;
    }

    private VBox buildCard(String type, String title, String desc,
                           boolean available, TextArea output) {
        VBox card = new VBox(14);
        card.getStyleClass().add(available ? "analysis-card" : "analysis-card-locked");
        card.setMaxWidth(Double.MAX_VALUE);

        String icon = switch (type) {
            case "DIABETES" -> "🩸";
            case "CARDIO" -> "❤️";
            case "EPIDEMIO_BASIC" -> "📊";
            case "EPIDEMIO_ADVANCED" -> "🔬";
            default -> "⚕";
        };

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("card-icon");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        header.getChildren().addAll(iconLabel, titleLabel);

        Label descLabel = new Label(desc);
        descLabel.getStyleClass().add("card-desc");
        descLabel.setWrapText(true);

        Button actionBtn;
        if (available) {
            actionBtn = new Button("Analyser →");
            actionBtn.getStyleClass().add("btn-primary");
            actionBtn.setMaxWidth(Double.MAX_VALUE);
            actionBtn.setOnAction(e -> output.appendText(
                controller.analyzeType("patient-001", type, subscriptionId) + "\n"));
        } else {
            String required = type.equals("EPIDEMIO_ADVANCED") ? "Premium" : "Standard";
            actionBtn = new Button("🔒 " + required + " requis");
            actionBtn.getStyleClass().add("btn-disabled");
            actionBtn.setMaxWidth(Double.MAX_VALUE);
            actionBtn.setDisable(true);
        }

        card.getChildren().addAll(header, descLabel, actionBtn);
        return card;
    }

    private HBox buildExportsBar(TextArea output) {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Button csvBtn = makeExportBtn("CSV", "btn-success", true);
        Button pdfBtn = makeExportBtn("PDF", level.equals("TRIAL") ? "btn-disabled" : "btn-orange",
            !level.equals("TRIAL"));
        Button hl7Btn = makeExportBtn("HL7", level.equals("PREMIUM") ? "btn-orange" : "btn-disabled",
            level.equals("PREMIUM"));
        Button fhirBtn = makeExportBtn("FHIR", level.equals("PREMIUM") ? "btn-orange" : "btn-disabled",
            level.equals("PREMIUM"));

        csvBtn.setOnAction(e -> exportToFile("CSV", output));
        pdfBtn.setOnAction(e -> exportToFile("PDF", output));
        hl7Btn.setOnAction(e -> exportToFile("HL7", output));
        fhirBtn.setOnAction(e -> exportToFile("FHIR", output));

        box.getChildren().addAll(csvBtn, pdfBtn, hl7Btn, fhirBtn);
        return box;
    }

    private TextArea buildOutputArea() {
        TextArea output = new TextArea();
        output.setEditable(false);
        output.getStyleClass().add("output-area");
        output.setPromptText("Les résultats s'affichent ici...");
        output.setPrefHeight(280);
        return output;
    }

    private VBox buildRightsList() {
        String historyWindow = switch (level) {
            case "TRIAL" -> "7 jours";
            case "STANDARD" -> "1 an";
            default -> "Illimité";
        };
        VBox list = new VBox(8);
        list.getChildren().addAll(
            rightItem("Diabète", "Toujours"),
            rightItem("Cardio", !level.equals("TRIAL") ? "Oui" : "Non"),
            rightItem("Épidémio basique", !level.equals("TRIAL") ? "Oui" : "Non"),
            rightItem("Épidémio avancée", level.equals("PREMIUM") ? "Oui" : "Non"),
            rightItem("Batch", level.equals("PREMIUM") ? "Oui" : "Non"),
            rightItem("Export PDF", !level.equals("TRIAL") ? "Oui" : "Non"),
            rightItem("HL7 / FHIR", level.equals("PREMIUM") ? "Oui" : "Non"),
            rightItem("Historique", historyWindow)
        );
        return list;
    }

    private void showHistory() {
        List<AnalysisHistoryEntry> entries = controller.getHistory(subscriptionId, username);
        String window = switch (level) {
            case "TRIAL" -> "7 derniers jours";
            case "STANDARD" -> "12 derniers mois";
            default -> "Illimité";
        };
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Historique des analyses");
        alert.setHeaderText("Analyses de " + username + "  —  fenêtre : " + window);
        if (entries.isEmpty()) {
            alert.setContentText("Aucune analyse dans la période autorisée.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (AnalysisHistoryEntry e : entries) {
                sb.append(String.format("[%s] %s | %s | Score: %.1f%n",
                    e.getPerformedAt().toLocalDate(),
                    e.getPatientId(), e.getAnalysisType(), e.getRiskScore()));
            }
            alert.setContentText(sb.toString());
        }
        alert.showAndWait();
    }

    private void exportToFile(String format, TextArea output) {
        String result = controller.exportLast(format, subscriptionId);
        if (result.startsWith("ERREUR")) {
            output.appendText(result + "\n");
            return;
        }
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Sauvegarder " + format);
        fc.setInitialFileName("export_" + username + "_" + System.currentTimeMillis()
            + switch (format) {
                case "PDF" -> ".pdf";
                case "CSV" -> ".csv";
                case "HL7" -> ".hl7";
                default -> ".json";
            });
        if (format.equals("CSV")) {
            fc.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("CSV", "*.csv"));
        } else if (format.equals("PDF")) {
            fc.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("PDF", "*.pdf"));
        } else if (format.equals("HL7")) {
            fc.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("HL7", "*.hl7"));
        } else {
            fc.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("FHIR JSON", "*.json"));
        }
        java.io.File file = fc.showSaveDialog(javafx.stage.Window.getWindows().get(0));
        if (file != null) {
            try {
                if (format.equals("PDF")) {
                    com.itextpdf.text.Document doc = new com.itextpdf.text.Document();
                    com.itextpdf.text.pdf.PdfWriter.getInstance(
                        doc, new java.io.FileOutputStream(file));
                    doc.open();
                    doc.add(new com.itextpdf.text.Paragraph("MediFlow Healthcare Platform"));
                    doc.add(new com.itextpdf.text.Paragraph("Rapport — " + username));
                    doc.add(new com.itextpdf.text.Paragraph(" "));
                    for (String line : result.split("\n")) {
                        doc.add(new com.itextpdf.text.Paragraph(line));
                    }
                    doc.close();
                } else {
                    java.nio.file.Files.writeString(file.toPath(), result);
                }
                output.appendText("Fichier sauvegardé : " + file.getAbsolutePath() + "\n");
            } catch (Exception ex) {
                output.appendText("ERREUR : " + ex.getMessage() + "\n");
            }
        }
    }

    /** Récupère la clé masquée sans faire crasher si la BDD est absente. */
    private String tryGetMaskedKey() {
        try {
            return loginController.getMaskedKey(subscriptionId);
        } catch (Exception e) {
            return null;
        }
    }

    private Button makeExportBtn(String text, String style, boolean enabled) {
        Button btn = new Button(text);
        btn.getStyleClass().add(style);
        btn.setDisable(!enabled);
        return btn;
    }

    private HBox rightItem(String label, String value) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("sidebar-subtitle");
        lbl.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Label val = new Label(value);
        val.getStyleClass().add(value.equals("Oui") || value.equals("Toujours")
            ? "success-label" : "muted-label");
        row.getChildren().addAll(lbl, val);
        return row;
    }
}
