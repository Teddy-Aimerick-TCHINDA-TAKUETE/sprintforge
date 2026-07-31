package com.sprintforge.backend.domain.enums;

/**
 * Priorite metier d'une tache. Le poids associe permet de trier ou de comparer
 * des priorites sans dependre de l'ordre de declaration (fragile) ni de {@code name()}.
 */
public enum Priority {

    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isMoreUrgentThan(Priority other) {
        return this.weight > other.weight;
    }
}
