import type { Role } from "./auth";

export interface UserResponse {
  id: number;
  username: string;
  email: string;
  role: Role;
}

export interface ChangeRoleRequest {
  role: Role;
}
