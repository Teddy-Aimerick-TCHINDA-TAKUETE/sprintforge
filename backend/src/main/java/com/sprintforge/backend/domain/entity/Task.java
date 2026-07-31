package com.sprintforge.backend.domain.entity;

import com.sprintforge.backend.domain.enums.Priority;
import com.sprintforge.backend.domain.enums.TaskStatus;
import com.sprintforge.backend.exception.InvalidStateTransitionException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Racine polymorphe de la hierarchie des taches.
 * <p>
 * {@code Task} est volontairement abstraite : une tache "generique" n'a pas de sens
 * metier, seules ses sous-classes concretes ({@link BugTask}, {@link FeatureTask},
 * {@link UserStoryTask}) le sont. La strategie JPA {@code SINGLE_TABLE} mappe toute
 * la hierarchie sur une seule table {@code tasks}, distinguee par la colonne
 * {@code task_type} - un choix simple et performant (pas de jointure) adapte au volume
 * de donnees d'une application de gestion de projets.
 * <p>
 * Deux methodes abstraites illustrent le polymorphisme :
 * <ul>
 *   <li>{@link #getTaskType()} : identifiant textuel du type concret ;</li>
 *   <li>{@link #computeEffortScore()} : chaque sous-type calcule sa propre estimation
 *   d'effort a partir de ses champs specifiques (severite, valeur metier, points).</li>
 * </ul>
 */
@Entity
@Table(name = "tasks")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "task_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@ToString(exclude = {"project", "comments"})
@EqualsAndHashCode(callSuper = true)
public abstract class Task extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TaskStatus status = TaskStatus.TODO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Priority priority = Priority.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

    /**
     * Fait transiter la tache vers un nouveau statut en respectant la machine a
     * etats portee par {@link TaskStatus}. Centraliser la regle ICI (et non dans
     * le service) garantit qu'aucun appelant ne peut la contourner.
     *
     * @throws InvalidStateTransitionException si la transition n'est pas autorisee
     */
    public void changeStatus(TaskStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new InvalidStateTransitionException(
                    "Transition invalide de %s vers %s pour la tache #%d".formatted(status, newStatus, getId()));
        }
        this.status = newStatus;
    }

    /** Identifiant textuel du type concret, egal a la valeur de la colonne discriminante. */
    public abstract String getTaskType();

    /** Score d'effort propre a chaque sous-type, utilise par les statistiques de charge. */
    public abstract int computeEffortScore();
}
