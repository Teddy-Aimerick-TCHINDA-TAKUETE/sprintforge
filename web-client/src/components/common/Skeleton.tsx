/** Squelette de la carte d'identite (avatar + nom + email) pendant le chargement. */
export function SkeletonProfileCard() {
  return (
    <div className="flex animate-pulse items-center gap-4 rounded-lg bg-white p-5 shadow-sm ring-1 ring-black/5">
      <div className="h-16 w-16 shrink-0 rounded-full bg-steel-200" />
      <div className="space-y-2">
        <div className="h-4 w-32 rounded bg-steel-200" />
        <div className="h-3 w-44 rounded bg-steel-100" />
        <div className="h-4 w-20 rounded-full bg-steel-100" />
      </div>
    </div>
  );
}

/** Squelette de tableau (lignes grisees pulsantes) pendant le chargement des donnees. */
export function SkeletonTable({ rows = 4 }: { rows?: number }) {
  return (
    <div className="overflow-hidden rounded-lg border border-steel-200 bg-white">
      <div className="animate-pulse divide-y divide-steel-100">
        {Array.from({ length: rows }).map((_, i) => (
          <div key={i} className="flex items-center gap-6 px-4 py-4">
            <div className="h-3.5 w-1/5 rounded bg-steel-200" />
            <div className="h-3.5 w-2/5 rounded bg-steel-100" />
            <div className="h-3.5 w-1/6 rounded bg-steel-100" />
            <div className="h-3.5 w-1/12 rounded bg-steel-100" />
          </div>
        ))}
      </div>
    </div>
  );
}

/** Squelette de cartes d'indicateurs (StatCard) pendant le chargement. */
export function SkeletonStatCards({ count = 3 }: { count?: number }) {
  return (
    <div className="grid grid-cols-3 gap-4">
      {Array.from({ length: count }).map((_, i) => (
        <div key={i} className="animate-pulse rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
          <div className="h-7 w-12 rounded bg-steel-200" />
          <div className="mt-2.5 h-3 w-24 rounded bg-steel-100" />
        </div>
      ))}
    </div>
  );
}

/** Squelette de la zone graphiques (statistiques) pendant le calcul cote serveur. */
export function SkeletonCharts() {
  return (
    <div className="animate-pulse space-y-4">
      <div className="h-3.5 w-72 rounded bg-steel-200" />
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <div className="h-72 rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
          <div className="h-full rounded bg-steel-100" />
        </div>
        <div className="h-72 rounded-lg bg-white p-4 shadow-sm ring-1 ring-black/5">
          <div className="h-full rounded bg-steel-100" />
        </div>
      </div>
    </div>
  );
}

/** Squelette de colonnes Kanban pendant le chargement des taches d'un projet. */
export function SkeletonBoard() {
  return (
    <div className="flex animate-pulse gap-4 overflow-x-auto pb-4">
      {Array.from({ length: 4 }).map((_, col) => (
        <div key={col} className="w-64 shrink-0 space-y-2.5 rounded-lg bg-steel-100 p-3">
          <div className="h-4 w-20 rounded bg-steel-200" />
          {Array.from({ length: col === 1 ? 2 : 1 }).map((_, card) => (
            <div key={card} className="space-y-2 rounded-lg bg-white p-3 shadow-sm">
              <div className="h-4 w-16 rounded-full bg-steel-200" />
              <div className="h-3.5 w-3/4 rounded bg-steel-200" />
              <div className="h-3 w-1/2 rounded bg-steel-100" />
            </div>
          ))}
        </div>
      ))}
    </div>
  );
}
