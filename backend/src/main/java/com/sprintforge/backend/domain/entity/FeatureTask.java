package com.sprintforge.backend.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Nouvelle fonctionnalite. L'effort combine la valeur business declaree (1-10)
 * et le poids de la priorite : une fonctionnalite a forte valeur ET urgente
 * remonte mecaniquement en tete des statistiques de charge.
 */
@Entity
@DiscriminatorValue("FEATURE")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class FeatureTask extends Task {

    @Column(name = "business_value")
    private Integer businessValue;

    @Override
    public String getTaskType() {
        return "FEATURE";
    }

    @Override
    public int computeEffortScore() {
        int value = businessValue != null ? businessValue : 5;
        return value + getPriority().getWeight();
    }
}
