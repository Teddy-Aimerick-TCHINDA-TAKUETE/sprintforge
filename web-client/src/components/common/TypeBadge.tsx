import type { TaskType } from "../../types/task";
import { TYPE_LABELS } from "../../types/task";

const BADGE_COLORS: Record<TaskType, string> = {
  BUG: "bg-status-cancelled",
  FEATURE: "bg-status-progress",
  USER_STORY: "bg-status-done",
};

export function TypeBadge({ type }: { type: TaskType }) {
  return (
    <span
      className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-bold text-white ${BADGE_COLORS[type]}`}
    >
      {TYPE_LABELS[type]}
    </span>
  );
}
