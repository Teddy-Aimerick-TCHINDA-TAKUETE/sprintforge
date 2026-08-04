import type { TaskResponse, TaskStatus } from "../../types/task";
import { TASK_STATUSES, STATUS_LABELS } from "../../types/task";
import { TypeBadge } from "../common/TypeBadge";

function describeExtraFields(task: TaskResponse): string {
  switch (task.type) {
    case "BUG":
      return `Severite : ${task.extraFields.severity ?? "?"}`;
    case "FEATURE":
      return `Valeur business : ${task.extraFields.businessValue ?? "?"}/10`;
    case "USER_STORY":
      return `Points : ${task.extraFields.storyPoints ?? "?"}`;
    default:
      return "";
  }
}

interface TaskCardProps {
  task: TaskResponse;
  onStatusChange: (taskId: number, newStatus: TaskStatus) => void;
  onOpenDetails: (taskId: number) => void;
}

export function TaskCard({ task, onStatusChange, onOpenDetails }: TaskCardProps) {
  return (
    <div
      onClick={() => onOpenDetails(task.id)}
      className="cursor-pointer space-y-1.5 rounded-lg bg-white p-3 shadow-sm ring-1 ring-black/5 transition-shadow hover:shadow-md"
    >
      <TypeBadge type={task.type} />
      <p className="text-sm font-bold text-ink">{task.title}</p>
      <p className="text-xs text-ink-muted">
        Priorite : {task.priority} | Effort : {task.effortScore}
      </p>
      <p className="text-xs text-ink-muted">
        {task.assigneeUsername ? `Assigne a ${task.assigneeUsername}` : "Non assigne"}
      </p>
      <p className="text-xs text-ink-muted">{describeExtraFields(task)}</p>
      <select
        value={task.status}
        onClick={(e) => e.stopPropagation()}
        onChange={(e) => onStatusChange(task.id, e.target.value as TaskStatus)}
        className="mt-1 w-full rounded-md border border-steel-300 px-2 py-1 text-xs focus:border-ember focus:outline-none"
      >
        {TASK_STATUSES.map((status) => (
          <option key={status} value={status}>
            {STATUS_LABELS[status]}
          </option>
        ))}
      </select>
      <button
        onClick={(e) => {
          e.stopPropagation();
          onOpenDetails(task.id);
        }}
        className="w-full pt-1 text-center text-xs font-medium text-ember hover:underline"
      >
        Voir le detail &amp; commentaires
      </button>
    </div>
  );
}
