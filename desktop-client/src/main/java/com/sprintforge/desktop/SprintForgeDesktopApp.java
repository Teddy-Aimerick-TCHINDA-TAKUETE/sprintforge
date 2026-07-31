package com.sprintforge.desktop;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.session.SessionManager;
import com.sprintforge.desktop.view.LoginView;
import com.sprintforge.desktop.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Point d'entree du client bureau. Bascule entre {@link LoginView} et
 * {@link MainView} en changeant simplement la racine de la {@link Scene} -
 * approche plus legere qu'une gestion multi-fenetres pour une application
 * de ce perimetre.
 */
public class SprintForgeDesktopApp extends Application {

    private static final double WINDOW_WIDTH = 1100;
    private static final double WINDOW_HEIGHT = 720;

    private final ApiClient apiClient = new ApiClient();

    @Override
    public void start(Stage primaryStage) {
        LoginView loginView = new LoginView(apiClient, unused -> {});
        Scene scene = new Scene(loginView, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/styles.css")).toExternalForm());

        // Reconstruit la vue de connexion avec le vrai callback maintenant que la Scene existe.
        scene.setRoot(new LoginView(apiClient, unused -> showMainView(primaryStage, scene)));

        primaryStage.setTitle("SprintForge - Gestion de projets agiles");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private void showMainView(Stage primaryStage, Scene scene) {
        MainView mainView = new MainView(apiClient, () -> {
            SessionManager.getInstance().clear();
            scene.setRoot(new LoginView(apiClient, unused -> showMainView(primaryStage, scene)));
        });
        scene.setRoot(mainView);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
