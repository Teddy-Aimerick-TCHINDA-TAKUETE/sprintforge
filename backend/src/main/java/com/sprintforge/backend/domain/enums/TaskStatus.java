package com.sprintforge.backend.domain.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Statut d'une tache, modelise comme une veritable machine a etats.
 * <p>
 * Chaque constante fournit sa propre implementation de {@link #nextAllowedStatuses()}
 * (corps de constante specifique) : c'est l'enum lui-meme qui porte la regle metier
 * de transition, plutot qu'un {@code switch} externe facile a oublier de mettre a jour.
 */
public enum TaskStatus {

    TODO {
        @Override
        public Set<TaskStatus> nextAllowedStatuses() {
            return EnumSet.of(IN_PROGRESS, CANCELLED);
        }
    },
    IN_PROGRESS {
        @Override
        public Set<TaskStatus> nextAllowedStatuses() {
            return EnumSet.of(IN_REVIEW, TODO, CANCELLED);
        }
    },
    IN_REVIEW {
        @Override
        public Set<TaskStatus> nextAllowedStatuses() {
            return EnumSet.of(DONE, IN_PROGRESS, CANCELLED);
        }
    },
    DONE {
        @Override
        public Set<TaskStatus> nextAllowedStatuses() {
            return EnumSet.noneOf(TaskStatus.class);
        }
    },
    CANCELLED {
        @Override
        public Set<TaskStatus> nextAllowedStatuses() {
            return EnumSet.noneOf(TaskStatus.class);
        }
    };

    /** Ensemble des statuts vers lesquels une tache dans cet etat peut legalement transiter. */
    public abstract Set<TaskStatus> nextAllowedStatuses();

    public boolean canTransitionTo(TaskStatus target) {
        return nextAllowedStatuses().contains(target);
    }

    public boolean isTerminal() {
        return nextAllowedStatuses().isEmpty();
    }
}
