package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.client.ApiException;
import com.sprintforge.desktop.model.TaskModels.CommentResponse;
import com.sprintforge.desktop.model.TaskModels.CreateCommentRequest;
import com.sprintforge.desktop.model.TaskModels.TaskResponse;
import com.sprintforge.desktop.model.TaskModels.TaskStatus;
import com.sprintforge.desktop.model.TaskModels.UpdateTaskStatusRequest;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Fenetre de detail d'une tache : metadonnees completes, champs specifiques au
 * type, changement de statut, et fil de commentaires - equivalent JavaFX du
 * {@code TaskDetailModal} du client web, pour retrouver la parite entre les
 * deux interfaces.
 * <p>
 * Structure en petite classe controleur privee (plutot que des methodes
 * statiques passant beaucoup de parametres) : plus simple pour gerer l'etat
 * mutable (tache courante, liste de commentaires) au fil des rafraichissements
 * asynchrones.
 */
public final class TaskDetailDialog {

    private TaskDetailDialog() {
    }

    public static void show(ApiClient apiClient, Long taskId, Runnable onChanged) {
        new Controller(apiClient, taskId, onChanged).display();
    }

    private static final class Controller {

        private static final DateTimeFormatter DATE_FORMAT =
                DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(Locale.FRENCH);

        private final ApiClient apiClient;
        private final Long taskId;
        private final Runnable onChanged;

        private final Dialog<Void> dialog = new Dialog<>();
        private final VBox root = new VBox(14);
        private final VBox commentsBox = new VBox(10);
        private final TextArea newCommentArea = new TextArea();
        private final Label errorLabel = new Label();

        Controller(ApiClient apiClient, Long taskId, Runnable onChanged) {
            this.apiClient = apiClient;
            this.taskId = taskId;
            this.onChanged = onChanged;
        }

        void display() {
            dialog.setTitle("Detail de la tache");
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.getDialogPane().setPrefSize(560, 620);

            root.setPadding(new Insets(4));
            root.getChildren().add(new Label("Chargement..."));

            ScrollPane scrollPane = new ScrollPane(root);
            scrollPane.setFitToWidth(true);
            dialog.getDialogPane().setContent(scrollPane);

            load();
            dialog.showAndWait();
        }

        private void load() {
            CompletableFuture<TaskResponse> taskFuture = CompletableFuture.supplyAsync(() -> apiClient.get(
                    "/api/tasks/" + taskId,
                    apiClient.mapper().getTypeFactory().constructType(TaskResponse.class),
                    true));

            CompletableFuture<List<CommentResponse>> commentsFuture = fetchComments();

            taskFuture.thenCombine(commentsFuture, this::renderContent)
                    .exceptionally(error -> {
                        Platform.runLater(() -> {
                            root.getChildren().setAll(new Label("Erreur : " + describeError(error)));
                        });
                        return null;
                    });
        }

        private CompletableFuture<List<CommentResponse>> fetchComments() {
            return CompletableFuture.supplyAsync(() -> apiClient.<List<CommentResponse>>get(
                    "/api/tasks/" + taskId + "/comments",
                    apiClient.mapper().getTypeFactory().constructCollectionType(List.class, CommentResponse.class),
                    true));
        }

        /** Construit tout le contenu de la fenetre une fois la tache et les commentaires recuperes. */
        private Void renderContent(TaskResponse task, List<CommentResponse> comments) {
            Platform.runLater(() -> {
                root.getChildren().clear();

                Label title = new Label(task.title());
                title.setFont(Font.font(null, FontWeight.BOLD, 17));
                title.setWrapText(true);
                root.getChildren().add(title);

                if (task.description() != null && !task.description().isBlank()) {
                    Label description = new Label(task.description());
                    description.setWrapText(true);
                    description.getStyleClass().add("card-meta");
                    root.getChildren().add(description);
                }

                root.getChildren().add(buildMetadataGrid(task));
                root.getChildren().addAll(buildExtraFields(task));

                root.getChildren().add(errorLabel);
                errorLabel.getStyleClass().add("status-label");

                root.getChildren().add(buildCommentsSection());
                renderComments(comments);
            });
            return null;
        }

        private GridPane buildMetadataGrid(TaskResponse task) {
            GridPane grid = new GridPane();
            grid.setHgap(24);
            grid.setVgap(8);
            grid.setPadding(new Insets(8, 0, 8, 0));

            ChoiceBox<TaskStatus> statusChoice = new ChoiceBox<>();
            statusChoice.getItems().addAll(Arrays.asList(TaskStatus.values()));
            statusChoice.setValue(task.status());
            statusChoice.setOnAction(e -> {
                if (statusChoice.getValue() != task.status()) {
                    changeStatus(statusChoice.getValue());
                }
            });

            int row = 0;
            grid.addRow(row++, boldLabel("Statut"), statusChoice);
            grid.addRow(row++, boldLabel("Priorite"), new Label(task.priority().toString()));
            grid.addRow(row++, boldLabel("Effort"), new Label(String.valueOf(task.effortScore())));
            grid.addRow(row++, boldLabel("Assigne a"),
                    new Label(task.assigneeUsername() != null ? task.assigneeUsername() : "Non assigne"));
            grid.addRow(row++, boldLabel("Cree le"), new Label(DATE_FORMAT.format(task.createdAt())));
            grid.addRow(row, boldLabel("Mis a jour le"), new Label(DATE_FORMAT.format(task.updatedAt())));

            return grid;
        }

        private List<Label> buildExtraFields(TaskResponse task) {
            var extra = task.extraFields();
            return switch (task.type()) {
                case "BUG" -> List.of(
                        boldLabel("Severite : " + extra.getOrDefault("severity", "?")),
                        wrapLabel("Etapes de reproduction : " + extra.getOrDefault("stepsToReproduce", "(aucune)")));
                case "FEATURE" -> List.of(boldLabel("Valeur business : " + extra.getOrDefault("businessValue", "?") + " / 10"));
                case "USER_STORY" -> List.of(
                        boldLabel("Points d'histoire : " + extra.getOrDefault("storyPoints", "?")),
                        wrapLabel("Criteres d'acceptation : " + extra.getOrDefault("acceptanceCriteria", "(aucun)")));
                default -> List.of();
            };
        }

        private VBox buildCommentsSection() {
            VBox section = new VBox(10);
            section.setPadding(new Insets(12, 0, 0, 0));

            Label heading = new Label("Commentaires");
            heading.setFont(Font.font(null, FontWeight.BOLD, 13));
            section.getChildren().add(heading);

            commentsBox.getChildren().clear();
            section.getChildren().add(commentsBox);

            newCommentArea.setPromptText("Ajouter un commentaire...");
            newCommentArea.setPrefRowCount(2);

            Button submitButton = new Button("Commenter");
            submitButton.getStyleClass().add("primary-button");
            submitButton.setOnAction(e -> submitComment());

            section.getChildren().addAll(newCommentArea, submitButton);
            return section;
        }

        private void renderComments(List<CommentResponse> comments) {
            commentsBox.getChildren().clear();
            if (comments.isEmpty()) {
                commentsBox.getChildren().add(new Label("Aucun commentaire pour l'instant."));
                return;
            }
            for (CommentResponse comment : comments) {
                VBox card = new VBox(2);
                card.getStyleClass().add("board-column");
                card.setPadding(new Insets(8));

                Label header = new Label(comment.authorUsername() + "  -  " + DATE_FORMAT.format(comment.createdAt()));
                header.getStyleClass().add("card-meta");
                Label content = new Label(comment.content());
                content.setWrapText(true);

                card.getChildren().addAll(header, content);
                commentsBox.getChildren().add(card);
            }
        }

        private void changeStatus(TaskStatus newStatus) {
            CompletableFuture
                    .supplyAsync(() -> apiClient.patch(
                            "/api/tasks/" + taskId + "/status",
                            new UpdateTaskStatusRequest(newStatus),
                            apiClient.mapper().getTypeFactory().constructType(TaskResponse.class),
                            true))
                    .whenComplete((updated, error) -> Platform.runLater(() -> {
                        if (error != null) {
                            errorLabel.setText(describeError(error));
                        } else {
                            errorLabel.setText("");
                        }
                        onChanged.run();
                    }));
        }

        private void submitComment() {
            String content = newCommentArea.getText().trim();
            if (content.isEmpty()) {
                return;
            }
            CompletableFuture
                    .supplyAsync(() -> apiClient.post(
                            "/api/tasks/" + taskId + "/comments",
                            new CreateCommentRequest(content),
                            apiClient.mapper().getTypeFactory().constructType(CommentResponse.class),
                            true))
                    .whenComplete((created, error) -> Platform.runLater(() -> {
                        if (error != null) {
                            new Alert(Alert.AlertType.ERROR, describeError(error), ButtonType.OK).showAndWait();
                            return;
                        }
                        newCommentArea.clear();
                        fetchComments().thenAccept(comments -> Platform.runLater(() -> renderComments(comments)));
                        onChanged.run();
                    }));
        }

        private Label boldLabel(String text) {
            Label label = new Label(text);
            label.getStyleClass().add("card-title");
            return label;
        }

        private Label wrapLabel(String text) {
            Label label = new Label(text);
            label.setWrapText(true);
            return label;
        }

        private String describeError(Throwable error) {
            Throwable cause = error.getCause() != null ? error.getCause() : error;
            return cause instanceof ApiException apiException ? apiException.getMessage() : cause.getMessage();
        }
    }
}
