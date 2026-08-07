package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.model.TaskModels.TaskResponse;
import com.sprintforge.desktop.model.UserModels.UserResponse;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Vue "Mon profil" : identite de l'utilisateur connecte et ses taches
 * assignees, tous projets confondus - equivalent JavaFX de {@code ProfilePage}
 * cote web (meme repartition actives/terminees, meme reutilisation de
 * {@link TaskDetailDialog} au double-clic).
 */
public class ProfileView extends VBox {

    private static final Set<String> TERMINAL_STATUSES = Set.of("DONE", "CANCELLED");

    private final ApiClient apiClient;
    private final VBox contentBox = new VBox(20);

    public ProfileView(ApiClient apiClient) {
        this.apiClient = apiClient;
        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label("Mon profil");
        title.getStyleClass().add("view-title");

        contentBox.getChildren().add(new Label("Chargement..."));
        getChildren().addAll(title, contentBox);
    }

    public void refresh() {
        CompletableFuture<UserResponse> profileFuture = CompletableFuture.supplyAsync(() -> apiClient.get(
                "/api/users/me", apiClient.mapper().getTypeFactory().constructType(UserResponse.class), true));

        CompletableFuture<List<TaskResponse>> tasksFuture = CompletableFuture.supplyAsync(() -> apiClient.<List<TaskResponse>>get(
                "/api/tasks/mine", apiClient.mapper().getTypeFactory().constructCollectionType(List.class, TaskResponse.class), true));

        profileFuture.thenCombine(tasksFuture, this::render);
    }

    private Void render(UserResponse profile, List<TaskResponse> tasks) {
        Platform.runLater(() -> {
            contentBox.getChildren().clear();
            contentBox.getChildren().add(buildIdentityCard(profile));
            contentBox.getChildren().add(buildStatsRow(tasks));
            contentBox.getChildren().add(buildTasksTable(tasks));
        });
        return null;
    }

    private HBox buildIdentityCard(UserResponse profile) {
        Label avatar = new Label(initials(profile.username()));
        avatar.getStyleClass().add("avatar-circle");
        avatar.setMinSize(56, 56);
        avatar.setMaxSize(56, 56);
        avatar.setAlignment(Pos.CENTER);

        Label username = new Label(profile.username());
        username.getStyleClass().add("card-title");
        Label email = new Label(profile.email());
        email.getStyleClass().add("card-meta");
        Label role = new Label(profile.role());
        role.getStyleClass().addAll("badge", "badge-role");

        VBox textColumn = new VBox(4, username, email, role);
        HBox card = new HBox(16, avatar, textColumn);
        card.getStyleClass().add("board-column");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(16));
        return card;
    }

    private HBox buildStatsRow(List<TaskResponse> tasks) {
        long active = tasks.stream().filter(t -> !TERMINAL_STATUSES.contains(t.status().toString())).count();
        long done = tasks.stream().filter(t -> t.status().toString().equals("DONE")).count();

        HBox row = new HBox(16, statCard("Taches actives", active), statCard("Taches terminees", done),
                statCard("Total assigne", tasks.size()));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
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

    @SuppressWarnings("unchecked")
    private TableView<TaskResponse> buildTasksTable(List<TaskResponse> tasks) {
        TableView<TaskResponse> table = new TableView<>();
        table.setPlaceholder(new Label("Aucune tache ne vous est assignee pour l'instant."));
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPrefHeight(360);

        TableColumn<TaskResponse, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type()));
        typeCol.setPrefWidth(100);

        TableColumn<TaskResponse, String> titleCol = new TableColumn<>("Titre");
        titleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().title()));
        titleCol.setPrefWidth(260);

        TableColumn<TaskResponse, String> projectCol = new TableColumn<>("Projet");
        projectCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().projectName()));
        projectCol.setPrefWidth(200);

        TableColumn<TaskResponse, String> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status().toString()));
        statusCol.setPrefWidth(120);

        TableColumn<TaskResponse, String> priorityCol = new TableColumn<>("Priorite");
        priorityCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().priority().toString()));
        priorityCol.setPrefWidth(100);

        table.getColumns().setAll(List.of(typeCol, titleCol, projectCol, statusCol, priorityCol));
        table.getItems().setAll(tasks);

        table.setRowFactory((Callback<TableView<TaskResponse>, TableRow<TaskResponse>>) tv -> {
            TableRow<TaskResponse> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    TaskDetailDialog.show(apiClient, row.getItem().id(), this::refresh);
                }
            });
            return row;
        });

        return table;
    }

    private String initials(String username) {
        return username.length() >= 2 ? username.substring(0, 2).toUpperCase() : username.toUpperCase();
    }
}
