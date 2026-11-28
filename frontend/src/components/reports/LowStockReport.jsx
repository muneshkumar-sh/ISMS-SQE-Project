import {
  AlertTriangle,
  PackageX,
  Package,
  CheckCircle,
} from "lucide-react";

import StatCard from "../common/StatCard";
import LowStockTable from "../dashboard/LowStockTable";

export default function LowStockReport({ products = [] }) {
  const outOfStock = products.filter(
    (product) => product.quantity === 0
  ).length;

  const lowStock = products.filter(
    (product) =>
      product.quantity > 0 &&
      product.quantity <= product.lowStockThreshold
  ).length;

  return (
    <div className="space-y-6">

      {/* Statistics */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">

        <StatCard
          title="Total Stock Alerts"
          value={products.length}
          icon={AlertTriangle}
          variant="orange"
        />

        <StatCard
          title="Low Stock"
          value={lowStock}
          icon={Package}
          variant="blue"
          description="Positive quantity at or below threshold"
        />

        <StatCard
          title="Out of Stock"
          value={outOfStock}
          icon={PackageX}
          variant="red"
        />

      </div>

      {/* Stock alert */}
      {products.length > 0 ? (
        <div className="flex items-start gap-3 rounded-xl border border-orange-200 bg-orange-50 p-5">
          <AlertTriangle
            size={24}
            className="shrink-0 text-orange-600"
          />

          <div>
            <h3 className="font-semibold text-orange-800">
              Restocking Required
            </h3>

            <p className="mt-1 text-sm text-orange-700">
              {products.length} products are at or below their
              configured stock thresholds.
            </p>
          </div>
        </div>
      ) : (
        <div className="flex items-start gap-3 rounded-xl border border-green-200 bg-green-50 p-5">
          <CheckCircle
            size={24}
            className="shrink-0 text-green-600"
          />

          <div>
            <h3 className="font-semibold text-green-800">
              No Low Stock Alerts
            </h3>

            <p className="mt-1 text-sm text-green-700">
              No products currently meet the low-stock condition.
            </p>
          </div>
        </div>
      )}

      {/* Reuse existing table */}
      <LowStockTable products={products} />

    </div>
  );
}