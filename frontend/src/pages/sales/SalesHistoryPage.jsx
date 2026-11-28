import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
  ShoppingCart,
  History,
  RefreshCw,
  Search,
  Receipt,
  Package,
  Wallet,
} from "lucide-react";

import {
  getAllSales,
  getMySales,
} from "../../api/saleApi";

import {
  formatCurrency,
  getSaleUnits,
  sortSalesNewestFirst,
  calculateSalesRevenue,
} from "../../utils/saleUtils";

import { getErrorMessage } from "../../utils/apiErrors";
import { MANAGEMENT_ROLES } from "../../utils/constants";

import useAuth from "../../hooks/useAuth";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";

import SalesHistoryTable from "../../components/sales/SalesHistoryTable";

export default function SalesHistoryPage({
  ownSales = false,
}) {
  const { checkRole } = useAuth();

  const canManage = checkRole(MANAGEMENT_ROLES);

  const [sales, setSales] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    async function loadSales() {
      try {
        const data = ownSales
          ? await getMySales(controller.signal)
          : await getAllSales(controller.signal);

        if (!controller.signal.aborted) {
          setSales(sortSalesNewestFirst(data));
          setError("");
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setError(
            getErrorMessage(
              requestError,
              "Unable to load sales history."
            )
          );
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadSales();

    return () => controller.abort();
  }, [ownSales, refreshKey]);

  function handleRefresh() {
    setLoading(true);
    setError("");
    setRefreshKey((previous) => previous + 1);
  }

  function clearFilters() {
    setSearch("");
    setStartDate("");
    setEndDate("");
  }

  const normalizedSearch = search.trim().replace(/^#/, "");

  const invalidDateRange =
    Boolean(startDate && endDate) &&
    startDate > endDate;

  const filteredSales = invalidDateRange
    ? []
    : sales.filter((sale) => {
        const matchesSearch =
          String(sale.id).includes(normalizedSearch) ||
          (
            !ownSales &&
            String(sale.soldBy).includes(normalizedSearch)
          );

        const saleDay = String(sale.saleDate).slice(0, 10);

        const matchesStart =
          !startDate || saleDay >= startDate;

        const matchesEnd =
          !endDate || saleDay <= endDate;

        return (
          matchesSearch &&
          matchesStart &&
          matchesEnd
        );
      });

  const totalUnits = filteredSales.reduce(
    (sum, sale) => sum + getSaleUnits(sale),
    0
  );

  const totalRevenue =
    calculateSalesRevenue(filteredSales);

  return (
    <div className="space-y-6">

      {/* Page header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <History size={26} className="text-blue-600" />

            <h1 className="text-2xl font-bold text-slate-800">
              {ownSales ? "My Sales" : "Sales Management"}
            </h1>
          </div>

          <p className="mt-1 text-sm text-slate-500">
            {ownSales
              ? "View your own sales transactions and receipts."
              : "View and monitor all recorded sales transactions."}
          </p>
        </div>

        <div className="flex flex-wrap gap-3">
          <button
            type="button"
            onClick={handleRefresh}
            disabled={loading}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            <RefreshCw
              size={18}
              className={loading ? "animate-spin" : ""}
            />
            Refresh
          </button>

          {!ownSales && (
            <Link
              to="/sales/my"
              className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700"
            >
              My Sales
            </Link>
          )}

          {ownSales && canManage && (
            <Link
              to="/sales"
              className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700"
            >
              All Sales
            </Link>
          )}

          <Link
            to="/sales/new"
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
          >
            <ShoppingCart size={18} />
            New Sale
          </Link>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner message="Loading sales history..." />
      ) : error ? (
        <div className="space-y-3">
          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white"
          >
            Try Again
          </button>
        </div>
      ) : (
        <>

          {/* Statistics */}
          <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
            <StatCard
              title={ownSales ? "My Transactions" : "Total Sales"}
              value={filteredSales.length}
              icon={Receipt}
              variant="blue"
              description="Matching transactions"
            />

            <StatCard
              title="Units Sold"
              value={totalUnits}
              icon={Package}
              variant="purple"
              description="Matching sales"
            />

            <StatCard
              title={ownSales ? "My Sales Value" : "Total Revenue"}
              value={formatCurrency(totalRevenue)}
              icon={Wallet}
              variant="green"
              description="Matching sales"
            />
          </div>

          {/* Search and date filters */}
          <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <h2 className="mb-4 font-semibold text-slate-800">
              Search and Filter Sales
            </h2>

            <div className="grid grid-cols-1 items-end gap-4 md:grid-cols-2 xl:grid-cols-4">

              <div>
                <label
                  htmlFor="sale-search"
                  className="mb-1 block text-sm font-medium text-slate-700"
                >
                  Search
                </label>

                <div className="relative">
                  <Search
                    size={18}
                    className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                  />

                  <input
                    id="sale-search"
                    type="search"
                    value={search}
                    onChange={(event) =>
                      setSearch(event.target.value)
                    }
                    placeholder={
                      ownSales
                        ? "Sale ID..."
                        : "Sale or seller ID..."
                    }
                    className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-3 text-sm outline-none focus:border-blue-500"
                  />
                </div>
              </div>

              <div>
                <label
                  htmlFor="sales-start-date"
                  className="mb-1 block text-sm font-medium text-slate-700"
                >
                  Start Date
                </label>

                <input
                  id="sales-start-date"
                  type="date"
                  value={startDate}
                  onChange={(event) =>
                    setStartDate(event.target.value)
                  }
                  className="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm outline-none focus:border-blue-500"
                />
              </div>

              <div>
                <label
                  htmlFor="sales-end-date"
                  className="mb-1 block text-sm font-medium text-slate-700"
                >
                  End Date
                </label>

                <input
                  id="sales-end-date"
                  type="date"
                  value={endDate}
                  onChange={(event) =>
                    setEndDate(event.target.value)
                  }
                  className="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm outline-none focus:border-blue-500"
                />
              </div>

              <button
                type="button"
                onClick={clearFilters}
                className="rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"
              >
                Clear Filters
              </button>
            </div>

            {invalidDateRange && (
              <p
                role="alert"
                className="mt-3 text-sm text-red-600"
              >
                Start date cannot be after end date.
              </p>
            )}

            <p className="mt-4 text-sm text-slate-500">
              Showing {filteredSales.length} of {sales.length} sales
            </p>
          </section>

          <SalesHistoryTable
            sales={filteredSales}
            ownSales={ownSales}
          />
        </>
      )}
    </div>
  );
}