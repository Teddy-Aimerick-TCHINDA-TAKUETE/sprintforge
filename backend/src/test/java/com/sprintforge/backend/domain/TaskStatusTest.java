package com.sprintforge.backend.domain;

import com.sprintforge.backend.domain.enums.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifie la machine a etats portee par {@link TaskStatus}, en particulier
 * qu'aucune transition non prevue n'est jamais autorisee.
 */
class TaskStatusTest {

    @Test
    void todo_peutTransitionnerVersInProgressOuCancelled() {
        assertThat(TaskStatus.TODO.canTransitionTo(TaskStatus.IN_PROGRESS)).isTrue();
        assertThat(TaskStatus.TODO.canTransitionTo(TaskStatus.CANCELLED)).isTrue();
        assertThat(TaskStatus.TODO.canTransitionTo(TaskStatus.DONE)).isFalse();
        assertThat(TaskStatus.TODO.canTransitionTo(TaskStatus.IN_REVIEW)).isFalse();
    }

    @Test
    void inReview_peutRevenirEnInProgress_ouPasserEnDone() {
        assertThat(TaskStatus.IN_REVIEW.canTransitionTo(TaskStatus.DONE)).isTrue();
        assertThat(TaskStatus.IN_REVIEW.canTransitionTo(TaskStatus.IN_PROGRESS)).isTrue();
        assertThat(TaskStatus.IN_REVIEW.canTransitionTo(TaskStatus.TODO)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = TaskStatus.class, names = {"DONE", "CANCELLED"})
    void statutsTerminaux_nAutorisentAucuneTransition(TaskStatus terminal) {
        assertThat(terminal.isTerminal()).isTrue();
        assertThat(terminal.nextAllowedStatuses()).isEmpty();
    }

    @Test
    void aucuneTransitionVersSoiMeme() {
        for (TaskStatus status : TaskStatus.values()) {
            assertThat(status.canTransitionTo(status))
                    .as("%s ne devrait jamais s'autoriser lui-meme comme transition", status)
                    .isFalse();
        }
    }
}
