import { apiClient } from "./client";
import type { ChangeRoleRequest, UserResponse } from "../types/user";

export const userApi = {
  getAll: () => apiClient.get<UserResponse[]>("/users").then((res) => res.data),

  getMe: () => apiClient.get<UserResponse>("/users/me").then((res) => res.data),

  changeRole: (id: number, request: ChangeRoleRequest) =>
    apiClient.patch<UserResponse>(`/users/${id}/role`, request).then((res) => res.data),
};
