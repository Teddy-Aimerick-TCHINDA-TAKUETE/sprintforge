import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from "recharts";
import type { Priority } from "../../types/task";

const PRIORITY_COLORS: Record<Priority, string> = {
  LOW: "#8a93a3",
  MEDIUM: "#ff6b35",
  HIGH: "#e0a030",
  CRITICAL: "#d64545",
};

interface PriorityChartProps {
  countByPriority: Partial<Record<Priority, number>>;
}

export function PriorityChart({ countByPriority }: PriorityChartProps) {
  const data = Object.entries(countByPriority).map(([priority, count]) => ({
    name: `${priority} (${count})`,
    value: count,
    color: PRIORITY_COLORS[priority as Priority],
  }));

  return (
    <div className="rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
      <h3 className="mb-3 text-sm font-bold text-ink">Repartition par priorite</h3>
      <ResponsiveContainer width="100%" height={260}>
        <PieChart>
          <Pie data={data} dataKey="value" nameKey="name" outerRadius={90} label>
            {data.map((entry) => (
              <Cell key={entry.name} fill={entry.color} />
            ))}
          </Pie>
          <Tooltip />
          <Legend wrapperStyle={{ fontSize: 12 }} />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
