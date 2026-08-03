import { apiClient } from "./client";
import type { CreateProjectRequest, ProjectResponse } from "../types/project";

export const projectApi = {
  getAll: () => apiClient.get<ProjectResponse[]>("/projects").then((res) => res.data),

  getById: (id: number) => apiClient.get<ProjectResponse>(`/projects/${id}`).then((res) => res.data),

  create: (request: CreateProjectRequest) =>
    apiClient.post<ProjectResponse>("/projects", request).then((res) => res.data),

  remove: (id: number) => apiClient.delete<void>(`/projects/${id}`).then((res) => res.data),
};
