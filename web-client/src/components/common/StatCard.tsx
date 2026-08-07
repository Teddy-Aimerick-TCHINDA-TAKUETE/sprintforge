interface StatCardProps {
  label: string;
  value: number | string;
  accent?: boolean;
}

export function StatCard({ label, value, accent = true }: StatCardProps) {
  return (
    <div className="rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
      <p className={`text-2xl font-extrabold ${accent ? "text-ember" : "text-ink"}`}>{value}</p>
      <p className="text-xs text-ink-muted">{label}</p>
    </div>
  );
}
