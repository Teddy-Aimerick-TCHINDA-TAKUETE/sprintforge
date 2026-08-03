import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import { ApiError } from "../api/client";
import { ErrorBanner } from "../components/common/ErrorBanner";

export function LoginPage() {
  const { login, register } = useAuth();
  const navigate = useNavigate();

  const [registerMode, setRegisterMode] = useState(false);
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      if (registerMode) {
        await register(username, email, password);
      } else {
        await login(username, password);
      }
      navigate("/projects");
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Erreur inattendue");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-steel-50 px-4">
      <div className="w-full max-w-sm space-y-3.5 rounded-xl">
        <div className="text-center">
          <h1 className="text-4xl font-extrabold text-ink">SprintForge</h1>
          <p className="mt-1 text-sm text-ink-muted">Gestion de projets agiles</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-3.5 pt-4">
          <input
            type="text"
            placeholder="Nom d'utilisateur"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
            className="w-full rounded-md border border-steel-300 px-3.5 py-2.5 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
          />
          {registerMode && (
            <input
              type="email"
              placeholder="Email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              className="w-full rounded-md border border-steel-300 px-3.5 py-2.5 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
            />
          )}
          <input
            type="password"
            placeholder="Mot de passe"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            className="w-full rounded-md border border-steel-300 px-3.5 py-2.5 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
          />

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-md bg-ember py-2.5 text-sm font-bold text-white transition-colors hover:bg-ember-dark disabled:opacity-60"
          >
            {loading ? "Chargement..." : registerMode ? "Creer le compte" : "Se connecter"}
          </button>

          {error && <ErrorBanner message={error} />}
        </form>

        <button
          onClick={() => {
            setRegisterMode(!registerMode);
            setError(null);
          }}
          className="block w-full text-center text-sm text-ember hover:underline"
        >
          {registerMode ? "Deja un compte ? Connectez-vous" : "Pas encore de compte ? Creez-en un"}
        </button>

        <p className="text-center text-xs text-ink-muted">
          Comptes de demo : admin/Admin123! manager/Manager123! dev1/Devel123!
        </p>
      </div>
    </div>
  );
}
