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
 * Besoin utilisateur exprime a la maniere Scrum, estime en points (suite de
 * Fibonacci : 1, 2, 3, 5, 8, 13...). L'effort correspond directement aux points,
 * conformement a la pratique agile standard.
 */
@Entity
@DiscriminatorValue("USER_STORY")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class UserStoryTask extends Task {

    @Column(name = "story_points")
    private Integer storyPoints;

    @Column(name = "acceptance_criteria", length = 2000)
    private String acceptanceCriteria;

    @Override
    public String getTaskType() {
        return "USER_STORY";
    }

    @Override
    public int computeEffortScore() {
        return storyPoints != null ? storyPoints : 3;
    }
}
