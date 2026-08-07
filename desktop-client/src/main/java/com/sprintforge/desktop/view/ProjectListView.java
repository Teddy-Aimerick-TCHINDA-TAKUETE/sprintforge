package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.client.ApiException;
import com.sprintforge.desktop.model.ProjectModels.CreateProjectRequest;
import com.sprintforge.desktop.model.ProjectModels.ProjectResponse;
import com.sprintforge.desktop.model.TaskModels.TaskResponse;
import com.sprintforge.desktop.session.SessionManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Ecran d'accueil : tableau de bord (salutation + indicateurs rapides) suivi
 * de la liste des projets. Double-cliquer une ligne ouvre le tableau des
 * taches de ce projet ({@link TaskBoardView}) via le callback
 * {@code onProjectSelected}. Equivalent JavaFX de {@code ProjectsPage} cote web.
 */
public class ProjectListView extends VBox {

    private static final Set<String> TERMINAL_STATUSES = Set.of("DONE", "CANCELLED");

    private final ApiClient apiClient;
    private final Consumer<ProjectResponse> onProjectSelected;
    private final TableView<ProjectResponse> table = new TableView<>();
    private final ObservableList<ProjectResponse> projects = FXCollections.observableArrayList();
    private final HBox statsRow = new HBox(16);

    public ProjectListView(ApiClient apiClient, Consumer<ProjectResponse> onProjectSelected) {
        this.apiClient = apiClient;
        this.onProjectSelected = onProjectSelected;
        buildUi();
        refresh();
    }

    private void buildUi() {
        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label greeting = new Label("Bonjour, " + SessionManager.getInstance().getUsername());
        greeting.getStyleClass().add("view-title");
        Label subtitle = new Label("Vue d'ensemble de vos projets et de votre charge de travail.");
        subtitle.getStyleClass().add("hint-label");

        statsRow.setAlignment(Pos.CENTER_LEFT);

        Label sectionTitle = new Label("Projets");
        sectionTitle.getStyleClass().add("column-header");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newProjectButton = new Button("+ Nouveau projet");
        newProjectButton.getStyleClass().add("primary-button");
        newProjectButton.setOnAction(e -> openCreateDialog());

        HBox toolbar = new HBox(12, sectionTitle, spacer, newProjectButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        configureTable();
        table.setItems(projects);
        VBox.setVgrow(table, Priority.ALWAYS);

        Label hint = new Label("Double-cliquez un projet pour ouvrir son tableau de taches.");
        hint.getStyleClass().add("hint-label");

        getChildren().addAll(greeting, subtitle, statsRow, toolbar, table, hint);
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        TableColumn<ProjectResponse, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));
        nameCol.setPrefWidth(220);

        TableColumn<ProjectResponse, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().description() != null ? data.getValue().description() : ""));
        descCol.setPrefWidth(340);

        TableColumn<ProjectResponse, String> ownerCol = new TableColumn<>("Proprietaire");
        ownerCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().ownerUsername()));
        ownerCol.setPrefWidth(150);

        TableColumn<ProjectResponse, String> countCol = new TableColumn<>("Taches");
        countCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().taskCount())));
        countCol.setPrefWidth(80);

        table.getColumns().setAll(List.of(nameCol, descCol, ownerCol, countCol));
        table.setRowFactory((Callback<TableView<ProjectResponse>, TableRow<ProjectResponse>>) tv -> {
            TableRow<ProjectResponse> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    onProjectSelected.accept(row.getItem());
                }
            });
            return row;
        });
        table.setPlaceholder(new Label("Aucun projet pour l'instant. Creez-en un !"));
    }

    public void refresh() {
        CompletableFuture<List<ProjectResponse>> projectsFuture = CompletableFuture.supplyAsync(() -> apiClient.<List<ProjectResponse>>get(
                "/api/projects",
                apiClient.mapper().getTypeFactory().constructCollectionType(List.class, ProjectResponse.class),
                true));

        CompletableFuture<List<TaskResponse>> myTasksFuture = CompletableFuture.supplyAsync(() -> apiClient.<List<TaskResponse>>get(
                "/api/tasks/mine",
                apiClient.mapper().getTypeFactory().constructCollectionType(List.class, TaskResponse.class),
                true));

        CompletableFuture<Void> combined = projectsFuture.thenCombine(myTasksFuture, (projectList, myTasks) -> {
            Platform.runLater(() -> {
                projects.setAll(projectList);
                renderStats(projectList, myTasks);
            });
            return (Void) null;
        });
        combined.exceptionally(error -> {
            Platform.runLater(() -> showError(error));
            return null;
        });
    }

    private void renderStats(List<ProjectResponse> projectList, List<TaskResponse> myTasks) {
        long totalTasks = projectList.stream().mapToLong(ProjectResponse::taskCount).sum();
        long activeMine = myTasks.stream().filter(t -> !TERMINAL_STATUSES.contains(t.status().toString())).count();

        statsRow.getChildren().setAll(
                statCard("Projets", projectList.size()),
                statCard("Taches au total", totalTasks),
                statCard("Mes taches actives", activeMine));
    }

    private VBox statCard(String label, long value) {
        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.getStyleClass().add("stat-value");
        Label captionLabel = new Label(label);
        captionLabel.getStyleClass().add("card-meta");

        VBox card = new VBox(4, valueLabel, captionLabel);
        card.getStyleClass().add("board-column");
        card.setPadding(new Insets(14));
        card.setPrefWidth(160);
        return card;
    }

    private void openCreateDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouveau projet");
        dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());

        TextField nameField = new TextField();
        nameField.setPromptText("Nom du projet");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description (optionnelle)");
        descriptionArea.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Nom"), nameField);
        grid.addRow(1, new Label("Description"), descriptionArea);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.setResultConverter(buttonType -> buttonType);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            createProject(nameField.getText().trim(), descriptionArea.getText().trim());
        }
    }

    private void createProject(String name, String description) {
        if (name.isEmpty()) {
            return;
        }
        CompletableFuture
                .supplyAsync(() -> apiClient.post(
                        "/api/projects",
                        new CreateProjectRequest(name, description),
                        apiClient.mapper().getTypeFactory().constructType(ProjectResponse.class),
                        true))
                .whenComplete((created, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        showError(error);
                    } else {
                        refresh();
                    }
                }));
    }

    private void showError(Throwable error) {
        Throwable cause = error.getCause() != null ? error.getCause() : error;
        String message = cause instanceof ApiException apiException ? apiException.getMessage() : cause.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Une erreur est survenue");
        alert.showAndWait();
    }
}
