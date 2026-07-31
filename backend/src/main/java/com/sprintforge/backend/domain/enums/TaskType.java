package com.sprintforge.backend.domain.enums;

/**
 * Type concret d'une tache. Utilise par {@code TaskFactory} pour choisir quelle
 * sous-classe de {@code Task} instancier, et correspond exactement aux valeurs
 * de la colonne discriminante JPA ({@code @DiscriminatorValue}) des entites
 * {@code BugTask}, {@code FeatureTask} et {@code UserStoryTask}.
 */
public enum TaskType {
    BUG,
    FEATURE,
    USER_STORY
}
