# SprintForge

**Plateforme de gestion de projets et de tâches agiles** — API REST sécurisée (Spring Boot 4.1) + client bureau (JavaFX), conteneurisée avec Docker, testée, documentée, et pensée comme un projet de fin de cycle ingénieur (Bac+5).

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen?logo=springboot)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?logo=java)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## Sommaire

- [Pourquoi ce projet](#pourquoi-ce-projet)
- [Architecture](#architecture)
- [Fonctionnalités](#fonctionnalités)
- [Ce que le projet démontre en Java](#ce-que-le-projet-démontre-en-java)
- [Stack technique](#stack-technique)
- [Démarrage rapide](#démarrage-rapide)
- [Comptes de démonstration](#comptes-de-démonstration)
- [API — aperçu des endpoints](#api--aperçu-des-endpoints)
- [Structure du dépôt](#structure-du-dépôt)
- [Tests](#tests)
- [Choix d'architecture assumés](#choix-darchitecture-assumés)
- [Pistes d'évolution](#pistes-dévolution)
- [Licence](#licence)

## Pourquoi ce projet

SprintForge n'est pas un exercice de cours : c'est une application complète, de bout en bout, construite pour démontrer une maîtrise réelle du langage Java et de son écosystème professionnel — pas seulement sa syntaxe. Elle sert de tableau de gestion de projets à la manière de Jira/Trello : projets, tâches typées (bugs, fonctionnalités, user stories), commentaires, statistiques d'avancement, rôles utilisateurs.

## Architecture

```mermaid
flowchart TB
    subgraph Clients
        JFX["Client bureau JavaFX"]
        SWG["Swagger UI / Postman"]
    end

    subgraph Docker["Docker Compose"]
        API["API REST Spring Boot 4.1<br/>JWT · JPA · AOP · Streams"]
        DB[("PostgreSQL 16")]
        API --> DB
    end

    JFX -->|HTTPS + Bearer JWT| API
    SWG -->|HTTPS + Bearer JWT| API

    GIT["Dépôt Git"] --> CI["GitHub Actions CI"]
    CI -.->|valide chaque push| API
```

Le backend expose une API REST stateless (aucune session serveur : chaque requête porte son propre JWT). Le client JavaFX ne partage **aucun code** avec le backend : il communique en HTTP pur (`java.net.http.HttpClient`), comme le ferait n'importe quel client tiers.

## Fonctionnalités

- **Authentification JWT** : inscription, connexion, jeton porteur (Bearer) avec expiration
- **Gestion de projets** : création, consultation, suppression (rôles Manager/Admin)
- **Gestion de tâches polymorphes** : Bugs (gravité, étapes de reproduction), Fonctionnalités (valeur business), User Stories (points d'histoire, critères d'acceptation)
- **Machine à états** sur le statut des tâches (À faire → En cours → En revue → Terminé/Annulé), validée côté serveur
- **Commentaires** sur les tâches
- **Statistiques** : répartition par statut/priorité, temps moyen de résolution, top assignés, charge totale — calculées via l'API Stream
- **Rôles** : `ADMIN`, `MANAGER`, `DEVELOPER`, avec autorisations fines (`@PreAuthorize`)
- **Client bureau JavaFX** : connexion, tableau Kanban, création de tâches, graphiques de statistiques
- **Documentation API interactive** (Swagger UI) et healthcheck (Actuator)

## Ce que le projet démontre en Java

Le tableau ci-dessous relie chaque exigence technique à son implémentation concrète — utile pour préparer un entretien.

| Spécificité du langage | Où la trouver |
|---|---|
| **Classes abstraites** | `BaseEntity`, `Task`, `ApplicationException` |
| **Héritage** | `Task` → `BugTask` / `FeatureTask` / `UserStoryTask` (héritage JPA `SINGLE_TABLE`) |
| **Interfaces** | `NotificationSender` (Strategy), `User implements UserDetails`, tous les repositories |
| **Enums à comportement** | `TaskStatus` (machine à états, méthode abstraite par constante), `Role` (autorités Spring Security) |
| **Records** | Tous les DTOs (`dto/`), `ApiResponse<T>` générique, les événements de domaine |
| **Interfaces scellées (`sealed`)** | `DomainEvent` + `switch` exhaustif **sans** `default` dans `TaskEventListener` |
| **Pattern matching** (`instanceof`, `switch`) | `JwtService` (`instanceof User user`), `TaskMapper` (`switch` sur les sous-types) |
| **Streams** | `StatisticsService` (`groupingBy`, `counting`, `mapToLong`, tri sur `Map.Entry`, réduction) |
| **Generics** | `ApiResponse<T>`, `JwtService.extractClaim(String, Function<Claims, T>)`, `ApiClient` (client JavaFX) |
| **Exceptions personnalisées** | Hiérarchie `ApplicationException` (abstraite) → 4 sous-types + `GlobalExceptionHandler` |
| **Annotations personnalisées** | `@LogExecutionTime` (AOP), `@StrongPassword` (Bean Validation) |
| **Programmation orientée aspect** | `LogExecutionTimeAspect` (`@Aspect`, `@Around`) |
| **Concurrence** | `@Async` + pool de threads dédié (notifications), threads virtuels (`spring.threads.virtual.enabled`), `CompletableFuture` côté client JavaFX |
| **Text blocks** | Corps JSON des tests d'intégration (`AuthControllerIntegrationTest`) |
| **Design patterns** | Factory (`TaskFactory`), Strategy (`NotificationSender`), Builder (Lombok `@SuperBuilder`), Singleton (`SessionManager`), Observer (événements de domaine) |
| **Exceptions vérifiées** | `IOException`/`InterruptedException` gérées explicitement dans `ApiClient` (client JavaFX) |

## Stack technique

**Backend** : Java 25 · Spring Boot 4.1 (Spring Framework 7, Jakarta EE 11) · Spring Security 7 + JWT (jjwt) · Spring Data JPA / Hibernate · PostgreSQL 16 · Flyway · springdoc-openapi (Swagger) · Lombok · JUnit 5 / Mockito / AssertJ · Maven

**Client bureau** : JavaFX 21 · `java.net.http.HttpClient` · Jackson 2 · Maven

**Infra** : Docker (multi-stage build) · Docker Compose · GitHub Actions

> **Note sur les versions** : ce projet cible Spring Boot 4.1, la version stable au moment de sa conception (Spring Boot 3.x est en fin de vie depuis le 30 juin 2026). Le backend migre donc vers Jackson 3 (`tools.jackson.*`), géré automatiquement par l'auto-configuration Spring — aucun code de ce projet ne manipule Jackson directement côté serveur. Le client JavaFX, module Maven totalement indépendant, utilise volontairement Jackson 2 (voir [Choix d'architecture assumés](#choix-darchitecture-assumés)).

## Démarrage rapide

### Option 1 — Docker (recommandé)

```bash
git clone <url-de-votre-dépôt>
cd sprintforge
docker compose up --build
```

L'API est alors disponible sur `http://localhost:8080`, la documentation interactive sur `http://localhost:8080/swagger-ui.html`. Les migrations Flyway (schéma + comptes de démonstration) s'appliquent automatiquement au démarrage.

### Option 2 — En local (sans Docker)

Prérequis : JDK 21+, Maven, une instance PostgreSQL locale.

```bash
# 1. Démarrer PostgreSQL (ou adapter application.yml à votre instance)
# 2. Backend
cd backend
mvn spring-boot:run

# 3. Client bureau (dans un second terminal)
cd desktop-client
mvn javafx:run
```

## Comptes de démonstration

Créés automatiquement par la migration `V2__seed_data.sql` :

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `admin` | `Admin123!` | ADMIN |
| `manager` | `Manager123!` | MANAGER |
| `dev1` | `Devel123!` | DEVELOPER |
| `dev2` | `Devel456!` | DEVELOPER |

## API — aperçu des endpoints

| Méthode | Endpoint | Description | Accès |
|---|---|---|---|
| POST | `/api/auth/register` | Créer un compte | Public |
| POST | `/api/auth/login` | Se connecter, obtenir un JWT | Public |
| GET | `/api/projects` | Lister les projets | Authentifié |
| POST | `/api/projects` | Créer un projet | Authentifié |
| DELETE | `/api/projects/{id}` | Supprimer un projet | ADMIN/MANAGER |
| POST | `/api/tasks` | Créer une tâche (BUG/FEATURE/USER_STORY) | Authentifié |
| PATCH | `/api/tasks/{id}/status` | Changer le statut (machine à états) | Authentifié |
| PATCH | `/api/tasks/{id}/assign` | Assigner une tâche | Authentifié |
| DELETE | `/api/tasks/{id}` | Supprimer une tâche | ADMIN/MANAGER |
| POST/GET | `/api/tasks/{id}/comments` | Commenter / lister les commentaires | Authentifié |
| GET | `/api/statistics/projects/{id}` | Statistiques d'un projet | Authentifié |
| GET | `/api/users` | Lister les utilisateurs | Authentifié |
| PATCH | `/api/users/{id}/role` | Changer un rôle | ADMIN |

Documentation complète et interactive : `/swagger-ui.html` une fois l'API démarrée.

## Structure du dépôt

```
sprintforge/
├── backend/                 API Spring Boot 4.1
│   ├── src/main/java/com/sprintforge/backend/
│   │   ├── domain/          entités JPA + enums
│   │   ├── dto/              records (requêtes/réponses)
│   │   ├── repository/       Spring Data JPA
│   │   ├── security/         JWT, filtre, configuration
│   │   ├── service/           logique métier, Factory, Streams
│   │   ├── notification/      pattern Strategy
│   │   ├── event/              interface scellée + listener
│   │   ├── annotation/         @LogExecutionTime, @StrongPassword
│   │   ├── exception/          hiérarchie + handler global
│   │   ├── mapper/              entité → DTO
│   │   └── controller/          endpoints REST
│   ├── src/main/resources/db/migration/   migrations Flyway
│   ├── src/test/                tests unitaires + intégration
│   └── Dockerfile
├── desktop-client/           Client JavaFX (indépendant du backend)
│   └── src/main/java/com/sprintforge/desktop/
│       ├── client/            ApiClient (HttpClient natif)
│       ├── session/           SessionManager (Singleton)
│       ├── model/              records miroirs des DTOs
│       └── view/                écrans JavaFX
├── docker-compose.yml
├── .github/workflows/ci.yml
├── PLAN_DE_DEVELOPPEMENT.md
└── README.md
```

## Tests

```bash
cd backend
mvn clean verify
```

Couvre : la machine à états (`TaskStatusTest`), la génération/validation JWT (`JwtServiceTest`), la logique métier des tâches avec Mockito (`TaskServiceTest`), les agrégations Stream (`StatisticsServiceTest`), et un test d'intégration bout-en-bout inscription→connexion sur base H2 (`AuthControllerIntegrationTest`).

## Choix d'architecture assumés

Quelques décisions ont été prises en conscience de leurs alternatives, et documentées ici plutôt que laissées implicites :

- **Héritage JPA en `SINGLE_TABLE`** plutôt que `JOINED` : une seule table, pas de jointure à la lecture — adapté au volume d'une application de gestion de projets. `Task` n'est volontairement **pas** `sealed` : Hibernate doit pouvoir générer des proxies pour le chargement paresseux, ce qui est incompatible avec les classes scellées.
- **`CreateTaskRequest` est un DTO "large"** portant les champs de tous les types de tâches plutôt qu'une désérialisation JSON polymorphe (`@JsonTypeInfo`) : contrat d'API plus simple, au prix d'un DTO plus verbeux.
- **Le rôle n'est jamais choisi à l'inscription** (toujours `DEVELOPER` par défaut) : l'élévation de privilèges passe par un endpoint dédié réservé aux administrateurs, pour éviter qu'un utilisateur s'auto-promeuve.
- **Jackson 2 côté client JavaFX, Jackson 3 côté serveur** : les deux modules Maven sont totalement indépendants (aucune dépendance partagée), seul le contrat JSON les relie. Jackson 2 reste un choix mûr et sûr pour ce module isolé.
- **Notifications en mémoire** (`InAppNotificationSender`) plutôt qu'en base : suffisant pour la démonstration, une table dédiée serait l'étape suivante naturelle (voir plus bas).

## Pistes d'évolution

- Persister les notifications in-app en base plutôt qu'en mémoire
- Désérialisation JSON polymorphe (`@JsonTypeInfo`/`@JsonSubTypes`) pour un contrat de création de tâche par type
- Rafraîchissement de jeton (refresh token) en plus du jeton d'accès
- Pagination sur les listes de tâches/projets
- Tests d'intégration avec Testcontainers (PostgreSQL réel plutôt que H2)
- Notifications email réelles (`JavaMailSender`) en remplacement du mock actuel

## Licence

MIT — voir [LICENSE](LICENSE).
