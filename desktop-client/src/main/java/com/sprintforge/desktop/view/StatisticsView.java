package com.sprintforge.desktop.view;

import java.util.concurrent.CompletableFuture;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.model.ProjectModels.ProjectResponse;
import com.sprintforge.desktop.model.TaskModels.TaskStatisticsResponse;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Visualise les statistiques d'un projet (calculees cote serveur via l'API
 * Stream, voir {@code StatisticsService}) sous forme de graphiques JavaFX.
 */
public class StatisticsView extends VBox {

    private final ApiClient apiClient;
    private final Label titleLabel = new Label("Statistiques");
    private final Label summaryLabel = new Label("Selectionnez un projet pour voir ses statistiques.");
    private final HBox chartsBox = new HBox(24);

    private ProjectResponse currentProject;

    public StatisticsView(ApiClient apiClient) {
        this.apiClient = apiClient;
        buildUi();
    }

    private void buildUi() {
        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        titleLabel.getStyleClass().add("view-title");
        summaryLabel.getStyleClass().add("hint-label");
        chartsBox.setFillHeight(true);
        VBox.setVgrow(chartsBox, Priority.ALWAYS);

        getChildren().addAll(titleLabel, summaryLabel, chartsBox);
    }

    public void setCurrentProject(ProjectResponse project) {
        this.currentProject = project;
    }

    public void refreshForCurrentProject() {
        if (currentProject == null) {
            return;
        }
        titleLabel.setText("Statistiques - " + currentProject.name());

        CompletableFuture
                .supplyAsync(() -> apiClient.get(
                        "/api/statistics/projects/" + currentProject.id(),
                        apiClient.mapper().getTypeFactory().constructType(TaskStatisticsResponse.class),
                        true))
                .whenComplete((stats, error) -> Platform.runLater(() -> {
                    if (error == null) {
                        render((TaskStatisticsResponse) stats);
                    } else {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;
                        String message = cause instanceof com.sprintforge.desktop.client.ApiException apiException
                                ? apiException.getMessage() : cause.getMessage();
                        summaryLabel.setText("Erreur : " + message);
                        new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, message,
                                javafx.scene.control.ButtonType.OK).showAndWait();
                    }
                }));
    }

    private void render(TaskStatisticsResponse stats) {
        summaryLabel.setText(("%d tache(s) au total | effort cumule : %d | temps moyen de resolution : %.1f h")
                .formatted(stats.totalTasks(), stats.totalEffortScore(), stats.averageResolutionTimeHours()));

        chartsBox.getChildren().setAll(buildStatusChart(stats), buildPriorityChart(stats), buildTopAssigneesBox(stats));
    }

    private BarChart<String, Number> buildStatusChart(TaskStatisticsResponse stats) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Repartition par statut");
        chart.setLegendVisible(false);
        chart.setAnimated(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        stats.countByStatus().forEach((status, count) -> series.getData().add(new XYChart.Data<>(status.name(), count)));
        chart.getData().add(series);
        return chart;
    }

    private PieChart buildPriorityChart(TaskStatisticsResponse stats) {
        PieChart chart = new PieChart(FXCollections.observableArrayList());
        chart.setTitle("Repartition par priorite");
        stats.countByPriority().forEach((priority, count) ->
                chart.getData().add(new PieChart.Data(priority.name() + " (" + count + ")", count)));
        return chart;
    }

    private VBox buildTopAssigneesBox(TaskStatisticsResponse stats) {
        VBox box = new VBox(8);
        box.getStyleClass().add("board-column");
        Label header = new Label("Top assignes");
        header.getStyleClass().add("column-header");
        box.getChildren().add(header);

        if (stats.topAssignees().isEmpty()) {
            box.getChildren().add(new Label("Aucune tache assignee."));
        } else {
            for (int i = 0; i < stats.topAssignees().size(); i++) {
                box.getChildren().add(new Label((i + 1) + ". " + stats.topAssignees().get(i)));
            }
        }
        return box;
    }
}
