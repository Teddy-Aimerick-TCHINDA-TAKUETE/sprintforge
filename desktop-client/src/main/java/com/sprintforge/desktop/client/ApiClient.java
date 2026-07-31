package com.sprintforge.desktop.client;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sprintforge.desktop.session.SessionManager;
import com.sprintforge.desktop.util.JsonUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/**
 * Client HTTP "brut" (aucun framework) vers l'API SprintForge : {@link HttpClient}
 * du JDK (java.net.http, Java 11+), authentification par en-tete {@code Authorization: Bearer},
 * (de)serialisation Jackson. Volontairement independant de Spring : demontrer que la
 * programmation reseau ne necessite pas de framework est un objectif a part entiere
 * de ce module.
 * <p>
 * Les methodes sont synchrones et propagent {@link ApiException} (non verifiee) ;
 * c'est la couche appelante (les vues) qui choisit de les executer via
 * {@link java.util.concurrent.CompletableFuture#supplyAsync} pour ne jamais bloquer
 * le thread d'interface graphique JavaFX.
 */
public class ApiClient {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public ApiClient() {
        this(System.getProperty("sprintforge.api.url", DEFAULT_BASE_URL));
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
        this.mapper = JsonUtil.mapper();
    }

    public <T> T get(String path, JavaType responseType, boolean authenticated) {
        return send("GET", path, null, responseType, authenticated);
    }

    public <T> T post(String path, Object body, JavaType responseType, boolean authenticated) {
        return send("POST", path, body, responseType, authenticated);
    }

    public <T> T patch(String path, Object body, JavaType responseType, boolean authenticated) {
        return send("PATCH", path, body, responseType, authenticated);
    }

    public void delete(String path, boolean authenticated) {
        send("DELETE", path, null, null, authenticated);
    }

    public ObjectMapper mapper() {
        return mapper;
    }

    private <T> T send(String method, String path, Object body, JavaType responseType, boolean authenticated) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");

            if (authenticated && SessionManager.getInstance().isAuthenticated()) {
                builder.header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
            }

            HttpRequest.BodyPublisher publisher = body != null
                    ? BodyPublishers.ofString(mapper.writeValueAsString(body))
                    : BodyPublishers.noBody();
            builder.method(method, publisher);

            HttpResponse<String> response = httpClient.send(builder.build(), BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return responseType == null ? null : extractData(response.body(), responseType);
            }
            throw new ApiException(extractErrorMessage(response.body()), response.statusCode());

        } catch (IOException e) {
            throw new ApiException("Impossible de contacter le serveur : " + e.getMessage(), -1, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Requete interrompue", -1, e);
        }
    }

    /** Extrait le champ "data" de l'enveloppe {@code ApiResponse<T>} renvoyee par le backend. */
    @SuppressWarnings("unchecked")
    private <T> T extractData(String rawBody, JavaType targetType) {
        try {
            JsonNode root = mapper.readTree(rawBody);
            JsonNode dataNode = root.get("data");
            if (dataNode == null || dataNode.isNull()) {
                return null;
            }
            return (T) mapper.convertValue(dataNode, targetType);
        } catch (Exception e) {
            throw new ApiException("Reponse du serveur illisible : " + e.getMessage(), -1, e);
        }
    }

    private String extractErrorMessage(String rawBody) {
        try {
            JsonNode root = mapper.readTree(rawBody);
            if (root.has("message")) {
                return root.get("message").asText();
            }
            return "Erreur inconnue (reponse : %s)".formatted(rawBody);
        } catch (Exception e) {
            return "Erreur inconnue";
        }
    }
}
