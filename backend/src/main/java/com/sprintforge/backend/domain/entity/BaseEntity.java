package com.sprintforge.backend.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

/**
 * Superclasse mappee commune a toutes les entites JPA du domaine.
 * <p>
 * Centralise l'identifiant technique, l'audit temporel (via Spring Data JPA
 * Auditing) et le verrouillage optimiste ({@code @Version}). Etre une classe
 * abstraite (et non une interface) permet de porter directement les colonnes
 * mappees : c'est la demonstration d'heritage la plus fondamentale du projet,
 * reprise par {@code User}, {@code Project}, {@code Task} et {@code Comment}.
 * <p>
 * {@code @SuperBuilder} est utilise ici (plutot que {@code @Builder}) car Lombok
 * exige que TOUTE la chaine d'heritage utilise la meme annotation de builder :
 * {@code Task} et ses sous-classes en heritent directement.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Verrouillage optimiste : evite d'ecraser silencieusement une modification concurrente. */
    @Version
    private Long version;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
