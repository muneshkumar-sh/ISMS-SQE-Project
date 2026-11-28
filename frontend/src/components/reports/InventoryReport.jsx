import {
  Package,
  Boxes,
  Wallet,
  AlertTriangle,
  PackageX,
} from "lucide-react";

import StatCard from "../common/StatCard";
import { formatCurrency } from "../../utils/saleUtils";

export default function InventoryReport({ report }) {
  const products = report.products ?? [];

  return (
    <div className="space-y-6">

      {/* Inventory statistics */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">

        <StatCard
          title="Total Products"
          value={report.totalProducts}
          icon={Package}
          variant="blue"
        />

        <StatCard
          title="Total Units"
          value={report.totalUnits}
          icon={Boxes}
          variant="purple"
        />

        <StatCard
          title="Inventory Value"
          value={formatCurrency(report.inventoryValue)}
          icon={Wallet}
          variant="green"
        />

        <StatCard
          title="Low Stock Products"
          value={report.lowStockProducts}
          icon={AlertTriangle}
          variant="orange"
          description="Includes out-of-stock products"
        />

        <StatCard
          title="Out of Stock"
          value={report.outOfStockProducts}
          icon={PackageX}
          variant="red"
        />

      </div>

      {/* Inventory table */}
      <section className="rounded-xl border border-slate-200 bg-white shadow-sm">

        <div className="border-b border-slate-200 p-5">
          <h2 className="text-lg font-semibold text-slate-800">
            Inventory Details
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            {products.length} products in inventory
          </p>
        </div>

        {products.length === 0 ? (
          <div className="p-10 text-center text-slate-500">
            No inventory products available.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full whitespace-nowrap text-left text-sm">

              <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-4">SKU</th>
                  <th className="px-4 py-4">Product</th>
                  <th className="px-4 py-4">Unit Price</th>
                  <th className="px-4 py-4">Quantity</th>
                  <th className="px-4 py-4">Threshold</th>
                  <th className="px-4 py-4">Stock Status</th>
                  <th className="px-4 py-4">Inventory Value</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-slate-100">
                {products.map((product) => (
                  <tr
                    key={product.productId}
                    className="hover:bg-slate-50"
                  >
                    <td className="px-4 py-4 font-medium text-blue-600">
                      {product.sku}
                    </td>

                    <td className="px-4 py-4 font-medium text-slate-800">
                      {product.name}
                    </td>

                    <td className="px-4 py-4">
                      {formatCurrency(product.unitPrice)}
                    </td>

                    <td className="px-4 py-4">
                      {product.quantity}
                    </td>

                    <td className="px-4 py-4">
                      {product.lowStockThreshold}
                    </td>

                    <td className="px-4 py-4">
                      <span
                        className={`rounded-full px-2.5 py-1 text-xs font-medium ${
                          product.quantity === 0
                            ? "bg-red-50 text-red-700"
                            : product.lowStock
                              ? "bg-orange-50 text-orange-700"
                              : "bg-green-50 text-green-700"
                        }`}
                      >
                        {product.quantity === 0
                          ? "Out of Stock"
                          : product.lowStock
                            ? "Low Stock"
                            : "In Stock"}
                      </span>
                    </td>

                    <td className="px-4 py-4 font-semibold text-slate-800">
                      {formatCurrency(product.inventoryValue)}
                    </td>
                  </tr>
                ))}
              </tbody>

              <tfoot className="border-t border-slate-200 bg-slate-50 font-semibold">
                <tr>
                  <td colSpan={3} className="px-4 py-4">
                    Total
                  </td>

                  <td className="px-4 py-4">
                    {report.totalUnits}
                  </td>

                  <td colSpan={2}></td>

                  <td className="px-4 py-4 text-green-700">
                    {formatCurrency(report.inventoryValue)}
                  </td>
                </tr>
              </tfoot>

            </table>
          </div>
        )}
      </section>

    </div>
  );
}