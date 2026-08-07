import { useAuth } from "../../hooks/useAuth";

export function Header() {
  const { user, logout } = useAuth();

  return (
    <header className="flex items-center justify-between bg-graphite-900 px-6 py-3.5">
      <span className="text-lg font-extrabold tracking-tight text-ember">SprintForge</span>
      <div className="flex items-center gap-4">
        <span className="text-sm text-steel-200">
          {user?.username} ({user?.role})
        </span>
        <button
          onClick={logout}
          className="rounded-md bg-steel-200 px-3.5 py-2 text-sm font-medium text-ink transition-colors hover:bg-steel-300"
        >
          Deconnexion
        </button>
      </div>
    </header>
  );
}
