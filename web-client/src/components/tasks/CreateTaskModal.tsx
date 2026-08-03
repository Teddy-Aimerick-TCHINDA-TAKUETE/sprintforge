import { useEffect, useState, type FormEvent } from "react";
import { Modal } from "../common/Modal";
import { ErrorBanner } from "../common/ErrorBanner";
import { taskApi } from "../../api/taskApi";
import { userApi } from "../../api/userApi";
import { ApiError } from "../../api/client";
import type { UserResponse } from "../../types/user";
import type { Priority, Severity, TaskType } from "../../types/task";
import { PRIORITIES, SEVERITIES, STORY_POINTS_OPTIONS, TASK_TYPES, TYPE_LABELS } from "../../types/task";

interface CreateTaskModalProps {
  projectId: number;
  onClose: () => void;
  onCreated: () => void;
}

const inputClass =
  "w-full rounded-md border border-steel-300 px-3 py-2 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember";
const labelClass = "mb-1 block text-sm font-medium text-ink";

export function CreateTaskModal({ projectId, onClose, onCreated }: CreateTaskModalProps) {
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState<TaskType>("USER_STORY");
  const [priority, setPriority] = useState<Priority>("MEDIUM");
  const [assignee, setAssignee] = useState("");
  const [users, setUsers] = useState<UserResponse[]>([]);

  const [severity, setSeverity] = useState<Severity>("MINOR");
  const [stepsToReproduce, setStepsToReproduce] = useState("");
  const [businessValue, setBusinessValue] = useState(5);
  const [storyPoints, setStoryPoints] = useState(3);
  const [acceptanceCriteria, setAcceptanceCriteria] = useState("");

  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    userApi.getAll().then(setUsers).catch(() => setUsers([]));
  }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await taskApi.create({
        title,
        description,
        projectId,
        assigneeUsername: assignee || null,
        type,
        priority,
        severity: type === "BUG" ? severity : null,
        stepsToReproduce: type === "BUG" ? stepsToReproduce : null,
        businessValue: type === "FEATURE" ? businessValue : null,
        storyPoints: type === "USER_STORY" ? storyPoints : null,
        acceptanceCriteria: type === "USER_STORY" ? acceptanceCriteria : null,
      });
      onCreated();
      onClose();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Erreur inattendue");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Modal title="Nouvelle tache" onClose={onClose} widthClassName="max-w-lg">
      <form onSubmit={handleSubmit} className="max-h-[70vh] space-y-3.5 overflow-y-auto pr-1">
        <div>
          <label className={labelClass}>Titre</label>
          <input value={title} onChange={(e) => setTitle(e.target.value)} required className={inputClass} />
        </div>
        <div>
          <label className={labelClass}>Description</label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={2}
            className={inputClass}
          />
        </div>

        <div className="grid grid-cols-2 gap-3">
          <div>
            <label className={labelClass}>Type</label>
            <select value={type} onChange={(e) => setType(e.target.value as TaskType)} className={inputClass}>
              {TASK_TYPES.map((t) => (
                <option key={t} value={t}>
                  {TYPE_LABELS[t]}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className={labelClass}>Priorite</label>
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value as Priority)}
              className={inputClass}
            >
              {PRIORITIES.map((p) => (
                <option key={p} value={p}>
                  {p}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div>
          <label className={labelClass}>Assigne a</label>
          <select value={assignee} onChange={(e) => setAssignee(e.target.value)} className={inputClass}>
            <option value="">Non assigne</option>
            {users.map((u) => (
              <option key={u.id} value={u.username}>
                {u.username}
              </option>
            ))}
          </select>
        </div>

        {type === "BUG" && (
          <div className="space-y-3.5 rounded-md bg-steel-50 p-3">
            <div>
              <label className={labelClass}>Severite</label>
              <select
                value={severity}
                onChange={(e) => setSeverity(e.target.value as Severity)}
                className={inputClass}
              >
                {SEVERITIES.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className={labelClass}>Etapes de reproduction</label>
              <textarea
                value={stepsToReproduce}
                onChange={(e) => setStepsToReproduce(e.target.value)}
                rows={2}
                className={inputClass}
              />
            </div>
          </div>
        )}

        {type === "FEATURE" && (
          <div className="rounded-md bg-steel-50 p-3">
            <label className={labelClass}>Valeur business (1-10)</label>
            <input
              type="number"
              min={1}
              max={10}
              value={businessValue}
              onChange={(e) => setBusinessValue(Number(e.target.value))}
              className={inputClass}
            />
          </div>
        )}

        {type === "USER_STORY" && (
          <div className="space-y-3.5 rounded-md bg-steel-50 p-3">
            <div>
              <label className={labelClass}>Points d'histoire</label>
              <select
                value={storyPoints}
                onChange={(e) => setStoryPoints(Number(e.target.value))}
                className={inputClass}
              >
                {STORY_POINTS_OPTIONS.map((p) => (
                  <option key={p} value={p}>
                    {p}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className={labelClass}>Criteres d'acceptation</label>
              <textarea
                value={acceptanceCriteria}
                onChange={(e) => setAcceptanceCriteria(e.target.value)}
                rows={2}
                className={inputClass}
              />
            </div>
          </div>
        )}

        {error && <ErrorBanner message={error} />}

        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-md bg-steel-200 px-4 py-2 text-sm font-medium text-ink hover:bg-steel-300"
          >
            Annuler
          </button>
          <button
            type="submit"
            disabled={submitting}
            className="rounded-md bg-ember px-4 py-2 text-sm font-bold text-white hover:bg-ember-dark disabled:opacity-60"
          >
            Creer
          </button>
        </div>
      </form>
    </Modal>
  );
}
