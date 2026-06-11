package com.mediflow.client.app;

import com.mediflow.client.controller.AdminDashboardController;
import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;

/** Tableau de bord administrateur avec gestion des abonnements. */
public class AdminDashboardView {

    private final AdminDashboardController controller;
    private final MediFlowApp app;
    private ObservableList<Subscription> subscriptions;

    /** Constructeur. */
    public AdminDashboardView(AdminDashboardController controller, MediFlowApp app) {
        this.controller = controller;
        this.app = app;
    }

    /** Affiche le dashboard admin dans la scène existante. */
    public void show(Stage stage) {
        HBox root = new HBox();
        root.getStyleClass().add("dashboard-container");

        VBox sidebar = buildSidebar();

        VBox content = new VBox(16);
        content.getStyleClass().add("main-content");
        HBox.setHgrow(content, Priority.ALWAYS);

        Label title = new Label("Administration — Abonnements");
        title.getStyleClass().add("section-title");

        Button refreshBtn = new Button("Actualiser");
        refreshBtn.getStyleClass().add("btn-primary");
        refreshBtn.setOnAction(e -> refreshTable());

        TableView<Subscription> table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, refreshBtn, table);
        root.getChildren().addAll(sidebar, content);
        stage.getScene().setRoot(root);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        javafx.scene.image.Image logoImg =
            new javafx.scene.image.Image(getClass().getResourceAsStream("/logo.png"));
        javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(logoImg);
        logo.setFitWidth(80);
        logo.setPreserveRatio(true);

        Label appName = new Label("MediFlow");
        appName.getStyleClass().add("sidebar-title");
        Label role = new Label("Panel Admin");
        role.getStyleClass().add("badge-premium");
        Label hint = new Label("Les clés sont chiffrées\nen AES-256-GCM en BDD.");
        hint.getStyleClass().add("sidebar-subtitle");
        hint.setWrapText(true);

        Button logoutBtn = new Button("Deconnexion");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> app.showLoginScreen());

        Label spacer = new Label();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().addAll(logo, appName, role, new Separator(), hint, spacer, logoutBtn);
        return sidebar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Subscription> buildTable() {
        List<Subscription> data = controller.getAllSubscriptions();
        subscriptions = FXCollections.observableArrayList(data);

        TableView<Subscription> table = new TableView<>(subscriptions);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Subscription, String> colNom = new TableColumn<>("Nom / Tenant");
        colNom.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(cd.getValue().getTenantId()));

        TableColumn<Subscription, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(cd.getValue().getLevel().name()));

        TableColumn<Subscription, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(cd.getValue().getStatus().name()));

        TableColumn<Subscription, String> colExp = new TableColumn<>("Expiration");
        colExp.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getExpirationDate().toString()));

        TableColumn<Subscription, String> colQuota = new TableColumn<>("Quota");
        colQuota.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(
                String.valueOf(cd.getValue().getUsageCount())));

        TableColumn<Subscription, Void> colActions = new TableColumn<>("Actions");
        colActions.setMinWidth(340);
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnRevoquer = new Button("Révoquer");
            private final Button btnSuspendre = new Button("Suspend.");
            private final Button btnCle = new Button("Regen. Clé");
            private final HBox box = new HBox(5, btnModifier, btnRevoquer, btnSuspendre, btnCle);

            {
                box.setAlignment(Pos.CENTER);
                btnModifier.getStyleClass().add("btn-primary");
                btnRevoquer.getStyleClass().add("btn-danger");
                btnSuspendre.getStyleClass().add("btn-orange");
                btnCle.getStyleClass().add("btn-secondary");

                btnModifier.setOnAction(e -> {
                    Subscription sub = getTableView().getItems().get(getIndex());
                    askNewLevel(sub);
                });
                btnRevoquer.setOnAction(e -> {
                    Subscription sub = getTableView().getItems().get(getIndex());
                    controller.revoke(sub.getId());
                    refreshTable();
                });
                btnSuspendre.setOnAction(e -> {
                    Subscription sub = getTableView().getItems().get(getIndex());
                    if ("SUSPENDED".equals(sub.getStatus().name())) {
                        controller.reactivate(sub.getId());
                    } else {
                        controller.suspend(sub.getId());
                    }
                    refreshTable();
                });
                btnCle.setOnAction(e -> {
                    Subscription sub = getTableView().getItems().get(getIndex());
                    showRegenerateKeyDialog(sub);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(colNom, colType, colStatut, colExp, colQuota, colActions);
        return table;
    }

    private void askNewLevel(Subscription sub) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(sub.getLevel().name(),
            "TRIAL", "STANDARD", "PREMIUM");
        dialog.setTitle("Modifier le niveau");
        dialog.setHeaderText("Abonnement : " + sub.getTenantId());
        dialog.setContentText("Nouveau niveau :");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(choice -> {
            controller.upgradeLevel(sub.getId(), SubscriptionLevel.valueOf(choice));
            refreshTable();
        });
    }

    private void showRegenerateKeyDialog(Subscription sub) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Régénérer la clé");
        confirm.setHeaderText("Régénérer la clé pour : " + sub.getTenantId());
        confirm.setContentText("L'ancienne clé sera révoquée immédiatement.\nContinuer ?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String newKey = controller.regenerateKey(sub.getId());
            showKeyOnce(sub.getTenantId(), newKey);
        }
    }

    private void showKeyOnce(String tenant, String key) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Nouvelle clé générée");
        alert.setHeaderText("Clé d'accès pour : " + tenant);
        TextArea ta = new TextArea(key);
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setPrefRowCount(2);
        alert.getDialogPane().setContent(new VBox(8,
            new Label("Transmettez cette clé au tenant.\nElle ne sera plus affichée."),
            ta
        ));
        alert.showAndWait();
    }

    private void refreshTable() {
        if (subscriptions != null) {
            subscriptions.setAll(controller.getAllSubscriptions());
        }
    }
}
