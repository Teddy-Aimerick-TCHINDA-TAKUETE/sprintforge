import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import type { TaskStatus } from "../../types/task";
import { STATUS_LABELS } from "../../types/task";

interface StatusChartProps {
  countByStatus: Partial<Record<TaskStatus, number>>;
}

export function StatusChart({ countByStatus }: StatusChartProps) {
  const data = Object.entries(countByStatus).map(([status, count]) => ({
    status: STATUS_LABELS[status as TaskStatus],
    count,
  }));

  return (
    <div className="rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
      <h3 className="mb-3 text-sm font-bold text-ink">Repartition par statut</h3>
      <ResponsiveContainer width="100%" height={260}>
        <BarChart data={data}>
          <CartesianGrid strokeDasharray="3 3" stroke="#dce1e8" />
          <XAxis dataKey="status" tick={{ fontSize: 11 }} />
          <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
          <Tooltip />
          <Bar dataKey="count" fill="#ff6b35" radius={[4, 4, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
