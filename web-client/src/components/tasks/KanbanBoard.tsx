import type { TaskResponse, TaskStatus } from "../../types/task";
import { TASK_STATUSES, STATUS_LABELS } from "../../types/task";
import { TaskCard } from "./TaskCard";

interface KanbanBoardProps {
  tasks: TaskResponse[];
  onStatusChange: (taskId: number, newStatus: TaskStatus) => void;
  onOpenDetails: (taskId: number) => void;
}

export function KanbanBoard({ tasks, onStatusChange, onOpenDetails }: KanbanBoardProps) {
  return (
    <div className="flex gap-4 overflow-x-auto pb-4">
      {TASK_STATUSES.map((status) => {
        const tasksForStatus = tasks.filter((t) => t.status === status);
        return (
          <div key={status} className="w-64 shrink-0 space-y-2.5 rounded-lg bg-steel-100 p-3">
            <h3 className="text-sm font-bold text-ink">
              {STATUS_LABELS[status]} ({tasksForStatus.length})
            </h3>
            <div className="space-y-2.5">
              {tasksForStatus.map((task) => (
                <TaskCard
                  key={task.id}
                  task={task}
                  onStatusChange={onStatusChange}
                  onOpenDetails={onOpenDetails}
                />
              ))}
            </div>
          </div>
        );
      })}
    </div>
  );
}
