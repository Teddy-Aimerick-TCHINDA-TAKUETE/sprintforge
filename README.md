# SprintForge

**Plateforme de gestion de projets et de tâches agiles** — API REST sécurisée (Spring Boot 4.1) + client bureau (JavaFX) + client web (React/TypeScript), conteneurisée avec Docker, testée, documentée, et pensée comme un projet de fin de cycle ingénieur (Bac+5).

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen?logo=springboot)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?logo=java)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## Sommaire

- [Pourquoi ce projet](#pourquoi-ce-projet)
- [Architecture](#architecture)
- [Fonctionnalités](#fonctionnalités)
- [Ce que le projet démontre en Java](#ce-que-le-projet-démontre-en-java)
- [Ce que le client web démontre](#ce-que-le-client-web-démontre)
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

SprintForge n'est pas un exercice de cours : c'est une application complète, de bout en bout, construite pour démontrer une maîtrise réelle du langage Java et de son écosystème professionnel — pas seulement sa syntaxe — ainsi qu'une capacité à livrer un produit multi-client cohérent (bureau et web) au-dessus d'une seule API. Elle sert de tableau de gestion de projets à la manière de Jira/Trello : projets, tâches typées (bugs, fonctionnalités, user stories), commentaires, statistiques d'avancement, rôles utilisateurs.

## Architecture

```mermaid
flowchart TB
    subgraph Clients
        JFX["Client bureau JavaFX"]
        WEB["Navigateur (React SPA)"]
        SWG["Swagger UI / Postman"]
    end

    subgraph Docker["Docker Compose"]
        NGINX["Nginx<br/>sert le SPA + relaie /api"]
        API["API REST Spring Boot 4.1<br/>JWT · JPA · AOP · Streams"]
        DB[("PostgreSQL 16")]
        WEB -->|"port 3000"| NGINX
        NGINX -->|proxy /api| API
        API --> DB
    end

    JFX -->|"HTTPS + Bearer JWT (port 8080)"| API
    SWG -->|"HTTPS + Bearer JWT (port 8080)"| API

    GIT["Dépôt Git"] --> CI["GitHub Actions CI"]
    CI -.->|valide chaque push| API
```

Le backend expose une API REST stateless (aucune session serveur : chaque requête porte son propre JWT). Les deux clients ne partagent **aucun code** avec le backend ni entre eux : le client JavaFX communique en HTTP pur (`java.net.http.HttpClient`), le client web via Axios — comme le ferait n'importe quel client tiers. En production (Docker), Nginx sert les fichiers statiques du SPA React et relaie les appels `/api/**` vers le backend : le navigateur ne voit qu'une seule origine, aucune configuration CORS n'est nécessaire dans ce chemin (le backend expose tout de même CORS explicitement, voir [Choix d'architecture assumés](#choix-darchitecture-assumés)).

## Fonctionnalités

- **Authentification JWT** : inscription, connexion, jeton porteur (Bearer) avec expiration — sur les deux clients
- **Gestion de projets** : création, consultation, suppression (rôles Manager/Admin)
- **Gestion de tâches polymorphes** : Bugs (gravité, étapes de reproduction), Fonctionnalités (valeur business), User Stories (points d'histoire, critères d'acceptation)
- **Machine à états** sur le statut des tâches (À faire → En cours → En revue → Terminé/Annulé), validée côté serveur
- **Commentaires** sur les tâches, avec fil de discussion consultable et alimentable depuis une vue de détail (client web ; le client JavaFX gère la création/lecture via l'API mais n'a pas encore d'écran dédié, voir [Pistes d'évolution](#pistes-dévolution))
- **Statistiques** : répartition par statut/priorité, temps moyen de résolution, top assignés, charge totale — calculées via l'API Stream, visualisées en graphiques (JavaFX Charts côté bureau, Recharts côté web)
- **Rôles** : `ADMIN`, `MANAGER`, `DEVELOPER`, avec autorisations fines (`@PreAuthorize`)
- **Client bureau JavaFX** : connexion, tableau Kanban, création de tâches, graphiques de statistiques
- **Client web React** : la même couverture fonctionnelle, dans le navigateur, en TypeScript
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
| **Transactions déclaratives** | `@Transactional(readOnly = true)` au niveau classe sur les services de lecture, indispensable dès qu'une relation JPA `LAZY` est traversée hors session |

## Ce que le client web démontre

| Concept | Où la trouver |
|---|---|
| **TypeScript strict** | Tous les fichiers `.ts`/`.tsx` ; types miroirs exacts des DTOs backend (`types/`) |
| **Composants fonctionnels + Hooks** | `useState`, `useEffect`, `useCallback`, `useMemo` dans toutes les pages |
| **Context API** | `AuthContext` — équivalent React du Singleton `SessionManager` côté JavaFX |
| **Hook personnalisé** | `useAuth` |
| **Routage protégé** | `ProtectedRoute`, `react-router-dom` v7 |
| **Intercepteurs HTTP** | `api/client.ts` (Axios) — injection automatique du Bearer JWT, déballage de l'enveloppe `ApiResponse<T>`, traduction des erreurs |
| **Chargement à la demande (code-splitting)** | `App.tsx` — `React.lazy` + `Suspense` par route, le module Recharts n'est chargé que sur la page Statistiques |
| **Composition de composants** | `Modal` générique réutilisé par les trois formulaires/vues (création de projet, création de tâche, détail de tâche) |
| **Maîtrise de la propagation d'événements** | `TaskCard` : le clic sur la carte ouvre le détail, mais `stopPropagation` sur le menu de statut évite qu'un changement de statut ne déclenche aussi l'ouverture |
| **Design system minimal cohérent** | Palette de marque partagée avec le client JavaFX (Tailwind v4, configuration CSS-native via `@theme`) |

## Stack technique

**Backend** : Java 21 · Spring Boot 4.1 (Spring Framework 7, Jakarta EE 11) · Spring Security 7 + JWT (jjwt) · Spring Data JPA / Hibernate · PostgreSQL 16 · Flyway · springdoc-openapi (Swagger) · Lombok · JUnit 5 / Mockito / AssertJ · Maven

**Client bureau** : JavaFX 21 · `java.net.http.HttpClient` · Jackson 2 · Maven

**Client web** : React 19 · TypeScript 6 · Vite 8 · React Router 7 · Axios · Recharts · Tailwind CSS v4 · Nginx (production)

**Infra** : Docker (builds multi-stage) · Docker Compose (3 services) · GitHub Actions (4 jobs)

> **Note sur les versions** : ce projet cible Spring Boot 4.1, la version stable au moment de sa conception (Spring Boot 3.x est en fin de vie depuis le 30 juin 2026). Le backend migre donc vers Jackson 3 (`tools.jackson.*`), géré automatiquement par l'auto-configuration Spring — aucun code de ce projet ne manipule Jackson directement côté serveur. Le client JavaFX, module Maven totalement indépendant, utilise volontairement Jackson 2 (voir [Choix d'architecture assumés](#choix-darchitecture-assumés)). Côté web, les outils (Vite 8, Tailwind v4, TypeScript 6) ont été installés à leurs toutes dernières versions stables et la compilation a été vérifiée réellement (`npm run build`), pas seulement supposée correcte.

## Démarrage rapide

### Option 1 — Docker (recommandé)

```bash
git clone <url-de-votre-dépôt>
cd sprintforge
docker compose up --build
```

| Service | URL |
|---|---|
| Client web | http://localhost:3000 |
| API | http://localhost:8080 |
| Documentation Swagger | http://localhost:8080/swagger-ui.html |

Les migrations Flyway (schéma + comptes de démonstration) s'appliquent automatiquement au démarrage du backend.

### Option 2 — En local (sans Docker)

Prérequis : JDK 21+, Maven, Node.js 22+, une instance PostgreSQL locale.

```bash
# 1. Démarrer PostgreSQL (ou adapter application.yml à votre instance)

# 2. Backend
cd backend
mvn spring-boot:run

# 3. Client bureau (dans un second terminal)
cd desktop-client
mvn javafx:run

# 4. Client web (dans un troisième terminal)
cd web-client
npm install
npm run dev   # http://localhost:5173, les appels /api sont relayes vers localhost:8080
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
│   │   ├── security/         JWT, filtre, configuration, CORS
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
├── web-client/                Client React (indépendant du backend)
│   ├── src/
│   │   ├── api/                client Axios + intercepteurs, appels par ressource
│   │   ├── context/            AuthContext
│   │   ├── hooks/               useAuth
│   │   ├── types/                miroirs TypeScript des DTOs
│   │   ├── components/           layout, common, projects, tasks, statistics
│   │   └── pages/                LoginPage, ProjectsPage, TaskBoardPage, StatisticsPage
│   ├── nginx.conf             SPA fallback + proxy /api (production)
│   └── Dockerfile
├── docker-compose.yml        3 services : postgres, backend, web-client
├── .github/workflows/ci.yml  4 jobs : backend, desktop, web, docker-build
├── PLAN_DE_DEVELOPPEMENT.md
└── README.md
```

## Tests

```bash
# Backend
cd backend
mvn clean verify

# Client web (analyse statique + verification des types + build de production)
cd web-client
npm run lint
npm run build
```

Le backend couvre : la machine à états (`TaskStatusTest`), la génération/validation JWT (`JwtServiceTest`), la logique métier des tâches avec Mockito (`TaskServiceTest`), les agrégations Stream (`StatisticsServiceTest`), et un test d'intégration bout-en-bout inscription→connexion sur base H2 (`AuthControllerIntegrationTest`). Le client web n'a pas de suite de tests unitaires dédiée à ce stade (voir [Pistes d'évolution](#pistes-dévolution)) ; sa CI valide au minimum qu'il compile sans erreur de type et sans avertissement de lint.

## Choix d'architecture assumés

Quelques décisions ont été prises en conscience de leurs alternatives, et documentées ici plutôt que laissées implicites :

- **Héritage JPA en `SINGLE_TABLE`** plutôt que `JOINED` : une seule table, pas de jointure à la lecture — adapté au volume d'une application de gestion de projets. `Task` n'est volontairement **pas** `sealed` : Hibernate doit pouvoir générer des proxies pour le chargement paresseux, ce qui est incompatible avec les classes scellées.
- **`CreateTaskRequest` est un DTO "large"** portant les champs de tous les types de tâches plutôt qu'une désérialisation JSON polymorphe (`@JsonTypeInfo`) : contrat d'API plus simple, au prix d'un DTO plus verbeux. Même choix reconduit côté TypeScript pour rester fidèle au contrat.
- **Le rôle n'est jamais choisi à l'inscription** (toujours `DEVELOPER` par défaut) : l'élévation de privilèges passe par un endpoint dédié réservé aux administrateurs, pour éviter qu'un utilisateur s'auto-promeuve.
- **Jackson 2 côté client JavaFX, Jackson 3 côté serveur** : les deux modules Maven sont totalement indépendants (aucune dépendance partagée), seul le contrat JSON les relie. Jackson 2 reste un choix mûr et sûr pour ce module isolé.
- **Notifications en mémoire** (`InAppNotificationSender`) plutôt qu'en base : suffisant pour la démonstration, une table dédiée serait l'étape suivante naturelle (voir plus bas).
- **JWT en `localStorage` côté web** plutôt qu'un cookie `httpOnly` : cohérent avec un backend qui renvoie le jeton dans le corps JSON (pas de `Set-Cookie`), plus simple à mettre en oeuvre pour ce périmètre. Compromis assumé et documenté dans `api/client.ts` : un cookie `httpOnly` (nécessitant une adaptation du backend) resterait le choix à privilégier pour durcir une mise en production réelle.
- **CORS backend + proxy Nginx/Vite, plutôt que l'un ou l'autre seul** : en déploiement Docker par défaut, Nginx relaie `/api/**` vers le backend, rendant CORS inutile pour ce chemin (même origine du point de vue du navigateur). La configuration CORS explicite (`CorsConfig`) reste néanmoins exposée pour un accès direct (développement, ou un futur déploiement sur des domaines distincts) — un réflexe attendu dans une architecture frontend/backend séparée.

## Pistes d'évolution

- Persister les notifications in-app en base plutôt qu'en mémoire
- Désérialisation JSON polymorphe (`@JsonTypeInfo`/`@JsonSubTypes`) pour un contrat de création de tâche par type
- Rafraîchissement de jeton (refresh token) en plus du jeton d'accès, sur les deux clients
- Pagination sur les listes de tâches/projets
- Tests d'intégration avec Testcontainers (PostgreSQL réel plutôt que H2)
- Notifications email réelles (`JavaMailSender`) en remplacement du mock actuel
- Tests du client web (Vitest + React Testing Library pour les composants, Playwright pour le end-to-end)
- Vue "détail de tâche" équivalente sur le client JavaFX, pour retrouver la parité avec le client web

## Licence

MIT — voir [LICENSE](LICENSE). L'ajout du client React ne change rien à ce choix : les bibliothèques utilisées (React, Vite, Tailwind, Axios, Recharts...) sont toutes elles-mêmes sous licence MIT ou compatible, sans obligation de « copyleft » qui imposerait de changer la licence de ce dépôt.
