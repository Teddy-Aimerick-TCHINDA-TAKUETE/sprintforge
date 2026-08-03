import type { Role } from "../types/auth";

interface JwtPayload {
  sub: string;
  role?: Role;
  exp: number;
  iat: number;
}

/**
 * Decode la partie "payload" d'un JWT (base64url) sans verifier sa signature.
 * <p>
 * C'est une lecture d'affichage uniquement (retrouver qui est connecte apres
 * un rafraichissement de page) : la SEULE verification de signature qui
 * compte se fait cote serveur, a chaque appel d'API. Ne jamais faire confiance
 * a ce decodage pour une decision de securite cote client.
 */
export function decodeJwt(token: string): JwtPayload | null {
  try {
    const payload = token.split(".")[1];
    const normalized = payload.replace(/-/g, "+").replace(/_/g, "/");
    const json = decodeURIComponent(
      atob(normalized)
        .split("")
        .map((c) => "%" + c.charCodeAt(0).toString(16).padStart(2, "0"))
        .join(""),
    );
    return JSON.parse(json) as JwtPayload;
  } catch {
    return null;
  }
}

export function isTokenExpired(payload: JwtPayload): boolean {
  return payload.exp * 1000 < Date.now();
}
