import { AlertTriangle, CheckCircle } from "lucide-react";

export default function LowStockTable({ products = [] }) {
  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Table heading */}
      <div className="flex items-center gap-3 border-b border-slate-200 p-5">

        <div className="rounded-xl bg-amber-50 p-3 text-amber-600">
          <AlertTriangle size={24} aria-hidden="true" />
        </div>

        <div className="flex-1">
          <h2 className="text-lg font-semibold text-slate-800">
            Low Stock Products
          </h2>

          <p className="text-sm text-slate-500">
            Products requiring stock replenishment
          </p>
        </div>

        <span className="rounded-full bg-amber-100 px-3 py-1 text-sm font-semibold text-amber-700">
          {products.length}
        </span>

      </div>

      {products.length === 0 ? (

        /* Empty state */
        <div className="flex flex-col items-center justify-center px-4 py-12 text-center">

          <CheckCircle
            size={42}
            className="mb-3 text-emerald-500"
            aria-hidden="true"
          />

          <h3 className="font-semibold text-slate-700">
            No low-stock products
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            No products currently require stock replenishment.
          </p>

        </div>

      ) : (

        /* Product table */
        <div className="overflow-x-auto">

          <table className="w-full text-left text-sm">

            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th scope="col" className="px-5 py-4">SKU</th>
                <th scope="col" className="px-5 py-4">Product</th>
                <th scope="col" className="px-5 py-4">Current Stock</th>
                <th scope="col" className="px-5 py-4">Threshold</th>
                <th scope="col" className="px-5 py-4">Status</th>
              </tr>
            </thead>

            <tbody className="divide-y divide-slate-100">

              {products.map((product) => {

                const outOfStock = product.quantity === 0;

                return (
                  <tr
                    key={product.productId}
                    className="hover:bg-slate-50"
                  >

                    <td className="whitespace-nowrap px-5 py-4 font-medium text-slate-600">
                      {product.sku}
                    </td>

                    <td className="px-5 py-4 font-medium text-slate-800">
                      {product.name}
                    </td>

                    <td className={`px-5 py-4 font-semibold ${
                      outOfStock
                        ? "text-red-600"
                        : "text-amber-600"
                    }`}>
                      {product.quantity}
                    </td>

                    <td className="px-5 py-4 text-slate-600">
                      {product.lowStockThreshold}
                    </td>

                    <td className="whitespace-nowrap px-5 py-4">

                      <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
                        outOfStock
                          ? "bg-red-100 text-red-700"
                          : "bg-amber-100 text-amber-700"
                      }`}>
                        {outOfStock ? "Out of Stock" : "Low Stock"}
                      </span>

                    </td>

                  </tr>
                );
              })}

            </tbody>

          </table>

        </div>

      )}

    </section>
  );
}
