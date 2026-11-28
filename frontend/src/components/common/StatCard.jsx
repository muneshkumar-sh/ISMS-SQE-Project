export default function StatCard({
  title,
  value,
  icon,
  description,
  variant = "blue",
}) {
  const Icon = icon;

  const variants = {
    blue: "bg-blue-50 text-blue-600",
    green: "bg-emerald-50 text-emerald-600",
    orange: "bg-amber-50 text-amber-600",
    red: "bg-red-50 text-red-600",
    purple: "bg-purple-50 text-purple-600",
    cyan: "bg-cyan-50 text-cyan-600",
  };

  return (
    <article className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition-shadow hover:shadow-md">

      <div className="flex items-start justify-between gap-3">

        <div className="min-w-0 flex-1">

          <p className="text-sm font-medium text-slate-500">
            {title}
          </p>

          <p className="mt-3 break-words text-2xl font-bold text-slate-800">
            {value ?? "—"}
          </p>

        </div>

        {Icon && (
          <div
            className={`shrink-0 rounded-xl p-3 ${
              variants[variant] || variants.blue
            }`}
          >
            <Icon size={24} aria-hidden="true" />
          </div>
        )}

      </div>

      {description && (
        <p className="mt-3 text-xs text-slate-500">
          {description}
        </p>
      )}

    </article>
  );
}
