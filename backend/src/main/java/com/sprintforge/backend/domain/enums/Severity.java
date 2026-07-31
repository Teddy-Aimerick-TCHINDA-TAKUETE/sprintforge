package com.sprintforge.backend.domain.enums;

/**
 * Gravite d'un bug (specifique a {@code BugTask}). Le poids alimente le calcul
 * du score d'effort dans {@code BugTask#computeEffortScore()}.
 */
public enum Severity {

    MINOR(1),
    MAJOR(2),
    CRITICAL(3),
    BLOCKER(5);

    private final int weight;

    Severity(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
