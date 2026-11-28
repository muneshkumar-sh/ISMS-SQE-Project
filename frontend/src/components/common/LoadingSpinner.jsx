
import { LoaderCircle } from "lucide-react";

export default function LoadingSpinner({
  message = "Loading...",
  fullScreen = false,
}) {
  return (
    <div
      role="status"
      className={`flex flex-col items-center justify-center gap-3 ${
        fullScreen ? "min-h-screen" : "py-12"
      }`}
    >
      <LoaderCircle
        size={36}
        className="animate-spin text-primary"
        aria-hidden="true"
      />

      <p className="text-sm text-slate-500">
        {message}
      </p>
    </div>
  );
}
