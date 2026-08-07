import { NavLink } from "react-router-dom";

const LINK_BASE = "block rounded-md px-3.5 py-2.5 text-sm font-medium transition-colors";

export function Sidebar() {
  return (
    <nav className="w-44 shrink-0 space-y-1.5 bg-graphite-700 p-3">
      <NavLink
        to="/projects"
        className={({ isActive }) =>
          `${LINK_BASE} ${isActive ? "bg-ember font-bold text-white" : "text-steel-200 hover:bg-graphite-900"}`
        }
      >
        Projets
      </NavLink>
      <NavLink
        to="/statistics"
        className={({ isActive }) =>
          `${LINK_BASE} ${isActive ? "bg-ember font-bold text-white" : "text-steel-200 hover:bg-graphite-900"}`
        }
      >
        Statistiques
      </NavLink>
      <NavLink
        to="/profile"
        className={({ isActive }) =>
          `${LINK_BASE} ${isActive ? "bg-ember font-bold text-white" : "text-steel-200 hover:bg-graphite-900"}`
        }
      >
        Mon profil
      </NavLink>
    </nav>
  );
}
