package com.sprintforge.backend.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Contrainte Jakarta Bean Validation personnalisee : exige un mot de passe
 * d'au moins 8 caracteres avec une majuscule, un chiffre et un caractere special.
 * La logique de verification vit dans {@link StrongPasswordValidator}.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
public @interface StrongPassword {

    String message() default "Le mot de passe doit contenir au moins 8 caracteres, "
            + "une majuscule, un chiffre et un caractere special";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
