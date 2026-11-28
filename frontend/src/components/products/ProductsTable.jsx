import {
  Package,
  Pencil,
  CheckCircle,
  AlertTriangle,
  PackageX,
} from "lucide-react";

const currencyFormatter = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

function formatPrice(price) {
  return currencyFormatter.format(Number(price));
}

function StockStatus({ quantity, threshold }) {
  if (quantity === 0) {
    return (
      <span className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-full bg-red-100 px-3 py-1 text-xs font-semibold text-red-700">
        <PackageX size={14} aria-hidden="true" />
        Out of Stock
      </span>
    );
  }

  if (quantity <= threshold) {
    return (
      <span className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-full bg-orange-100 px-3 py-1 text-xs font-semibold text-orange-700">
        <AlertTriangle size={14} aria-hidden="true" />
        Low Stock
      </span>
    );
  }

  return (
    <span className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-700">
      <CheckCircle size={14} aria-hidden="true" />
      In Stock
    </span>
  );
}

export default function ProductsTable({
  products = [],
  onEdit,
  busyProductId = null,
}) {
  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Table heading */}
      <div className="flex items-center justify-between gap-3 border-b border-slate-200 p-5">

        <div className="flex items-center gap-3">

          <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
            <Package size={24} aria-hidden="true" />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              Inventory Products
            </h2>

            <p className="text-sm text-slate-500">
              View product details and stock availability
            </p>
          </div>

        </div>

        <span className="rounded-full bg-slate-100 px-3 py-1 text-sm font-medium text-slate-600">
          {products.length} products
        </span>

      </div>

      {products.length === 0 ? (

        /* Empty state */
        <div className="flex flex-col items-center justify-center px-4 py-12 text-center">

          <Package
            size={42}
            className="mb-3 text-slate-300"
            aria-hidden="true"
          />

          <h3 className="font-semibold text-slate-700">
            No products found
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            No products match the current selection.
          </p>

        </div>

      ) : (

        <div className="overflow-x-auto">

          <table className="w-full text-left text-sm">

            <thead className="bg-slate-50 text-xs uppercase text-slate-500">

              <tr>
                <th scope="col" className="px-5 py-4">
                  Product
                </th>

                <th scope="col" className="px-5 py-4">
                  Unit Price
                </th>

                <th scope="col" className="px-5 py-4">
                  Quantity
                </th>

                <th scope="col" className="px-5 py-4">
                  Threshold
                </th>

                <th scope="col" className="px-5 py-4">
                  Stock Status
                </th>

                {onEdit && (
                  <th scope="col" className="px-5 py-4">
                    Actions
                  </th>
                )}
              </tr>

            </thead>

            <tbody className="divide-y divide-slate-100">

              {products.map((product) => (

                <tr
                  key={product.id}
                  className="hover:bg-slate-50"
                >

                  {/* Product identity */}
                  <td className="min-w-60 px-5 py-4">

                    <div className="flex items-center gap-3">

                      <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-lg bg-blue-50 text-blue-600">
                        <Package
                          size={22}
                          aria-hidden="true"
                        />
                      </div>

                      <div className="min-w-0">

                        <p className="font-semibold text-slate-800">
                          {product.name}
                        </p>

                        <p className="mt-0.5 text-xs text-slate-500">
                          SKU: {product.sku}
                        </p>

                        {product.description && (
                          <p
                            title={product.description}
                            className="mt-1 max-w-56 truncate text-xs text-slate-400"
                          >
                            {product.description}
                          </p>
                        )}

                      </div>

                    </div>

                  </td>

                  {/* Unit price */}
                  <td className="whitespace-nowrap px-5 py-4 font-medium text-slate-700">
                    {formatPrice(product.price)}
                  </td>

                  {/* Available quantity */}
                  <td className="px-5 py-4">

                    <span className={`font-semibold ${
                      product.quantity === 0
                        ? "text-red-600"
                        : product.quantity <= product.lowStockThreshold
                          ? "text-orange-600"
                          : "text-slate-700"
                    }`}>
                      {product.quantity.toLocaleString("en-PK")}
                    </span>

                  </td>

                  {/* Low stock threshold */}
                  <td className="px-5 py-4 text-slate-500">
                    {product.lowStockThreshold}
                  </td>

                  {/* Stock availability */}
                  <td className="px-5 py-4">

                    <StockStatus
                      quantity={product.quantity}
                      threshold={product.lowStockThreshold}
                    />

                  </td>

                  {/* Management actions */}
                  {onEdit && (
                    <td className="px-5 py-4">

                      <button
                        type="button"
                        onClick={() => onEdit(product)}
                        disabled={busyProductId === product.id}
                        title="Edit product"
                        aria-label={`Edit ${product.name}`}
                        className="cursor-pointer rounded-lg p-2 text-blue-600 hover:bg-blue-50 disabled:cursor-not-allowed disabled:opacity-50"
                      >
                        <Pencil
                          size={18}
                          aria-hidden="true"
                        />
                      </button>

                    </td>
                  )}

                </tr>

              ))}

            </tbody>

          </table>

        </div>

      )}

    </section>
  );
}
