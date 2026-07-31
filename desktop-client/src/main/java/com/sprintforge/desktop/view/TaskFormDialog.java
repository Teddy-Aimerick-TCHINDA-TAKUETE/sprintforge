package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.client.ApiException;
import com.sprintforge.desktop.model.ProjectModels.ProjectResponse;
import com.sprintforge.desktop.model.TaskModels.CreateTaskRequest;
import com.sprintforge.desktop.model.TaskModels.Priority;
import com.sprintforge.desktop.model.TaskModels.Severity;
import com.sprintforge.desktop.model.TaskModels.TaskResponse;
import com.sprintforge.desktop.model.TaskModels.TaskType;
import com.sprintforge.desktop.model.UserModels.UserResponse;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Boite de dialogue de creation de tache. Les champs specifiques (severite,
 * valeur business, points d'histoire...) s'affichent ou se masquent selon le
 * {@link TaskType} choisi, en miroir cote UI du polymorphisme applique cote
 * serveur par {@code TaskFactory}.
 */
public final class TaskFormDialog {

    private TaskFormDialog() {
    }

    public static void show(ApiClient apiClient, ProjectResponse project, Runnable onCreated) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle tache - " + project.name());
        dialog.getDialogPane().setPrefWidth(460);

        TextField titleField = new TextField();
        titleField.setPromptText("Titre");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(2);

        ChoiceBox<TaskType> typeChoice = new ChoiceBox<>();
        typeChoice.getItems().addAll(TaskType.BUG, TaskType.FEATURE, TaskType.USER_STORY);
        typeChoice.setValue(TaskType.USER_STORY);

        ChoiceBox<Priority> priorityChoice = new ChoiceBox<>();
        priorityChoice.getItems().addAll(Priority.values());
        priorityChoice.setValue(Priority.MEDIUM);

        ChoiceBox<UserResponse> assigneeChoice = new ChoiceBox<>();
        assigneeChoice.setPromptText("Non assigne");
        loadAssignees(apiClient, assigneeChoice);

        // --- Champs specifiques BUG ---
        ChoiceBox<Severity> severityChoice = new ChoiceBox<>();
        severityChoice.getItems().addAll(Severity.values());
        severityChoice.setValue(Severity.MINOR);
        TextArea stepsArea = new TextArea();
        stepsArea.setPromptText("Etapes de reproduction");
        stepsArea.setPrefRowCount(2);
        VBox bugFields = new VBox(8, new Label("Severite"), severityChoice, new Label("Etapes de reproduction"), stepsArea);

        // --- Champ specifique FEATURE ---
        Spinner<Integer> businessValueSpinner = new Spinner<>(1, 10, 5);
        businessValueSpinner.setEditable(true);
        VBox featureFields = new VBox(8, new Label("Valeur business (1-10)"), businessValueSpinner);

        // --- Champs specifiques USER_STORY ---
        ChoiceBox<Integer> storyPointsChoice = new ChoiceBox<>();
        storyPointsChoice.getItems().addAll(1, 2, 3, 5, 8, 13);
        storyPointsChoice.setValue(3);
        TextArea criteriaArea = new TextArea();
        criteriaArea.setPromptText("Criteres d'acceptation");
        criteriaArea.setPrefRowCount(2);
        VBox storyFields = new VBox(8, new Label("Points d'histoire"), storyPointsChoice,
                new Label("Criteres d'acceptation"), criteriaArea);

        VBox specificFieldsContainer = new VBox(8);
        Runnable updateSpecificFields = () -> {
            specificFieldsContainer.getChildren().setAll(switch (typeChoice.getValue()) {
                case BUG -> List.of(bugFields);
                case FEATURE -> List.of(featureFields);
                case USER_STORY -> List.of(storyFields);
            });
        };
        typeChoice.setOnAction(e -> updateSpecificFields.run());
        updateSpecificFields.run();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        int row = 0;
        grid.addRow(row++, new Label("Titre"), titleField);
        grid.addRow(row++, new Label("Description"), descriptionArea);
        grid.addRow(row++, new Label("Type"), typeChoice);
        grid.addRow(row++, new Label("Priorite"), priorityChoice);
        grid.addRow(row++, new Label("Assigne a"), assigneeChoice);
        grid.add(specificFieldsContainer, 0, row, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);

        dialog.showAndWait().filter(bt -> bt == ButtonType.OK).ifPresent(bt -> {
            CreateTaskRequest request = new CreateTaskRequest(
                    titleField.getText().trim(),
                    descriptionArea.getText().trim(),
                    project.id(),
                    assigneeChoice.getValue() != null ? assigneeChoice.getValue().username() : null,
                    typeChoice.getValue(),
                    priorityChoice.getValue(),
                    typeChoice.getValue() == TaskType.BUG ? severityChoice.getValue() : null,
                    typeChoice.getValue() == TaskType.BUG ? stepsArea.getText().trim() : null,
                    typeChoice.getValue() == TaskType.FEATURE ? businessValueSpinner.getValue() : null,
                    typeChoice.getValue() == TaskType.USER_STORY ? storyPointsChoice.getValue() : null,
                    typeChoice.getValue() == TaskType.USER_STORY ? criteriaArea.getText().trim() : null
            );
            submit(apiClient, request, onCreated);
        });
    }

    private static void loadAssignees(ApiClient apiClient, ChoiceBox<UserResponse> assigneeChoice) {
        CompletableFuture
                .supplyAsync(() -> apiClient.<List<UserResponse>>get(
                        "/api/users",
                        apiClient.mapper().getTypeFactory().constructCollectionType(List.class, UserResponse.class),
                        true))
                .whenComplete((users, error) -> Platform.runLater(() -> {
                    if (error == null) {
                        assigneeChoice.getItems().addAll(users);
                    }
                }));
    }

    private static void submit(ApiClient apiClient, CreateTaskRequest request, Runnable onCreated) {
        if (request.title().isEmpty()) {
            return;
        }
        CompletableFuture
                .supplyAsync(() -> apiClient.post(
                        "/api/tasks",
                        request,
                        apiClient.mapper().getTypeFactory().constructType(TaskResponse.class),
                        true))
                .whenComplete((created, error) -> Platform.runLater(() -> {
                    if (error != null) {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;
                        String message = cause instanceof ApiException apiException
                                ? apiException.getMessage() : cause.getMessage();
                        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).showAndWait();
                    } else {
                        onCreated.run();
                    }
                }));
    }
}
