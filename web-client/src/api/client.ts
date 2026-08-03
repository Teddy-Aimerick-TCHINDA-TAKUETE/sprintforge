import axios, { type AxiosError } from "axios";
import type { ApiEnvelope, ApiErrorBody } from "../types/api";

/**
 * Cle de stockage du jeton JWT. Choix assume : localStorage plutot qu'un
 * cookie httpOnly, pour rester coherent avec un backend qui renvoie le jeton
 * dans le corps JSON (et non via Set-Cookie). Compromis documente : plus simple
 * a mettre en oeuvre, au prix d'une exposition du jeton aux scripts de la page
 * (XSS) - un cookie httpOnly serait le choix a privilegier en production.
 */
const TOKEN_KEY = "sprintforge_token";

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token: string) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

/** Erreur non verifiee (mirroir de ApiException cote client JavaFX) portant le code HTTP. */
export class ApiError extends Error {
  readonly status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? "/api",
  headers: { "Content-Type": "application/json" },
});

// Intercepteur de requete : attache automatiquement "Authorization: Bearer <jwt>"
// des qu'un jeton est present, sans que chaque appel d'API n'ait a s'en soucier.
apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Intercepteur de reponse : deballe automatiquement le champ "data" de
// l'enveloppe ApiResponse<T> du backend, et traduit toute erreur HTTP en
// ApiError avec un message exploitable directement par l'interface.
apiClient.interceptors.response.use(
  (response) => {
    const envelope = response.data as ApiEnvelope<unknown>;
    response.data = envelope?.data ?? envelope;
    return response;
  },
  (error: AxiosError<ApiErrorBody>) => {
    if (error.response) {
      const body = error.response.data;
      const message = body?.message ?? `Erreur HTTP ${error.response.status}`;
      return Promise.reject(new ApiError(message, error.response.status));
    }
    return Promise.reject(new ApiError("Impossible de contacter le serveur", -1));
  },
);
