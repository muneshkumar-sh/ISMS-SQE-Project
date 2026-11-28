import { useEffect, useState } from "react";

import {
  Package,
  Boxes,
  Wallet,
  ShoppingCart,
  Banknote,
  CalendarDays,
  TrendingUp,
  AlertTriangle,
  PackageX,
  RefreshCw,
} from "lucide-react";

import useAuth from "../../hooks/useAuth";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";
import LowStockTable from "../../components/dashboard/LowStockTable";

import {
  getDashboardSummary,
  getLowStockProducts,
} from "../../api/dashboardApi";

import { MANAGEMENT_ROLES, hasRole } from "../../utils/constants";
import { getErrorMessage } from "../../utils/apiErrors";

const numberFormatter = new Intl.NumberFormat("en-PK");

const currencyFormatter = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

function formatNumber(value) {
  return value == null ? "—" : numberFormatter.format(value);
}

function formatCurrency(value) {
  return value == null ? "—" : currencyFormatter.format(value);
}

export default function DashboardPage() {
  const { user } = useAuth();

  const isManagement = hasRole(user, MANAGEMENT_ROLES);

  const [summary, setSummary] = useState(null);
  const [lowStockProducts, setLowStockProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [refreshKey, setRefreshKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    async function loadDashboard() {
      setLoading(true);
      setError("");

      try {
        const [dashboardData, lowStockData] = await Promise.all([
          isManagement
            ? getDashboardSummary(controller.signal)
            : Promise.resolve(null),

          getLowStockProducts(controller.signal),
        ]);

        if (!controller.signal.aborted) {
          setSummary(dashboardData);
          setLowStockProducts(lowStockData);
        }

      } catch (err) {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(err));
        }

      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadDashboard();

    return () => controller.abort();

  }, [isManagement, refreshKey, user?.username]);

  function handleRefresh() {
    setRefreshKey((previous) => previous + 1);
  }

  const statistics = summary ? [
    {
      title: "Total Products",
      value: formatNumber(summary.totalProducts),
      icon: Package,
      description: "Products in inventory",
      variant: "blue",
    },
    {
      title: "Total Stock Units",
      value: formatNumber(summary.totalUnits),
      icon: Boxes,
      description: "Total available stock units",
      variant: "cyan",
    },
    {
      title: "Inventory Value",
      value: formatCurrency(summary.inventoryValue),
      icon: Wallet,
      description: "Current inventory valuation",
      variant: "green",
    },
    {
      title: "Total Sales",
      value: formatNumber(summary.totalSales),
      icon: ShoppingCart,
      description: "All recorded sales",
      variant: "blue",
    },
    {
      title: "Total Revenue",
      value: formatCurrency(summary.totalRevenue),
      icon: Banknote,
      description: "Revenue from recorded sales",
      variant: "green",
    },
    {
      title: "Today's Sales",
      value: formatNumber(summary.todaySales),
      icon: CalendarDays,
      description: "Sales recorded today",
      variant: "purple",
    },
    {
      title: "Today's Revenue",
      value: formatCurrency(summary.todayRevenue),
      icon: TrendingUp,
      description: "Revenue recorded today",
      variant: "green",
    },
    {
      title: "Total Stock Alerts",
      value: formatNumber(summary.lowStockProducts),
      icon: AlertTriangle,
      description: "Products requiring attention",
      variant: "orange",
    },
    {
      title: "Out of Stock",
      value: formatNumber(summary.outOfStockProducts),
      icon: PackageX,
      description: "Products with zero stock",
      variant: "red",
    },
  ] : [];

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">

        <div>
          <h1 className="text-2xl font-bold text-slate-800">
            Dashboard
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            Welcome back, {user?.username}
          </p>

          <p className="mt-1 text-sm text-slate-500">
            {isManagement
              ? "Overview of inventory and sales performance."
              : "Overview of products requiring stock replenishment."}
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="flex cursor-pointer items-center gap-2 rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 shadow-sm hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
        >
          <RefreshCw
            size={17}
            className={loading ? "animate-spin" : ""}
            aria-hidden="true"
          />

          {loading ? "Refreshing..." : "Refresh"}
        </button>

      </div>

      {/* Loading state */}
      {loading && (
        <LoadingSpinner message="Loading dashboard..." />
      )}

      {/* Error state */}
      {!loading && error && (
        <div className="space-y-4">

          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            className="cursor-pointer rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
          >
            Try Again
          </button>

        </div>
      )}

      {/* Dashboard content */}
      {!loading && !error && (
        <>

          {/* Management statistics */}
          {isManagement && summary && (
            <section className="space-y-4">

              <h2 className="text-lg font-semibold text-slate-800">
                Business Overview
              </h2>

              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">

                {statistics.map((stat) => (
                  <StatCard
                    key={stat.title}
                    {...stat}
                  />
                ))}

              </div>

            </section>
          )}

          {/* Operational information for STAFF */}
          {!isManagement && (
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">

              <StatCard
                title="Total Stock Alerts"
                value={formatNumber(lowStockProducts.length)}
                icon={AlertTriangle}
                description="Products requiring replenishment"
                variant="orange"
              />

              <StatCard
                title="Out of Stock"
                value={formatNumber(
                  lowStockProducts.filter(
                    (product) => product.quantity === 0
                  ).length
                )}
                icon={PackageX}
                description="Products with zero stock"
                variant="red"
              />

            </div>
          )}

          {/* Available to all authenticated roles */}
          <LowStockTable products={lowStockProducts} />

        </>
      )}

    </div>
  );
}
