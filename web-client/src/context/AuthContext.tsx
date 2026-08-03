import { createContext, useCallback, useMemo, useState, type ReactNode } from "react";
import { authApi } from "../api/authApi";
import { tokenStorage } from "../api/client";
import { decodeJwt, isTokenExpired } from "../api/jwt";
import type { Role } from "../types/auth";

interface AuthUser {
  username: string;
  role: Role;
}

interface AuthContextValue {
  user: AuthUser | null;
  isAuthenticated: boolean;
  login: (username: string, password: string) => Promise<void>;
  register: (username: string, email: string, password: string) => Promise<void>;
  logout: () => void;
}

// eslint-disable-next-line react-refresh/only-export-components
export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

function userFromStoredToken(): AuthUser | null {
  const token = tokenStorage.get();
  if (!token) return null;

  const payload = decodeJwt(token);
  if (!payload || isTokenExpired(payload) || !payload.role) {
    tokenStorage.clear();
    return null;
  }
  return { username: payload.sub, role: payload.role };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  // Initialise directement depuis le jeton stocke : permet de rester connecte
  // apres un rafraichissement de page, sans appel reseau supplementaire.
  const [user, setUser] = useState<AuthUser | null>(userFromStoredToken);

  const login = useCallback(async (username: string, password: string) => {
    const response = await authApi.login({ username, password });
    tokenStorage.set(response.accessToken);
    setUser({ username: response.username, role: response.role });
  }, []);

  const register = useCallback(async (username: string, email: string, password: string) => {
    const response = await authApi.register({ username, email, password });
    tokenStorage.set(response.accessToken);
    setUser({ username: response.username, role: response.role });
  }, []);

  const logout = useCallback(() => {
    tokenStorage.clear();
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, isAuthenticated: user !== null, login, register, logout }),
    [user, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
