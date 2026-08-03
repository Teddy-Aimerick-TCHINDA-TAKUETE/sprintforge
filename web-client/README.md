# SprintForge — Client web

Client web (React 19 + TypeScript + Vite) de [SprintForge](../README.md). Consomme la même API REST que le [client bureau JavaFX](../desktop-client), sans partager aucun code avec lui ni avec le backend.

## Démarrage

```bash
npm install
npm run dev
```

Ouvre `http://localhost:5173`. Les appels `/api/**` sont automatiquement relayés vers `http://localhost:8080` (voir `vite.config.ts`) : le backend doit tourner en parallèle (`cd ../backend && mvn spring-boot:run`, ou `docker compose up postgres backend` depuis la racine).

## Scripts

| Commande | Effet |
|---|---|
| `npm run dev` | Serveur de développement avec rechargement à chaud |
| `npm run build` | Vérification des types (`tsc`) + build de production dans `dist/` |
| `npm run lint` | Analyse statique (oxlint) |
| `npm run preview` | Sert le build de production en local |

## Structure

```
src/
├── api/          client Axios (intercepteurs JWT), un fichier par ressource
├── context/      AuthContext (état de session global)
├── hooks/        useAuth
├── types/        miroirs TypeScript des DTOs backend
├── components/   layout, common, projects, tasks, statistics
└── pages/        LoginPage, ProjectsPage, TaskBoardPage, StatisticsPage
```

Voir le [README principal](../README.md) et le [plan de développement](../PLAN_DE_DEVELOPPEMENT.md) pour le contexte complet du projet.
