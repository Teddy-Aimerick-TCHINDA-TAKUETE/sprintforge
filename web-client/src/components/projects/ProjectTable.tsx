import { useNavigate } from "react-router-dom";
import type { ProjectResponse } from "../../types/project";

export function ProjectTable({ projects }: { projects: ProjectResponse[] }) {
  const navigate = useNavigate();

  if (projects.length === 0) {
    return (
      <div className="rounded-lg border border-steel-200 bg-white py-16 text-center text-ink-muted">
        Aucun projet pour l'instant. Creez-en un !
      </div>
    );
  }

  return (
    <div className="overflow-hidden rounded-lg border border-steel-200 bg-white">
      <table className="w-full text-left text-sm">
        <thead className="bg-steel-100 text-xs uppercase text-ink-muted">
          <tr>
            <th className="px-4 py-3 font-bold">Nom</th>
            <th className="px-4 py-3 font-bold">Description</th>
            <th className="px-4 py-3 font-bold">Proprietaire</th>
            <th className="px-4 py-3 font-bold">Taches</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-steel-100">
          {projects.map((project) => (
            <tr
              key={project.id}
              onClick={() => navigate(`/projects/${project.id}`)}
              className="cursor-pointer transition-colors hover:bg-steel-50"
            >
              <td className="px-4 py-3 font-medium text-ink">{project.name}</td>
              <td className="max-w-md truncate px-4 py-3 text-ink-muted">{project.description}</td>
              <td className="px-4 py-3 text-ink-muted">{project.ownerUsername}</td>
              <td className="px-4 py-3 text-ink-muted">{project.taskCount}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
