export interface CreateProjectRequest {
  name: string;
  description: string;
}

export interface ProjectResponse {
  id: number;
  name: string;
  description: string | null;
  ownerUsername: string;
  createdAt: string;
  taskCount: number;
}
