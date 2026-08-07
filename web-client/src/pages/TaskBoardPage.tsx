import { useCallback, useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { projectApi } from "../api/projectApi";
import { taskApi } from "../api/taskApi";
import { ApiError } from "../api/client";
import type { ProjectResponse } from "../types/project";
import type { TaskResponse, TaskStatus } from "../types/task";
import { KanbanBoard } from "../components/tasks/KanbanBoard";
import { CreateTaskModal } from "../components/tasks/CreateTaskModal";
import { TaskDetailModal } from "../components/tasks/TaskDetailModal";
import { ErrorBanner } from "../components/common/ErrorBanner";
import { SkeletonBoard } from "../components/common/Skeleton";

export function TaskBoardPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const id = Number(projectId);
  const navigate = useNavigate();

  const [project, setProject] = useState<ProjectResponse | null>(null);
  const [tasks, setTasks] = useState<TaskResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [createModalOpen, setCreateModalOpen] = useState(false);
  const [selectedTaskId, setSelectedTaskId] = useState<number | null>(null);

  const refresh = useCallback(() => {
    setError(null);
    Promise.all([projectApi.getById(id), taskApi.getByProject(id)])
      .then(([projectResult, tasksResult]) => {
        setProject(projectResult);
        setTasks(tasksResult);
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"))
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  async function handleStatusChange(taskId: number, newStatus: TaskStatus) {
    try {
      await taskApi.updateStatus(taskId, newStatus);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Erreur inattendue");
    } finally {
      refresh(); // resynchronise toujours avec le serveur, source de verite
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate("/projects")}
            className="rounded-md bg-steel-200 px-3 py-2 text-sm font-medium text-ink transition-colors hover:bg-steel-300"
          >
            &lt; Projets
          </button>
          <h1 className="text-2xl font-extrabold text-ink">{project?.name ?? "..."}</h1>
        </div>
        <button
          onClick={() => setCreateModalOpen(true)}
          className="rounded-md bg-ember px-4 py-2.5 text-sm font-bold text-white transition-colors hover:bg-ember-dark"
        >
          + Nouvelle tache
        </button>
      </div>

      {error && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      {loading ? (
        <SkeletonBoard />
      ) : (
        <KanbanBoard tasks={tasks} onStatusChange={handleStatusChange} onOpenDetails={setSelectedTaskId} />
      )}

      {createModalOpen && (
        <CreateTaskModal projectId={id} onClose={() => setCreateModalOpen(false)} onCreated={refresh} />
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
