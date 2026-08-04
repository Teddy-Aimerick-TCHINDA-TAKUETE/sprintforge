import { useEffect, useState, type FormEvent } from "react";
import { Modal } from "../common/Modal";
import { ErrorBanner } from "../common/ErrorBanner";
import { TypeBadge } from "../common/TypeBadge";
import { taskApi } from "../../api/taskApi";
import { ApiError } from "../../api/client";
import type { CommentResponse, TaskResponse, TaskStatus } from "../../types/task";
import { STATUS_LABELS, TASK_STATUSES } from "../../types/task";

interface TaskDetailModalProps {
  taskId: number;
  onClose: () => void;
  /** Appele apres tout changement (statut ou nouveau commentaire) pour resynchroniser le tableau parent. */
  onChanged: () => void;
}

function formatDate(iso: string): string {
  return new Date(iso).toLocaleString("fr-FR", {
    dateStyle: "medium",
    timeStyle: "short",
  });
}

function describeExtraFields(task: TaskResponse): { label: string; value: string }[] {
  switch (task.type) {
    case "BUG":
      return [
        { label: "Severite", value: String(task.extraFields.severity ?? "?") },
        {
          label: "Etapes de reproduction",
          value: String(task.extraFields.stepsToReproduce ?? "(aucune)"),
        },
      ];
    case "FEATURE":
      return [{ label: "Valeur business", value: `${task.extraFields.businessValue ?? "?"} / 10` }];
    case "USER_STORY":
      return [
        { label: "Points d'histoire", value: String(task.extraFields.storyPoints ?? "?") },
        {
          label: "Criteres d'acceptation",
          value: String(task.extraFields.acceptanceCriteria ?? "(aucun)"),
        },
      ];
    default:
      return [];
  }
}

export function TaskDetailModal({ taskId, onClose, onChanged }: TaskDetailModalProps) {
  const [task, setTask] = useState<TaskResponse | null>(null);
  const [comments, setComments] = useState<CommentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [newComment, setNewComment] = useState("");
  const [submittingComment, setSubmittingComment] = useState(false);
  const [commentError, setCommentError] = useState<string | null>(null);

  function loadAll() {
    setLoading(true);
    setError(null);
    Promise.all([taskApi.getById(taskId), taskApi.getComments(taskId)])
      .then(([taskResult, commentsResult]) => {
        setTask(taskResult);
        setComments(commentsResult);
      })
      .catch((err) => setError(err instanceof ApiError ? err.message : "Erreur inattendue"))
      .finally(() => setLoading(false));
  }

  useEffect(() => {
    loadAll();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [taskId]);

  async function handleStatusChange(newStatus: TaskStatus) {
    if (!task) return;
    try {
      const updated = await taskApi.updateStatus(task.id, newStatus);
      setTask(updated);
      onChanged();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Erreur inattendue");
    }
  }

  async function handleAddComment(e: FormEvent) {
    e.preventDefault();
    if (!newComment.trim()) return;
    setCommentError(null);
    setSubmittingComment(true);
    try {
      const created = await taskApi.addComment(taskId, { content: newComment.trim() });
      setComments((prev) => [...prev, created]);
      setNewComment("");
      onChanged();
    } catch (err) {
      setCommentError(err instanceof ApiError ? err.message : "Erreur inattendue");
    } finally {
      setSubmittingComment(false);
    }
  }

  return (
    <Modal title="Detail de la tache" onClose={onClose} widthClassName="max-w-2xl">
      {loading && <p className="text-sm text-ink-muted">Chargement...</p>}
      {error && <ErrorBanner message={error} />}

      {task && !loading && (
        <div className="max-h-[75vh] space-y-5 overflow-y-auto pr-1">
          {/* --- En-tete --- */}
          <div className="space-y-2">
            <TypeBadge type={task.type} />
            <h3 className="text-lg font-bold text-ink">{task.title}</h3>
            {task.description && <p className="text-sm text-ink-muted">{task.description}</p>}
          </div>

          {/* --- Metadonnees --- */}
          <div className="grid grid-cols-2 gap-x-4 gap-y-3 rounded-md bg-steel-50 p-3 text-sm sm:grid-cols-3">
            <div>
              <span className="block text-xs uppercase text-ink-muted">Statut</span>
              <select
                value={task.status}
                onChange={(e) => handleStatusChange(e.target.value as TaskStatus)}
                className="mt-1 w-full rounded-md border border-steel-300 px-2 py-1 text-xs focus:border-ember focus:outline-none"
              >
                {TASK_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {STATUS_LABELS[status]}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <span className="block text-xs uppercase text-ink-muted">Priorite</span>
              <span className="font-medium text-ink">{task.priority}</span>
            </div>
            <div>
              <span className="block text-xs uppercase text-ink-muted">Effort</span>
              <span className="font-medium text-ink">{task.effortScore}</span>
            </div>
            <div>
              <span className="block text-xs uppercase text-ink-muted">Assigne a</span>
              <span className="font-medium text-ink">{task.assigneeUsername ?? "Non assigne"}</span>
            </div>
            <div>
              <span className="block text-xs uppercase text-ink-muted">Cree le</span>
              <span className="font-medium text-ink">{formatDate(task.createdAt)}</span>
            </div>
            <div>
              <span className="block text-xs uppercase text-ink-muted">Mis a jour le</span>
              <span className="font-medium text-ink">{formatDate(task.updatedAt)}</span>
            </div>
          </div>

          {/* --- Champs specifiques au type --- */}
          <div className="space-y-2">
            {describeExtraFields(task).map((field) => (
              <div key={field.label}>
                <span className="block text-xs uppercase text-ink-muted">{field.label}</span>
                <p className="whitespace-pre-wrap text-sm text-ink">{field.value}</p>
              </div>
            ))}
          </div>

          {/* --- Commentaires --- */}
          <div className="space-y-3 border-t border-steel-200 pt-4">
            <h4 className="text-sm font-bold text-ink">Commentaires ({comments.length})</h4>

            {comments.length === 0 ? (
              <p className="text-sm text-ink-muted">Aucun commentaire pour l'instant.</p>
            ) : (
              <ul className="space-y-3">
                {comments.map((comment) => (
                  <li key={comment.id} className="rounded-md bg-steel-50 p-3">
                    <div className="mb-1 flex items-center justify-between text-xs text-ink-muted">
                      <span className="font-bold text-ink">{comment.authorUsername}</span>
                      <span>{formatDate(comment.createdAt)}</span>
                    </div>
                    <p className="text-sm text-ink">{comment.content}</p>
                  </li>
                ))}
              </ul>
            )}

            <form onSubmit={handleAddComment} className="space-y-2">
              <textarea
                value={newComment}
                onChange={(e) => setNewComment(e.target.value)}
                placeholder="Ajouter un commentaire..."
                rows={2}
                className="w-full rounded-md border border-steel-300 px-3 py-2 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
              />
              {commentError && <ErrorBanner message={commentError} />}
              <div className="flex justify-end">
                <button
                  type="submit"
                  disabled={submittingComment || !newComment.trim()}
                  className="rounded-md bg-ember px-4 py-2 text-sm font-bold text-white hover:bg-ember-dark disabled:opacity-60"
                >
                  Commenter
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </Modal>
  );
}
