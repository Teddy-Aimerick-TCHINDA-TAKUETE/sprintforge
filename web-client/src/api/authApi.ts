import { apiClient } from "./client";
import type { AuthResponse, LoginRequest, RegisterRequest } from "../types/auth";

export const authApi = {
  login: (request: LoginRequest) =>
    apiClient.post<AuthResponse>("/auth/login", request).then((res) => res.data),

  register: (request: RegisterRequest) =>
    apiClient.post<AuthResponse>("/auth/register", request).then((res) => res.data),
};
