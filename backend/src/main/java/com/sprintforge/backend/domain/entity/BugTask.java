package com.sprintforge.backend.domain.entity;

import com.sprintforge.backend.domain.enums.Severity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Anomalie a corriger. Le score d'effort est simplement proportionnel a la
 * gravite : un {@link Severity#BLOCKER} pese plus lourd qu'un correctif mineur.
 */
@Entity
@DiscriminatorValue("BUG")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BugTask extends Task {

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private Severity severity = Severity.MINOR;

    @Column(name = "steps_to_reproduce", length = 3000)
    private String stepsToReproduce;

    @Override
    public String getTaskType() {
        return "BUG";
    }

    @Override
    public int computeEffortScore() {
        return severity.getWeight() * 2;
    }
}
