-- V1__init_schema.sql
-- Schema initial de SprintForge. Les taches utilisent une strategie
-- d'heritage SINGLE_TABLE (une seule table "tasks", colonne discriminante
-- "task_type") : plus rapide qu'une strategie JOINED, adaptee au volume
-- attendu d'une application de gestion de projets.

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP NOT NULL,
    version     BIGINT    NOT NULL DEFAULT 0,
    username    VARCHAR(50)  NOT NULL,
    email       VARCHAR(150) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE projects (
    id          BIGSERIAL PRIMARY KEY,
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP NOT NULL,
    version     BIGINT    NOT NULL DEFAULT 0,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(2000),
    owner_id    BIGINT NOT NULL,
    CONSTRAINT uk_projects_name UNIQUE (name),
    CONSTRAINT fk_projects_owner FOREIGN KEY (owner_id) REFERENCES users (id)
);

CREATE TABLE tasks (
    id                   BIGSERIAL PRIMARY KEY,
    created_at           TIMESTAMP NOT NULL,
    updated_at           TIMESTAMP NOT NULL,
    version              BIGINT    NOT NULL DEFAULT 0,
    task_type            VARCHAR(31) NOT NULL,
    title                VARCHAR(200) NOT NULL,
    description          VARCHAR(2000),
    status               VARCHAR(20)  NOT NULL,
    priority             VARCHAR(20)  NOT NULL,
    project_id           BIGINT NOT NULL,
    assignee_id          BIGINT,
    -- Champs specifiques BUG
    severity             VARCHAR(20),
    steps_to_reproduce   VARCHAR(3000),
    -- Champ specifique FEATURE
    business_value       INTEGER,
    -- Champs specifiques USER_STORY
    story_points         INTEGER,
    acceptance_criteria  VARCHAR(2000),
    CONSTRAINT fk_tasks_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES users (id)
);

CREATE TABLE comments (
    id          BIGSERIAL PRIMARY KEY,
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP NOT NULL,
    version     BIGINT    NOT NULL DEFAULT 0,
    content     VARCHAR(2000) NOT NULL,
    task_id     BIGINT NOT NULL,
    author_id   BIGINT NOT NULL,
    CONSTRAINT fk_comments_task FOREIGN KEY (task_id) REFERENCES tasks (id),
    CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE INDEX idx_tasks_project_id ON tasks (project_id);
CREATE INDEX idx_tasks_assignee_id ON tasks (assignee_id);
CREATE INDEX idx_tasks_status ON tasks (status);
CREATE INDEX idx_comments_task_id ON comments (task_id);
