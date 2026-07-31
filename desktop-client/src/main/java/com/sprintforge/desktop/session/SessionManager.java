package com.sprintforge.desktop.session;

/**
 * Detient l'etat de la session utilisateur courante (jeton JWT, identite).
 * <p>
 * Implemente en Singleton classique (constructeur prive + instance statique
 * finale) : une seule session active a la fois dans l'application, accessible
 * depuis n'importe quelle vue sans avoir a la faire transiter en parametre
 * de constructeur en constructeur.
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private String token;
    private String username;
    private String role;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void startSession(String token, String username, String role) {
        this.token = token;
        this.username = username;
        this.role = role;
    }

    public void clear() {
        this.token = null;
        this.username = null;
        this.role = null;
    }

    public boolean isAuthenticated() {
        return token != null;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isManagerOrAdmin() {
        return "ADMIN".equals(role) || "MANAGER".equals(role);
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}
