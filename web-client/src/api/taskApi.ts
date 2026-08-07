import { apiClient } from "./client";
import type {
  CommentResponse,
  CreateCommentRequest,
  CreateTaskRequest,
  TaskResponse,
  TaskStatisticsResponse,
  TaskStatus,
} from "../types/task";

export const taskApi = {
  getByProject: (projectId: number) =>
    apiClient.get<TaskResponse[]>("/tasks", { params: { projectId } }).then((res) => res.data),

  getMine: () => apiClient.get<TaskResponse[]>("/tasks/mine").then((res) => res.data),

  getById: (id: number) => apiClient.get<TaskResponse>(`/tasks/${id}`).then((res) => res.data),

  create: (request: CreateTaskRequest) =>
    apiClient.post<TaskResponse>("/tasks", request).then((res) => res.data),

  updateStatus: (id: number, newStatus: TaskStatus) =>
    apiClient
      .patch<TaskResponse>(`/tasks/${id}/status`, { newStatus })
      .then((res) => res.data),

  assign: (id: number, username: string) =>
    apiClient
      .patch<TaskResponse>(`/tasks/${id}/assign`, null, { params: { username } })
      .then((res) => res.data),

  remove: (id: number) => apiClient.delete<void>(`/tasks/${id}`).then((res) => res.data),

  getComments: (taskId: number) =>
    apiClient.get<CommentResponse[]>(`/tasks/${taskId}/comments`).then((res) => res.data),

  addComment: (taskId: number, request: CreateCommentRequest) =>
    apiClient.post<CommentResponse>(`/tasks/${taskId}/comments`, request).then((res) => res.data),
};

export const statisticsApi = {
  getForProject: (projectId: number) =>
    apiClient
      .get<TaskStatisticsResponse>(`/statistics/projects/${projectId}`)
      .then((res) => res.data),
};
