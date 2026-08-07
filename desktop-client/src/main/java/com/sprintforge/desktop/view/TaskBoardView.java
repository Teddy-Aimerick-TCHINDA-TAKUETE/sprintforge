package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.client.ApiException;
import com.sprintforge.desktop.model.ProjectModels.ProjectResponse;
import com.sprintforge.desktop.model.TaskModels.TaskResponse;
import com.sprintforge.desktop.model.TaskModels.TaskStatus;
import com.sprintforge.desktop.model.TaskModels.UpdateTaskStatusRequest;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Tableau Kanban d'un projet : une colonne par {@link TaskStatus}. Le client ne
 * duplique pas la logique de la machine a etats du backend - chaque colonne
 * propose tous les statuts possibles, et c'est le serveur qui refuse une
 * transition invalide (l'erreur 409 est alors affichee telle quelle).
 */
public class TaskBoardView extends VBox {

    private final ApiClient apiClient;
    private final ProjectResponse project;
    private final Runnable onBack;
    private final HBox columnsContainer = new HBox(16);

    public TaskBoardView(ApiClient apiClient, ProjectResponse project, Runnable onBack) {
        this.apiClient = apiClient;
        this.project = project;
        this.onBack = onBack;
        buildUi();
        refresh();
    }

    private void buildUi() {
        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Button backButton = new Button("< Projets");
        backButton.getStyleClass().add("secondary-button");
        backButton.setOnAction(e -> onBack.run());

        Label title = new Label(project.name());
        title.getStyleClass().add("view-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newTaskButton = new Button("+ Nouvelle tache");
        newTaskButton.getStyleClass().add("primary-button");
        newTaskButton.setOnAction(e -> openCreateDialog());

        HBox toolbar = new HBox(12, backButton, title, spacer, newTaskButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        columnsContainer.setFillHeight(true);
        ScrollPane scrollPane = new ScrollPane(columnsContainer);
        scrollPane.setFitToHeight(true);
        scrollPane.getStyleClass().add("board-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(toolbar, scrollPane);
    }

    private void openCreateDialog() {
        TaskFormDialog.show(apiClient, project, () -> refresh());
    }

    public void refresh() {
        CompletableFuture
                .supplyAsync(() -> apiClient.<List<TaskResponse>>get(
                        "/api/tasks?projectId=" + project.id(),
                        apiClient.mapper().getTypeFactory().constructCollectionType(List.class, TaskResponse.class),
                        true))
                .whenComplete((tasks, error) -> Platform.runLater(() -> {
                    if (error == null) {
                        renderColumns(tasks);
                    } else {
                        showError(error);
                    }
                }));
    }

    private void renderColumns(List<TaskResponse> tasks) {
        columnsContainer.getChildren().clear();
        for (TaskStatus status : TaskStatus.values()) {
            columnsContainer.getChildren().add(buildColumn(status, tasks.stream()
                    .filter(t -> t.status() == status)
                    .toList()));
        }
    }

    private VBox buildColumn(TaskStatus status, List<TaskResponse> tasksForStatus) {
        Label header = new Label("%s (%d)".formatted(frenchLabel(status), tasksForStatus.size()));
        header.getStyleClass().add("column-header");

        VBox cardsBox = new VBox(10);
        cardsBox.getStyleClass().add("column-cards");
        tasksForStatus.forEach(task -> cardsBox.getChildren().add(buildCard(task)));

        VBox column = new VBox(10, header, cardsBox);
        column.getStyleClass().add("board-column");
        column.setPrefWidth(240);
        column.setMinWidth(220);
        return column;
    }

    private VBox buildCard(TaskResponse task) {
        Label typeLabel = new Label(frenchType(task.type()));
        typeLabel.getStyleClass().addAll("badge", "badge-" + task.type().toLowerCase());

        Label titleLabel = new Label(task.title());
        titleLabel.getStyleClass().add("card-title");
        titleLabel.setWrapText(true);

        Label metaLabel = new Label("Priorite : %s | Effort : %d".formatted(task.priority(), task.effortScore()));
        metaLabel.getStyleClass().add("card-meta");

        Label assigneeLabel = new Label(task.assigneeUsername() != null
                ? "Assigne a " + task.assigneeUsername() : "Non assigne");
        assigneeLabel.getStyleClass().add("card-meta");

        Label extraLabel = new Label(describeExtraFields(task));
        extraLabel.getStyleClass().add("card-meta");
        extraLabel.setWrapText(true);

        ChoiceBox<TaskStatus> statusChoice = new ChoiceBox<>();
        statusChoice.getItems().addAll(Arrays.asList(TaskStatus.values()));
        statusChoice.setValue(task.status());
        statusChoice.getStyleClass().add("status-choice");
        statusChoice.setOnAction(e -> {
            TaskStatus newStatus = statusChoice.getValue();
            if (newStatus != task.status()) {
                changeStatus(task, newStatus);
            }
        });

        Hyperlink detailLink = new Hyperlink("Voir le detail & commentaires");
        detailLink.setOnAction(e -> TaskDetailDialog.show(apiClient, task.id(), this::refresh));

        VBox card = new VBox(6, typeLabel, titleLabel, metaLabel, assigneeLabel, extraLabel, statusChoice, detailLink);
        card.getStyleClass().add("task-card");
        return card;
    }

    /**
     * Traduit la {@code Map<String, Object>} generique {@code extraFields} en une
     * ligne lisible, specifique au type de la tache - cote client, faute de
     * sous-classes typees, c'est une {@code Map} generique qu'on interprete ici.
     */
    private String describeExtraFields(TaskResponse task) {
        var extra = task.extraFields();
        return switch (task.type()) {
            case "BUG" -> "Severite : %s".formatted(extra.getOrDefault("severity", "?"));
            case "FEATURE" -> "Valeur business : %s/10".formatted(extra.getOrDefault("businessValue", "?"));
            case "USER_STORY" -> "Points : %s".formatted(extra.getOrDefault("storyPoints", "?"));
            default -> "";
        };
    }

    private void changeStatus(TaskResponse task, TaskStatus newStatus) {
        CompletableFuture
                .supplyAsync(() -> apiClient.patch(
                        "/api/tasks/%d/status".formatted(task.id()),
                        new UpdateTaskStatusRequest(newStatus),
                        apiClient.mapper().getTypeFactory().constructType(TaskResponse.class),
                        true))
                .whenComplete((updated, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        showError(error);
                    }
                    refresh(); // refait le rendu dans tous les cas pour rester coherent avec le serveur
                }));
    }

    private void showError(Throwable error) {
        Throwable cause = error.getCause() != null ? error.getCause() : error;
        String message = cause instanceof ApiException apiException ? apiException.getMessage() : cause.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Transition refusee par le serveur");
        alert.showAndWait();
    }

    private String frenchLabel(TaskStatus status) {
        return switch (status) {
            case TODO -> "A faire";
            case IN_PROGRESS -> "En cours";
            case IN_REVIEW -> "En revue";
            case DONE -> "Termine";
            case CANCELLED -> "Annule";
        };
    }

    private String frenchType(String type) {
        return switch (type) {
            case "BUG" -> "Bug";
            case "FEATURE" -> "Fonctionnalite";
            case "USER_STORY" -> "User Story";
            default -> type;
        };
    }
}
