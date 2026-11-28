import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
  AlertTriangle,
  Package,
  PackageX,
  RefreshCw,
  Search,
  ArrowLeft,
  Boxes,
  CheckCircle,
} from "lucide-react";

import { getLowStockProducts } from "../../api/dashboardApi";
import { getErrorMessage } from "../../utils/apiErrors";

import useAuth from "../../hooks/useAuth";
import { MANAGEMENT_ROLES } from "../../utils/constants";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";
import LowStockTable from "../../components/dashboard/LowStockTable";

export default function LowStockPage() {
  const { checkRole } = useAuth();
  const canManage = checkRole(MANAGEMENT_ROLES);

  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [stockFilter, setStockFilter] = useState("ALL");
  const [refreshKey, setRefreshKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    async function loadLowStock() {
      setLoading(true);
      setError("");

      try {
        const data = await getLowStockProducts(
          controller.signal
        );

        if (!controller.signal.aborted) {
          setProducts(data);
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(requestError));
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadLowStock();

    return () => controller.abort();
  }, [refreshKey]);

  function handleRefresh() {
    setLoading(true);
    setRefreshKey((previous) => previous + 1);
  }

  const totalAlerts = products.length;

  const lowStockCount = products.filter(
    (product) =>
      product.quantity > 0 &&
      product.quantity <= product.lowStockThreshold
  ).length;

  const outOfStockCount = products.filter(
    (product) => product.quantity === 0
  ).length;

  const searchTerm = search.trim().toLowerCase();

  const filteredProducts = products.filter((product) => {
    const matchesSearch =
      product.name.toLowerCase().includes(searchTerm) ||
      product.sku.toLowerCase().includes(searchTerm);

    let matchesStatus = true;

    if (stockFilter === "LOW_STOCK") {
      matchesStatus =
        product.quantity > 0 &&
        product.quantity <= product.lowStockThreshold;
    }

    if (stockFilter === "OUT_OF_STOCK") {
      matchesStatus = product.quantity === 0;
    }

    return matchesSearch && matchesStatus;
  });

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">

        <div>
          <Link
            to={canManage ? "/stock" : "/dashboard"}
            className="mb-3 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-700"
          >
            <ArrowLeft size={16} />

            {canManage
              ? "Back to Stock Management"
              : "Back to Dashboard"}
          </Link>

          <h1 className="text-2xl font-bold text-slate-800">
            Low Stock Monitoring
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            Monitor products requiring restocking.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw
            size={17}
            className={loading ? "animate-spin" : ""}
          />

          Refresh
        </button>

      </div>

      {loading ? (
        <LoadingSpinner message="Loading low stock products..." />
      ) : error ? (
        <div className="space-y-3">

          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700"
          >
            Try Again
          </button>

        </div>
      ) : (
        <>

          {/* Low stock statistics */}
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">

            <StatCard
              title="Total Alerts"
              value={totalAlerts}
              icon={AlertTriangle}
              variant="blue"
              description="Products requiring attention"
            />

            <StatCard
              title="Low Stock"
              value={lowStockCount}
              icon={Package}
              variant="orange"
              description="Positive stock at or below threshold"
            />

            <StatCard
              title="Out of Stock"
              value={outOfStockCount}
              icon={PackageX}
              variant="red"
              description="Products with zero quantity"
            />

          </div>

          {/* Inventory alert */}
          {totalAlerts > 0 ? (
            <div className="flex items-start gap-3 rounded-lg border border-orange-200 bg-orange-50 p-4 text-orange-800">

              <AlertTriangle
                size={20}
                className="mt-0.5 shrink-0"
              />

              <div className="flex-1">
                <p className="font-semibold">
                  Restocking Required
                </p>

                <p className="mt-1 text-sm">
                  {totalAlerts} product(s) are at or below
                  their low stock threshold.
                </p>
              </div>

            </div>
          ) : (
            <div className="flex items-center gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700">

              <CheckCircle size={20} className="shrink-0" />

              No low-stock alerts were returned.

            </div>
          )}

          {/* Search and filter */}
          <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <div className="flex flex-col gap-3 md:flex-row">

              <div className="relative flex-1">

                <Search
                  size={18}
                  className="absolute left-3 top-3 text-slate-400"
                  aria-hidden="true"
                />

                <input
                  type="search"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  aria-label="Search low stock products"
                  placeholder="Search by product name or SKU..."
                  className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                />

              </div>

              <select
                value={stockFilter}
                onChange={(event) => setStockFilter(event.target.value)}
                aria-label="Filter low stock status"
                className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm text-slate-700"
              >
                <option value="ALL">All Alerts</option>
                <option value="LOW_STOCK">Low Stock</option>
                <option value="OUT_OF_STOCK">Out of Stock</option>
              </select>

              {(search || stockFilter !== "ALL") && (
                <button
                  type="button"
                  onClick={() => {
                    setSearch("");
                    setStockFilter("ALL");
                  }}
                  className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50"
                >
                  Clear Filters
                </button>
              )}

            </div>

            <p className="text-sm text-slate-500">
              Showing {filteredProducts.length} of {totalAlerts} alerts
            </p>

          </section>

          {/* Reusable low stock table */}
          <LowStockTable products={filteredProducts} />

          {/* Management-only restocking navigation */}
          {canManage && (
            <Link
              to="/stock"
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
            >
              <Boxes size={18} />
              Manage Stock
            </Link>
          )}

        </>
      )}

    </div>
  );
}
