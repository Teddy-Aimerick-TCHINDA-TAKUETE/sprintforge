export type TaskType = "BUG" | "FEATURE" | "USER_STORY";
export type TaskStatus = "TODO" | "IN_PROGRESS" | "IN_REVIEW" | "DONE" | "CANCELLED";
export type Priority = "LOW" | "MEDIUM" | "HIGH" | "CRITICAL";
export type Severity = "MINOR" | "MAJOR" | "CRITICAL" | "BLOCKER";

export const TASK_STATUSES: TaskStatus[] = ["TODO", "IN_PROGRESS", "IN_REVIEW", "DONE", "CANCELLED"];
export const TASK_TYPES: TaskType[] = ["BUG", "FEATURE", "USER_STORY"];
export const PRIORITIES: Priority[] = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];
export const SEVERITIES: Severity[] = ["MINOR", "MAJOR", "CRITICAL", "BLOCKER"];
export const STORY_POINTS_OPTIONS = [1, 2, 3, 5, 8, 13];

export const STATUS_LABELS: Record<TaskStatus, string> = {
  TODO: "A faire",
  IN_PROGRESS: "En cours",
  IN_REVIEW: "En revue",
  DONE: "Termine",
  CANCELLED: "Annule",
};

export const TYPE_LABELS: Record<TaskType, string> = {
  BUG: "Bug",
  FEATURE: "Fonctionnalite",
  USER_STORY: "User Story",
};

/**
 * DTO de creation "large" : porte les champs de tous les types de taches
 * possibles, exactement comme CreateTaskRequest cote backend (voir le
 * commentaire de TaskDtos.java pour la justification de ce choix).
 */
export interface CreateTaskRequest {
  title: string;
  description: string;
  projectId: number;
  assigneeUsername: string | null;
  type: TaskType;
  priority: Priority;
  severity: Severity | null;
  stepsToReproduce: string | null;
  businessValue: number | null;
  storyPoints: number | null;
  acceptanceCriteria: string | null;
}

export interface UpdateTaskStatusRequest {
  newStatus: TaskStatus;
}

export interface TaskResponse {
  id: number;
  type: TaskType;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: Priority;
  projectId: number;
  projectName: string;
  assigneeUsername: string | null;
  effortScore: number;
  createdAt: string;
  updatedAt: string;
  extraFields: Record<string, unknown>;
}

export interface TaskStatisticsResponse {
  totalTasks: number;
  countByStatus: Partial<Record<TaskStatus, number>>;
  countByPriority: Partial<Record<Priority, number>>;
  averageResolutionTimeHours: number;
  topAssignees: string[];
  totalEffortScore: number;
}

export interface CreateCommentRequest {
  content: string;
}

export interface CommentResponse {
  id: number;
  content: string;
  authorUsername: string;
  createdAt: string;
}
