
import { AlertCircle, X } from "lucide-react";

export default function ErrorMessage({
  message,
  onDismiss,
}) {
  if (!message) return null;

  return (
    <div
      role="alert"
      className="flex items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-red-700"
    >
      <AlertCircle
        size={20}
        className="mt-0.5 shrink-0"
        aria-hidden="true"
      />

      <p className="flex-1 break-words text-sm">
        {message}
      </p>

      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          aria-label="Dismiss error"
          className="rounded p-1 hover:bg-red-100"
        >
          <X size={16} />
        </button>
      )}
    </div>
  );
}
