package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.model.ProjectModels.ProjectResponse;
import com.sprintforge.desktop.session.SessionManager;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Structure generale de l'application une fois connecte : bandeau superieur,
 * navigation laterale, zone de contenu centrale echangee selon l'onglet actif.
 * <p>
 * {@link #switchCenter(Node)} applique un fondu enchaine a chaque changement
 * de vue plutot qu'un {@code setCenter} brut : une transition animee, contrairement
 * aux etats de survol CSS, necessite du code Java (JavaFX ne propose pas
 * d'equivalent direct a la propriete CSS web {@code transition}).
 */
public class MainView extends BorderPane {

    private static final Duration FADE_DURATION = Duration.millis(180);

    private final ApiClient apiClient;
    private final ProjectListView projectListView;
    private final StatisticsView statisticsView;
    private final ProfileView profileView;

    public MainView(ApiClient apiClient, Runnable onLogout) {
        this.apiClient = apiClient;
        getStyleClass().add("main-view");

        this.projectListView = new ProjectListView(apiClient, this::showTaskBoard);
        this.statisticsView = new StatisticsView(apiClient);
        this.profileView = new ProfileView(apiClient);

        setTop(buildHeader(onLogout));
        setLeft(buildSidebar());
        setCenter(projectListView);
    }

    private HBox buildHeader(Runnable onLogout) {
        Label appName = new Label("SprintForge");
        appName.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("%s (%s)".formatted(
                SessionManager.getInstance().getUsername(), SessionManager.getInstance().getRole()));
        userLabel.getStyleClass().add("header-user");

        Button logoutButton = new Button("Deconnexion");
        logoutButton.getStyleClass().add("secondary-button");
        logoutButton.setOnAction(e -> onLogout.run());

        HBox header = new HBox(16, appName, spacer, userLabel, logoutButton);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        return header;
    }

    private VBox buildSidebar() {
        ToggleGroup navGroup = new ToggleGroup();

        ToggleButton projectsButton = new ToggleButton("Projets");
        projectsButton.setToggleGroup(navGroup);
        projectsButton.setSelected(true);
        projectsButton.setMaxWidth(Double.MAX_VALUE);
        projectsButton.getStyleClass().add("nav-button");
        projectsButton.setOnAction(e -> switchCenter(projectListView));

        ToggleButton statisticsButton = new ToggleButton("Statistiques");
        statisticsButton.setToggleGroup(navGroup);
        statisticsButton.setMaxWidth(Double.MAX_VALUE);
        statisticsButton.getStyleClass().add("nav-button");
        statisticsButton.setOnAction(e -> {
            statisticsView.refreshForCurrentProject();
            switchCenter(statisticsView);
        });

        ToggleButton profileButton = new ToggleButton("Mon profil");
        profileButton.setToggleGroup(navGroup);
        profileButton.setMaxWidth(Double.MAX_VALUE);
        profileButton.getStyleClass().add("nav-button");
        profileButton.setOnAction(e -> {
            profileView.refresh();
            switchCenter(profileView);
        });

        VBox sidebar = new VBox(6, projectsButton, statisticsButton, profileButton);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(20, 12, 20, 12));
        sidebar.setPrefWidth(180);
        return sidebar;
    }

    private void showTaskBoard(ProjectResponse project) {
        TaskBoardView taskBoardView = new TaskBoardView(apiClient, project, () -> switchCenter(projectListView));
        statisticsView.setCurrentProject(project);
        switchCenter(taskBoardView);
    }

    /** Remplace le contenu central avec un leger fondu enchaine plutot qu'un changement brut. */
    private void switchCenter(Node view) {
        view.setOpacity(0);
        setCenter(view);
        FadeTransition fade = new FadeTransition(FADE_DURATION, view);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}
