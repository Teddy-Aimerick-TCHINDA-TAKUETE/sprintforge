package com.sprintforge.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Point d'entree de l'API SprintForge.
 * <p>
 * {@code @EnableJpaAuditing} active le remplissage automatique de
 * {@code createdAt}/{@code updatedAt} sur {@code BaseEntity} via
 * {@code @CreatedDate}/{@code @LastModifiedDate}.
 */
@SpringBootApplication
@EnableJpaAuditing
public class SprintForgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SprintForgeApplication.class, args);
    }
}
