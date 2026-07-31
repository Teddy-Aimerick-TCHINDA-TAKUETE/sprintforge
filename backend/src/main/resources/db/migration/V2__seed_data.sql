-- V2__seed_data.sql
-- Jeu de donnees de demonstration. Les mots de passe sont hashes avec BCrypt
-- (generes hors-ligne, compatibles avec Spring Security BCryptPasswordEncoder) :
--   admin   / Admin123!
--   manager / Manager123!
--   dev1    / Devel123!
--   dev2    / Devel456!

INSERT INTO users (created_at, updated_at, version, username, email, password, role, enabled) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'admin',   'admin@sprintforge.dev',   '$2b$10$fT9r.HoHnVY3LMxh1Zx8EOf9WiGfEP6mXPtFWpofjZD5rNgujjgVG', 'ADMIN', true),
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'manager', 'manager@sprintforge.dev', '$2b$10$5VoX78JP0E1i3.gpyKRnc./.c53qJu0t4q3xGFF6c.qWl8/IlWS4K', 'MANAGER', true),
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'dev1',    'dev1@sprintforge.dev',    '$2b$10$IPmka7t6qMUAEKUHj9SY/O90NkKavo1a6QEzcNbyOUxtHxtuFHOaa', 'DEVELOPER', true),
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'dev2',    'dev2@sprintforge.dev',    '$2b$10$oRqEjzKt5iTeYPjMDFcZnOZ7RI22THfdPFehv4eYeowHrsErIFgv6', 'DEVELOPER', true);

INSERT INTO projects (created_at, updated_at, version, name, description, owner_id) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Refonte plateforme e-commerce',
     'Migration de la boutique en ligne vers une architecture microservices.',
     (SELECT id FROM users WHERE username = 'manager')),
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Application mobile SprintForge',
     'Client mobile compagnon de la plateforme SprintForge.',
     (SELECT id FROM users WHERE username = 'manager'));

-- Taches du projet "Refonte plateforme e-commerce"
INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, assignee_id, severity, steps_to_reproduce) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'BUG',
     'Le paiement echoue sur Safari', 'Le formulaire de paiement se bloque a l''etape 3 sur Safari 17.',
     'IN_PROGRESS', 'CRITICAL',
     (SELECT id FROM projects WHERE name = 'Refonte plateforme e-commerce'),
     (SELECT id FROM users WHERE username = 'dev1'),
     'BLOCKER', '1. Ouvrir Safari 17\n2. Ajouter un article au panier\n3. Aller au paiement\n4. Le bouton "Valider" ne repond plus');

INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, assignee_id, business_value) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'FEATURE',
     'Recommandations produits personnalisees', 'Afficher des suggestions basees sur l''historique d''achat.',
     'TODO', 'HIGH',
     (SELECT id FROM projects WHERE name = 'Refonte plateforme e-commerce'),
     (SELECT id FROM users WHERE username = 'dev2'),
     9);

INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, assignee_id, story_points, acceptance_criteria) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'USER_STORY',
     'Suivi de commande en temps reel',
     'En tant que client, je veux suivre ma commande pour connaitre son statut de livraison.',
     'IN_REVIEW', 'MEDIUM',
     (SELECT id FROM projects WHERE name = 'Refonte plateforme e-commerce'),
     (SELECT id FROM users WHERE username = 'dev1'),
     8, 'Le statut se met a jour sans rechargement de page ; un email est envoye a chaque changement.');

INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, assignee_id, story_points, acceptance_criteria) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'USER_STORY',
     'Filtrage avance du catalogue',
     'En tant qu''utilisateur, je veux filtrer les produits par prix, marque et disponibilite.',
     'DONE', 'MEDIUM',
     (SELECT id FROM projects WHERE name = 'Refonte plateforme e-commerce'),
     (SELECT id FROM users WHERE username = 'dev2'),
     5, 'Les filtres se combinent et l''URL reste partageable.');

-- Taches du projet "Application mobile SprintForge"
INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, assignee_id, business_value) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'FEATURE',
     'Notifications push', 'Alerter l''utilisateur en cas de changement de statut sur ses taches.',
     'TODO', 'MEDIUM',
     (SELECT id FROM projects WHERE name = 'Application mobile SprintForge'),
     (SELECT id FROM users WHERE username = 'dev1'),
     6);

INSERT INTO tasks (created_at, updated_at, version, task_type, title, description, status, priority,
                    project_id, severity, steps_to_reproduce) VALUES
    (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'BUG',
     'Crash au demarrage sur Android 12', 'L''application se ferme immediatement sur certains appareils Android 12.',
     'TODO', 'HIGH',
     (SELECT id FROM projects WHERE name = 'Application mobile SprintForge'),
     'MAJOR', '1. Installer l''APK sur un appareil Android 12\n2. Lancer l''application\n3. Constater la fermeture immediate');
