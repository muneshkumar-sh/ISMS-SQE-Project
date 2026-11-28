
import { Inbox } from "lucide-react";

export default function EmptyState({
  title = "No records found",
  message = "There is no data to display.",
  icon: Icon = Inbox,
  action,
}) {
  return (
    <div className="flex flex-col items-center justify-center px-6 py-12 text-center">
      <div className="mb-4 rounded-full bg-slate-100 p-4">
        <Icon
          size={32}
          className="text-slate-400"
          aria-hidden="true"
        />
      </div>

      <h3 className="text-lg font-semibold text-slate-800">
        {title}
      </h3>

      <p className="mt-2 max-w-sm text-sm text-slate-500">
        {message}
      </p>

      {action && <div className="mt-5">{action}</div>}
    </div>
  );
}
