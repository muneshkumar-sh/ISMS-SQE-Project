import {
  History,
  ArrowDownToLine,
  ArrowUpFromLine,
  SlidersHorizontal,
  Package,
} from "lucide-react";

const movementStyles = {
  STOCK_IN: {
    label: "Stock In",
    icon: ArrowDownToLine,
    className: "bg-emerald-100 text-emerald-700",
  },
  STOCK_OUT: {
    label: "Stock Out",
    icon: ArrowUpFromLine,
    className: "bg-red-100 text-red-700",
  },
  ADJUSTMENT: {
    label: "Adjustment",
    icon: SlidersHorizontal,
    className: "bg-blue-100 text-blue-700",
  },
};

function formatDate(value) {
  if (!value) return "-";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "-";
  }

  return date.toLocaleString("en-PK", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

function formatQuantity(value) {
  return Number(value).toLocaleString("en-PK");
}

function MovementBadge({ type }) {
  const style = movementStyles[type] ?? {
    label: type || "Unknown",
    icon: Package,
    className: "bg-slate-100 text-slate-700",
  };

  const Icon = style.icon;

  return (
    <span
      className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-3 py-1 text-xs font-semibold ${style.className}`}
    >
      <Icon size={14} aria-hidden="true" />
      {style.label}
    </span>
  );
}

export default function StockMovementTable({
  movements = [],
  product = null,
}) {
  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Table heading */}
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 p-5">

        <div className="flex items-center gap-3">

          <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
            <History size={24} aria-hidden="true" />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              Stock Movement History
            </h2>

            <p className="text-sm text-slate-500">
              {product
                ? `${product.name} - ${product.sku}`
                : "Recorded inventory stock changes"}
            </p>
          </div>

        </div>

        <span className="rounded-full bg-slate-100 px-3 py-1 text-sm font-medium text-slate-600">
          {movements.length} movements
        </span>

      </div>

      {movements.length === 0 ? (

        /* Empty state */
        <div className="flex flex-col items-center justify-center px-4 py-12 text-center">

          <History
            size={42}
            className="mb-3 text-slate-300"
            aria-hidden="true"
          />

          <h3 className="font-semibold text-slate-700">
            No stock movements found
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            No movement records match the current selection.
          </p>

        </div>

      ) : (

        <div className="overflow-x-auto">

          <table className="w-full text-left text-sm">

            <thead className="bg-slate-50 text-xs uppercase text-slate-500">

              <tr>
                <th scope="col" className="px-5 py-4">
                  ID
                </th>

                <th scope="col" className="px-5 py-4">
                  Movement Type
                </th>

                <th scope="col" className="px-5 py-4">
                  Previous Qty
                </th>

                <th scope="col" className="px-5 py-4">
                  Change
                </th>

                <th scope="col" className="px-5 py-4">
                  New Qty
                </th>

                <th scope="col" className="px-5 py-4">
                  Reason
                </th>

                <th scope="col" className="px-5 py-4">
                  Date and Time
                </th>
              </tr>

            </thead>

            <tbody className="divide-y divide-slate-100">

              {movements.map((movement) => (

                <tr
                  key={movement.id}
                  className="hover:bg-slate-50"
                >

                  {/* Movement ID */}
                  <td className="whitespace-nowrap px-5 py-4 font-medium text-slate-500">
                    #{movement.id}
                  </td>

                  {/* Movement type */}
                  <td className="px-5 py-4">
                    <MovementBadge
                      type={movement.movementType}
                    />
                  </td>

                  {/* Previous quantity */}
                  <td className="px-5 py-4 text-slate-600">
                    {formatQuantity(
                      movement.previousQuantity
                    )}
                  </td>

                  {/* Signed quantity change */}
                  <td className="px-5 py-4">

                    <span
                      className={`font-semibold ${
                        movement.quantityChange > 0
                          ? "text-emerald-600"
                          : movement.quantityChange < 0
                            ? "text-red-600"
                            : "text-slate-600"
                      }`}
                    >
                      {movement.quantityChange > 0
                        ? "+"
                        : ""}
                      {formatQuantity(
                        movement.quantityChange
                      )}
                    </span>

                  </td>

                  {/* New quantity */}
                  <td className="px-5 py-4 font-semibold text-slate-800">
                    {formatQuantity(
                      movement.newQuantity
                    )}
                  </td>

                  {/* Movement reason */}
                  <td className="min-w-48 px-5 py-4">

                    <p
                      title={movement.reason}
                      className="max-w-64 truncate text-slate-600"
                    >
                      {movement.reason}
                    </p>

                  </td>

                  {/* Movement timestamp */}
                  <td className="whitespace-nowrap px-5 py-4 text-xs text-slate-500">
                    {formatDate(
                      movement.createdAt
                    )}
                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

      )}

    </section>
  );
}
