export function ErrorBanner({ message, onDismiss }: { message: string; onDismiss?: () => void }) {
  return (
    <div className="flex items-start justify-between gap-3 rounded-lg border border-status-cancelled/30 bg-status-cancelled/10 px-4 py-3 text-sm text-status-cancelled">
      <span>{message}</span>
      {onDismiss && (
        <button onClick={onDismiss} className="font-bold leading-none" aria-label="Fermer">
          &times;
        </button>
      )}
    </div>
  );
}
