import { useEffect, useState } from "react";
import { projectApi } from "../api/projectApi";
import { statisticsApi } from "../api/taskApi";
import { ApiError } from "../api/client";
import type { ProjectResponse } from "../types/project";
import type { TaskStatisticsResponse } from "../types/task";
import { StatusChart } from "../components/statistics/StatusChart";
import { PriorityChart } from "../components/statistics/PriorityChart";
import { ErrorBanner } from "../components/common/ErrorBanner";
import { SkeletonCharts } from "../components/common/Skeleton";

export function StatisticsPage() {
  const [projects, setProjects] = useState<ProjectResponse[]>([]);
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [stats, setStats] = useState<TaskStatisticsResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    projectApi.getAll().then((result) => {
      setProjects(result);
      if (result.length > 0) setSelectedId(result[0].id);
    });
  }, []);

  useEffect(() => {
    if (selectedId === null) return;
    setError(null);
    setStats(null);
    statisticsApi
      .getForProject(selectedId)
      .then(setStats)
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"));
  }, [selectedId]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-extrabold text-ink">Statistiques</h1>
        <select
          value={selectedId ?? ""}
          onChange={(e) => setSelectedId(Number(e.target.value))}
          className="rounded-md border border-steel-300 px-3 py-2 text-sm focus:border-ember focus:outline-none"
        >
          {projects.map((p) => (
            <option key={p.id} value={p.id}>
              {p.name}
            </option>
          ))}
        </select>
      </div>

      {error && <ErrorBanner message={error} />}

      {projects.length === 0 && (
        <p className="text-ink-muted">Aucun projet : creez-en un pour voir ses statistiques.</p>
      )}

      {selectedId !== null && !stats && !error && <SkeletonCharts />}

      {stats && (
        <>
          <p className="text-sm text-ink-muted">
            {stats.totalTasks} tache(s) au total | effort cumule : {stats.totalEffortScore} | temps
            moyen de resolution : {stats.averageResolutionTimeHours.toFixed(1)} h
          </p>
          <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
            <StatusChart countByStatus={stats.countByStatus} />
            <PriorityChart countByPriority={stats.countByPriority} />
          </div>
          <div className="rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
            <h3 className="mb-2 text-sm font-bold text-ink">Top assignes</h3>
            {stats.topAssignees.length === 0 ? (
              <p className="text-sm text-ink-muted">Aucune tache assignee.</p>
            ) : (
              <ol className="list-inside list-decimal space-y-1 text-sm text-ink">
                {stats.topAssignees.map((username) => (
                  <li key={username}>{username}</li>
                ))}
              </ol>
            )}
          </div>
        </>
      )}
    </div>
  );
}
