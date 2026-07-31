package com.sprintforge.desktop.client;

/**
 * Exception non verifiee levee par {@link ApiClient} pour toute reponse HTTP
 * en erreur ou tout probleme reseau. {@link ApiClient} attrape volontairement
 * les exceptions VERIFIEES du JDK ({@code IOException}, {@code InterruptedException})
 * et les enveloppe ici : l'appelant (couche vue) n'a besoin de connaitre qu'un
 * seul type d'echec.
 */
public class ApiException extends RuntimeException {

    private final int statusCode;

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ApiException(String message, int statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
