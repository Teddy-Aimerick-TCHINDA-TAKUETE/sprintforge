import { useEffect, useState } from "react";
import { userApi } from "../api/userApi";
import { taskApi } from "../api/taskApi";
import { ApiError } from "../api/client";
import type { UserResponse } from "../types/user";
import type { TaskResponse } from "../types/task";
import { STATUS_LABELS } from "../types/task";
import { TypeBadge } from "../components/common/TypeBadge";
import { ErrorBanner } from "../components/common/ErrorBanner";
import { TaskDetailModal } from "../components/tasks/TaskDetailModal";
import { StatCard } from "../components/common/StatCard";
import { SkeletonProfileCard, SkeletonStatCards, SkeletonTable } from "../components/common/Skeleton";

function initials(username: string): string {
  return username.slice(0, 2).toUpperCase();
}

const ROLE_LABELS: Record<string, string> = {
  ADMIN: "Administrateur",
  MANAGER: "Chef de projet",
  DEVELOPER: "Developpeur",
};

export function ProfilePage() {
  const [profile, setProfile] = useState<UserResponse | null>(null);
  const [myTasks, setMyTasks] = useState<TaskResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedTaskId, setSelectedTaskId] = useState<number | null>(null);

  function refresh() {
    setLoading(true);
    setError(null);
    Promise.all([userApi.getMe(), taskApi.getMine()])
      .then(([profileResult, tasksResult]) => {
        setProfile(profileResult);
        setMyTasks(tasksResult);
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"))
      .finally(() => setLoading(false));
  }

  useEffect(() => {
    refresh();
  }, []);

  const activeTasks = myTasks.filter((t) => t.status !== "DONE" && t.status !== "CANCELLED");
  const completedTasks = myTasks.filter((t) => t.status === "DONE");

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-extrabold text-ink">Mon profil</h1>

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      {loading && (
        <>
          <SkeletonProfileCard />
          <SkeletonStatCards />
          <SkeletonTable />
        </>
      )}

      {profile && !loading && (
        <>
          {/* --- Carte identite --- */}
          <div className="flex items-center gap-4 rounded-lg bg-white p-5 shadow-sm ring-1 ring-black/5">
            <div className="flex h-16 w-16 shrink-0 items-center justify-center rounded-full bg-ember text-xl font-extrabold text-white">
              {initials(profile.username)}
            </div>
            <div>
              <p className="text-lg font-bold text-ink">{profile.username}</p>
              <p className="text-sm text-ink-muted">{profile.email}</p>
              <span className="mt-1 inline-block rounded-full bg-steel-100 px-2.5 py-0.5 text-xs font-bold text-ink">
                {ROLE_LABELS[profile.role] ?? profile.role}
              </span>
            </div>
          </div>

          {/* --- Indicateurs rapides --- */}
          <div className="grid grid-cols-3 gap-4">
            <StatCard label="Taches actives" value={activeTasks.length} />
            <StatCard label="Taches terminees" value={completedTasks.length} />
            <StatCard label="Total assigne" value={myTasks.length} />
          </div>

          {/* --- Mes taches --- */}
          <div className="space-y-3">
            <h2 className="text-sm font-bold text-ink">Mes taches assignees</h2>

            {myTasks.length === 0 ? (
              <div className="rounded-lg border border-steel-200 bg-white py-12 text-center">
                <p className="text-3xl">📭</p>
                <p className="mt-2 text-sm text-ink-muted">Aucune tache ne vous est assignee pour l'instant.</p>
              </div>
            ) : (
              <div className="overflow-hidden rounded-lg border border-steel-200 bg-white">
                <table className="w-full text-left text-sm">
                  <thead className="bg-steel-100 text-xs uppercase text-ink-muted">
                    <tr>
                      <th className="px-4 py-3 font-bold">Type</th>
                      <th className="px-4 py-3 font-bold">Titre</th>
                      <th className="px-4 py-3 font-bold">Projet</th>
                      <th className="px-4 py-3 font-bold">Statut</th>
                      <th className="px-4 py-3 font-bold">Priorite</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-steel-100">
                    {myTasks.map((task) => (
                      <tr
                        key={task.id}
                        onClick={() => setSelectedTaskId(task.id)}
                        className="cursor-pointer transition-colors hover:bg-steel-50"
                      >
                        <td className="px-4 py-3">
                          <TypeBadge type={task.type} />
                        </td>
                        <td className="px-4 py-3 font-medium text-ink">{task.title}</td>
                        <td className="px-4 py-3 text-ink-muted">{task.projectName}</td>
                        <td className="px-4 py-3 text-ink-muted">{STATUS_LABELS[task.status]}</td>
                        <td className="px-4 py-3 text-ink-muted">{task.priority}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}

      {selectedTaskId !== null && (
        <TaskDetailModal
          taskId={selectedTaskId}
          onClose={() => setSelectedTaskId(null)}
          onChanged={refresh}
        />
      )}
    </div>
  );
}
