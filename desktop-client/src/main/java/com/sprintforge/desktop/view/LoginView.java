package com.sprintforge.desktop.view;

import com.sprintforge.desktop.client.ApiClient;
import com.sprintforge.desktop.client.ApiException;
import com.sprintforge.desktop.model.AuthModels.AuthResponse;
import com.sprintforge.desktop.model.AuthModels.LoginRequest;
import com.sprintforge.desktop.model.AuthModels.RegisterRequest;
import com.sprintforge.desktop.session.SessionManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Ecran de connexion / inscription. Chaque appel reseau est lance via
 * {@link CompletableFuture#supplyAsync} puis ramene sur le thread JavaFX via
 * {@link Platform#runLater} : le thread d'interface graphique n'est jamais
 * bloque par une latence reseau, meme sur une connexion lente.
 */
public class LoginView extends VBox {

    private final ApiClient apiClient;
    private final Consumer<Void> onAuthenticated;

    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField emailField = new TextField();
    private final Label statusLabel = new Label();
    private final ProgressIndicator progressIndicator = new ProgressIndicator();
    private final Button primaryButton = new Button("Se connecter");
    private final Hyperlink toggleModeLink = new Hyperlink("Pas encore de compte ? Creez-en un");

    private boolean registerMode = false;

    public LoginView(ApiClient apiClient, Consumer<Void> onAuthenticated) {
        this.apiClient = apiClient;
        this.onAuthenticated = onAuthenticated;
        buildUi();
    }

    private void buildUi() {
        getStyleClass().add("login-view");
        setAlignment(Pos.CENTER);
        setSpacing(14);
        setPadding(new Insets(48));
        setMaxWidth(380);

        Label title = new Label("SprintForge");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Gestion de projets agiles");
        subtitle.getStyleClass().add("app-subtitle");

        usernameField.setPromptText("Nom d'utilisateur");
        passwordField.setPromptText("Mot de passe");
        emailField.setPromptText("Email");
        emailField.managedProperty().bind(emailField.visibleProperty());
        emailField.setVisible(false);

        progressIndicator.setVisible(false);
        progressIndicator.setMaxSize(24, 24);

        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);

        primaryButton.getStyleClass().add("primary-button");
        primaryButton.setMaxWidth(Double.MAX_VALUE);
        primaryButton.setOnAction(e -> handleSubmit());

        toggleModeLink.setOnAction(e -> toggleMode());

        Label hint = new Label("Comptes de demo : admin/Admin123!  manager/Manager123!  dev1/Devel123!");
        hint.getStyleClass().add("hint-label");
        hint.setWrapText(true);

        getChildren().addAll(title, subtitle, usernameField, emailField, passwordField,
                primaryButton, progressIndicator, statusLabel, toggleModeLink, hint);
    }

    private void toggleMode() {
        registerMode = !registerMode;
        emailField.setVisible(registerMode);
        primaryButton.setText(registerMode ? "Creer le compte" : "Se connecter");
        toggleModeLink.setText(registerMode ? "Deja un compte ? Connectez-vous" : "Pas encore de compte ? Creez-en un");
        statusLabel.setText("");
    }

    private void handleSubmit() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Veuillez renseigner tous les champs.");
            return;
        }

        setLoading(true);

        CompletableFuture<AuthResponse> future = registerMode
                ? CompletableFuture.supplyAsync(() -> apiClient.post(
                        "/api/auth/register",
                        new RegisterRequest(username, emailField.getText().trim(), password),
                        apiClient.mapper().getTypeFactory().constructType(AuthResponse.class),
                        false))
                : CompletableFuture.supplyAsync(() -> apiClient.post(
                        "/api/auth/login",
                        new LoginRequest(username, password),
                        apiClient.mapper().getTypeFactory().constructType(AuthResponse.class),
                        false));

        future.whenComplete((response, error) -> Platform.runLater(() -> {
            setLoading(false);
            if (error != null) {
                statusLabel.setText(describeError(error));
                return;
            }
            SessionManager.getInstance().startSession(response.accessToken(), response.username(), response.role());
            onAuthenticated.accept(null);
        }));
    }

    private String describeError(Throwable error) {
        Throwable cause = error.getCause() != null ? error.getCause() : error;
        if (cause instanceof ApiException apiException) {
            return apiException.getStatusCode() == 401
                    ? "Identifiants incorrects."
                    : apiException.getMessage();
        }
        return "Erreur inattendue : " + cause.getMessage();
    }

    private void setLoading(boolean loading) {
        progressIndicator.setVisible(loading);
        primaryButton.setDisable(loading);
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
        emailField.setDisable(loading);
    }
}
