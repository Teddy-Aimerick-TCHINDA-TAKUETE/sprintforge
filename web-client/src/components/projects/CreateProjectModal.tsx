import { useState, type FormEvent } from "react";
import { Modal } from "../common/Modal";
import { ErrorBanner } from "../common/ErrorBanner";
import { projectApi } from "../../api/projectApi";
import { ApiError } from "../../api/client";

interface CreateProjectModalProps {
  onClose: () => void;
  onCreated: () => void;
}

export function CreateProjectModal({ onClose, onCreated }: CreateProjectModalProps) {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await projectApi.create({ name, description });
      onCreated();
      onClose();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Erreur inattendue");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Modal title="Nouveau projet" onClose={onClose}>
      <form onSubmit={handleSubmit} className="space-y-3.5">
        <div>
          <label className="mb-1 block text-sm font-medium text-ink">Nom</label>
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            className="w-full rounded-md border border-steel-300 px-3 py-2 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
          />
        </div>
        <div>
          <label className="mb-1 block text-sm font-medium text-ink">Description</label>
          <textarea
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={3}
            className="w-full rounded-md border border-steel-300 px-3 py-2 text-sm focus:border-ember focus:outline-none focus:ring-1 focus:ring-ember"
          />
        </div>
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
