
import { FileQuestion } from "lucide-react";
import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-app-background p-6">
      <div className="max-w-md text-center">

        <div className="mx-auto mb-6 flex h-24 w-24 items-center justify-center rounded-full bg-blue-100">
          <FileQuestion
            size={48}
            className="text-primary"
          />
        </div>

        <h1 className="text-6xl font-bold text-slate-900">
          404
        </h1>

        <h2 className="mt-4 text-2xl font-semibold">
          Page Not Found
        </h2>

        <p className="mt-3 text-slate-500">
          The page you are looking for does not exist.
        </p>

        <Link
          to="/dashboard"
          className="mt-6 inline-flex rounded-lg bg-primary px-6 py-3 font-medium text-white hover:opacity-90"
        >
          Back to Dashboard
        </Link>

      </div>
    </main>
  );
}
