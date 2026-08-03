import { useCallback, useEffect, useState } from "react";
import { projectApi } from "../api/projectApi";
import { ApiError } from "../api/client";
import type { ProjectResponse } from "../types/project";
import { ProjectTable } from "../components/projects/ProjectTable";
import { CreateProjectModal } from "../components/projects/CreateProjectModal";
import { ErrorBanner } from "../components/common/ErrorBanner";

export function ProjectsPage() {
  const [projects, setProjects] = useState<ProjectResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);

  const refresh = useCallback(() => {
    setLoading(true);
    setError(null);
    projectApi
      .getAll()
      .then(setProjects)
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-extrabold text-ink">Projets</h1>
        <button
          onClick={() => setModalOpen(true)}
          className="rounded-md bg-ember px-4 py-2.5 text-sm font-bold text-white hover:bg-ember-dark"
        >
          + Nouveau projet
        </button>
      </div>

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}
      {loading ? (
        <p className="text-ink-muted">Chargement...</p>
      ) : (
        <>
          <ProjectTable projects={projects} />
          <p className="text-xs text-ink-muted">Cliquez un projet pour ouvrir son tableau de taches.</p>
        </>
      )}

      {modalOpen && (
        <CreateProjectModal onClose={() => setModalOpen(false)} onCreated={refresh} />
      )}
    </div>
  );
}
