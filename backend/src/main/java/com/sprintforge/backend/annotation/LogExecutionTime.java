package com.sprintforge.backend.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation personnalisee marquant une methode dont le temps d'execution doit
 * etre journalise. Traitee a l'execution par {@link LogExecutionTimeAspect} via
 * Spring AOP : {@code @Retention(RUNTIME)} est indispensable pour qu'elle reste
 * visible par reflexion au moment ou l'aspect intercepte l'appel.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecutionTime {

    /** Libelle affiche dans les logs ; si vide, la signature de la methode est utilisee. */
    String value() default "";
}
