# Plan de développement — SprintForge

Ce document présente la méthodologie suivie pour concevoir et livrer SprintForge : contexte, choix techniques argumentés, découpage en sprints, stratégie de qualité, et perspectives. Il est pensé pour être présenté tel quel — en entretien ou dans un dossier de projet de fin d'études.

## 1. Contexte et objectifs

### 1.1 Objectif du projet

Construire une application Java complète et professionnelle démontrant :
1. La maîtrise du langage dans sa diversité (POO complète, generics, streams, annotations, patterns modernes) ;
2. La capacité à livrer un produit déployable, pas seulement un exercice académique (sécurité, tests, conteneurisation, CI/CD) ;
3. Une méthodologie de développement structurée, du cadrage à la livraison ;
4. La capacité à faire évoluer un produit existant sans le casser : un second client (web, React/TypeScript) a été ajouté après coup au-dessus de la même API, sans aucune modification du contrat REST ni du premier client.

### 1.2 Périmètre fonctionnel retenu

Une plateforme de gestion de projets et de tâches agiles (façon Jira/Trello simplifié) a été retenue plutôt qu'un CRUD générique (bibliothèque, e-commerce basique) car son domaine métier impose naturellement :
- une hiérarchie de types (tâches polymorphes) qui justifie l'héritage sans le forcer artificiellement ;
- un cycle de vie avec règles de transition, terrain idéal pour un enum "intelligent" ;
- des indicateurs d'avancement, terrain idéal pour l'API Stream ;
- une notion de rôles/permissions, terrain idéal pour une sécurité fine.

## 2. Choix technologiques et justification

| Choix | Alternative envisagée | Justification |
|---|---|---|
| Spring Boot 4.1 | Spring Boot 3.5 | Spring Boot 3.x est en fin de vie depuis le 30/06/2026 ; livrer un projet de démonstration sur une version obsolète aurait été un signal négatif |
| PostgreSQL | MySQL | Écosystème open-source dominant côté entreprise, support JSON natif, extensions riches |
| JWT stateless | Sessions serveur | Un client bureau et une API destinée à d'autres clients futurs (mobile, SPA) imposent une authentification sans état côté serveur |
| Flyway | Hibernate `ddl-auto: update` | Le schéma doit être versionné et reproductible — jamais généré "au mieux" par l'ORM en production |
| Lombok sur les entités, records pour les DTOs | Lombok partout, ou aucun | Les DTOs bénéficient de l'immutabilité et de la concision des records (Java 16+) ; les entités JPA, elles, ont besoin de mutabilité (setters) et de constructeurs sans argument, où Lombok reste pertinent |
| Héritage JPA `SINGLE_TABLE` | `JOINED` ou `TABLE_PER_CLASS` | Aucune jointure à la lecture ; compromis space/vitesse adapté au volume attendu |
| JavaFX pour le client | Application web (React/Vue) | Le sujet demandait explicitement une démonstration des capacités "application avec sa propre interface" du langage Java, distincte de la brique web |
| React + TypeScript pour le second client | Vue.js, Angular | Écosystème dominant côté offres d'emploi front-end en France ; TypeScript impose la rigueur de typage qui manquerait en JavaScript pur, dans le même esprit que le typage fort cote Java |
| Tailwind CSS v4 | CSS modules, styled-components | Configuration native en CSS (`@theme`), plus rapide a mettre en oeuvre pour un projet de cette taille, et permet de reprendre exactement la meme palette de marque que le client JavaFX |
| Nginx + proxy `/api` en production | CORS pur (sans proxy) | Une seule origine du point de vue du navigateur en production ; la configuration CORS explicite reste neanmoins presente cote backend pour le developpement local et la flexibilite (voir README) |
| JWT en `localStorage` cote web | Cookie `httpOnly` | Coherent avec un backend qui renvoie le jeton dans le corps JSON (pas de `Set-Cookie`) ; compromis documente plutot que subi (voir README) |

## 3. Architecture

```mermaid
flowchart LR
    subgraph Presentation
        A[Client JavaFX]
        A2[Client web React]
        B[Swagger UI]
    end
    subgraph Domaine["Couche métier"]
        C[Controllers]
        D[Services]
        E["Entités + Enums"]
    end
    subgraph Donnees["Couche données"]
        F[Repositories Spring Data]
        G[(PostgreSQL)]
    end
    A --> C
    A2 -->|Nginx proxy /api| C
    B --> C
    C --> D
    D --> E
    D --> F
    F --> G
```

Architecture en couches classique (Controller → Service → Repository), complétée par deux préoccupations transverses gérées hors de ce flux linéaire :
- **Sécurité** : filtre JWT intercepté avant tout contrôleur, CORS explicite pour les clients cross-origine ;
- **Événements de domaine** : publiés par les services, consommés de façon découplée par `TaskEventListener` (notifications).

Le client web suit une architecture en couches similaire côté frontend : `pages/` (équivalent des vues JavaFX) → `components/` (unités réutisables) → `api/` (équivalent du `ApiClient` JavaFX, avec intercepteurs Axios) → backend.

## 4. Méthodologie et découpage en sprints

Développement mené en cycles courts, à la manière Scrum, chaque sprint se terminant par un incrément fonctionnel démontrable et un commit Git dédié.

### Sprint 0 — Cadrage et socle (0.5 j)
- Choix du domaine fonctionnel et de la stack
- Initialisation du dépôt Git, structure Maven multi-module, `pom.xml`
- **Livrable** : squelette de projet compilable

### Sprint 1 — Modèle de domaine (1 j)
- Enums à comportement (`TaskStatus`, `Role`, `Priority`, `Severity`)
- Entités JPA et hiérarchie d'héritage (`BaseEntity` → `Task` → `BugTask`/`FeatureTask`/`UserStoryTask`)
- Hiérarchie d'exceptions métier et DTOs (records)
- **Livrable** : modèle de domaine complet, compilable et testable unitairement

### Sprint 2 — Sécurité et accès aux données (1 j)
- Repositories Spring Data JPA
- Authentification JWT (émission, validation, filtre, configuration Spring Security)
- Annotations personnalisées (`@LogExecutionTime`, `@StrongPassword`) et aspect AOP
- **Livrable** : inscription/connexion fonctionnelles avec jeton signé

### Sprint 3 — Logique métier et API REST (1.5 j)
- Services métier (Factory pour la création polymorphe, machine à états, Streams pour les statistiques)
- Pattern Strategy pour les notifications, événements de domaine (interface scellée)
- Contrôleurs REST et documentation OpenAPI
- Migrations Flyway (schéma + données de démonstration)
- **Livrable** : API REST complète et documentée (Swagger UI)

### Sprint 4 — Qualité (1 j)
- Tests unitaires (machine à états, JWT, services métier avec Mockito, statistiques)
- Test d'intégration bout-en-bout (MockMvc + H2)
- **Livrable** : suite de tests verte, `mvn clean verify`

### Sprint 5 — Client bureau JavaFX (1.5 j)
- Client HTTP natif avec authentification par jeton (`java.net.http.HttpClient`)
- Écrans : connexion/inscription, liste de projets, tableau Kanban, création de tâches, statistiques
- **Livrable** : application bureau fonctionnelle consommant l'API réelle

### Sprint 6 — Industrialisation (1 j)
- Conteneurisation (Dockerfile multi-stage, docker-compose)
- Pipeline d'intégration continue (GitHub Actions)
- Documentation (README, présent plan)
- **Livrable** : `docker compose up` démarre l'application complète ; push Git déclenche la CI

### Sprint 7 — Second client : web React/TypeScript (1.5 j)
Ajouté apres la livraison initiale, sans aucune modification de l'API existante — validation concrete que le contrat REST etait suffisamment stable et bien concu pour accueillir un nouveau consommateur sans friction.
- Client Axios avec intercepteurs (JWT, deballage de l'enveloppe de reponse)
- Contexte d'authentification React (`AuthContext`), routage protege
- Ecrans : connexion/inscription, liste de projets, tableau Kanban, formulaire de creation, statistiques (Recharts)
- Compilation reellement verifiee (`npm run build`) avant livraison, contrairement au backend et au client JavaFX ou seule une relecture attentive etait possible - une difference de methode assumee et documentee dans la section Risques
- Conteneurisation (Nginx, build multi-stage) et integration au `docker-compose.yml` existant (3 services) et a la CI (4 jobs)
- **Livrable** : client web fonctionnellement equivalent au client JavaFX, deploye via le meme `docker compose up`

> Durée totale estimée : **~9 jours-homme**, cohérente avec un projet personnel mené en parallèle d'un cursus, ou un stage de fin d'études incluant une extension fonctionnelle en cours de route.

## 5. Stratégie de tests

| Niveau | Outils | Ce qui est couvert |
|---|---|---|
| Unitaire | JUnit 5, AssertJ | Enums à comportement, logique de service (Mockito), agrégations Stream |
| Intégration | Spring Boot Test, MockMvc, H2 | Flux d'authentification bout-en-bout |
| Statique | Bean Validation | Contraintes sur les DTOs d'entrée (`@NotBlank`, `@StrongPassword`, etc.) |
| Statique (web) | TypeScript (`tsc`), oxlint | Coherence des types sur toute la base, absence d'avertissement de lint |

Le choix a été fait de tester en priorité la logique **la plus à risque** (machine à états, sécurité, agrégations) plutôt que de viser un taux de couverture artificiel sur du code trivial (getters/setters générés par Lombok). Le client web n'a pas encore de suite de tests unitaires dédiée (Vitest/Playwright) : c'est une limite assumée et inscrite dans les pistes d'évolution plutôt que passée sous silence.

## 6. Stratégie de déploiement

- **Développement** : `docker compose up --build` — base de données, API et client web démarrent ensemble (3 services), migrations appliquées automatiquement.
- **Intégration continue** : chaque push/pull request déclenche la compilation et l'exécution des tests du backend, du client bureau et du client web, puis la construction (sans publication) des deux images Docker (backend, web) — garantissant qu'aucune régression ni casse de build n'atteint la branche principale.
- **Production (perspective)** : les images Docker construites en CI seraient poussées vers un registre (GitHub Container Registry ou équivalent) puis déployées (Kubernetes, ou plus simplement un service PaaS type Railway/Render pour un projet de cette taille).

## 7. Risques identifiés et mitigation

| Risque | Mitigation |
|---|---|
| Migration majeure Spring Boot 3→4 très récente, documentation communautaire encore clairsemée | Vérification systématique des changements de bibliothèques modulaires (Flyway, tests) avant implémentation ; choix d'API Spring Security stables et bien établies plutôt que les toutes dernières constructions |
| Incohérence entre le contrat JSON du backend et les modèles du client JavaFX (deux bases de code indépendantes) | Records miroirs strictement alignés sur les DTOs serveur ; tolérance à l'ajout de champs inconnus côté client (`FAIL_ON_UNKNOWN_PROPERTIES = false`) |
| Complexité de l'héritage JPA combinée aux fonctionnalités modernes du langage | Choix conscient de ne **pas** sceller (`sealed`) l'entité `Task`, incompatible avec le mécanisme de proxy de Hibernate — documenté explicitement plutôt que découvert en production |
| Écosystème JavaScript/TypeScript à évolution très rapide (Vite 8, Tailwind v4, TypeScript 6 sortis récemment, changements de configuration significatifs par rapport aux versions précédentes) | Contrairement au backend Java (compilation impossible à vérifier dans l'environnement de conception), l'environnement Node a permis d'installer réellement les dernières versions et de lancer `npm run build` avant livraison : une erreur de syntaxe TypeScript a ainsi été détectée et corrigée avant meme le premier retour utilisateur, plutôt qu'après |

## 8. Perspectives d'évolution

Voir la section correspondante du [README](README.md#pistes-dévolution). Ces pistes ont été volontairement écartées du périmètre initial pour livrer un socle cohérent et entièrement testé plutôt qu'un ensemble plus large mais fragile — un arbitrage assumé de gestion de projet.
