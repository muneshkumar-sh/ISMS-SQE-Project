
const styles = {
  active: "bg-green-100 text-green-700",
  inactive: "bg-slate-200 text-slate-600",
  "in stock": "bg-green-100 text-green-700",
  "low stock": "bg-amber-100 text-amber-700",
  "out of stock": "bg-red-100 text-red-700",
  completed: "bg-green-100 text-green-700",
  pending: "bg-amber-100 text-amber-700",
  owner: "bg-purple-100 text-purple-700",
  manager: "bg-blue-100 text-blue-700",
  staff: "bg-slate-100 text-slate-700",
};

export default function StatusBadge({ status }) {
  const label = String(status ?? "Unknown")
    .replaceAll("_", " ");

  const key = label.toLowerCase();

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-1 text-xs font-medium capitalize ${
        styles[key] || "bg-slate-100 text-slate-700"
      }`}
    >
      {label.toLowerCase()}
    </span>
  );
}
