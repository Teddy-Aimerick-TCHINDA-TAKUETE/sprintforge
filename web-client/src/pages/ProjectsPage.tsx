import { useCallback, useEffect, useState } from "react";
import { projectApi } from "../api/projectApi";
import { taskApi } from "../api/taskApi";
import { ApiError } from "../api/client";
import { useAuth } from "../hooks/useAuth";
import type { ProjectResponse } from "../types/project";
import { ProjectTable } from "../components/projects/ProjectTable";
import { CreateProjectModal } from "../components/projects/CreateProjectModal";
import { ErrorBanner } from "../components/common/ErrorBanner";
import { StatCard } from "../components/common/StatCard";
import { SkeletonStatCards, SkeletonTable } from "../components/common/Skeleton";

export function ProjectsPage() {
  const { user } = useAuth();
  const [projects, setProjects] = useState<ProjectResponse[]>([]);
  const [myActiveTaskCount, setMyActiveTaskCount] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);

  const refresh = useCallback(() => {
    setLoading(true);
    setError(null);
    Promise.all([projectApi.getAll(), taskApi.getMine()])
      .then(([projectsResult, myTasks]) => {
        setProjects(projectsResult);
        setMyActiveTaskCount(
          myTasks.filter((t) => t.status !== "DONE" && t.status !== "CANCELLED").length,
        );
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const totalTasks = projects.reduce((sum, p) => sum + p.taskCount, 0);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-extrabold text-ink">Bonjour, {user?.username}</h1>
        <p className="text-sm text-ink-muted">Vue d'ensemble de vos projets et de votre charge de travail.</p>
      </div>

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      {loading ? (
        <SkeletonStatCards />
      ) : (
        <div className="grid grid-cols-3 gap-4">
          <StatCard label="Projets" value={projects.length} />
          <StatCard label="Taches au total" value={totalTasks} />
          <StatCard label="Mes taches actives" value={myActiveTaskCount} />
        </div>
      )}

      <div className="flex items-center justify-between">
        <h2 className="text-lg font-bold text-ink">Projets</h2>
        <button
          onClick={() => setModalOpen(true)}
          className="rounded-md bg-ember px-4 py-2.5 text-sm font-bold text-white transition-colors hover:bg-ember-dark"
        >
          + Nouveau projet
        </button>
      </div>

      {loading ? (
        <SkeletonTable />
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
