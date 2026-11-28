import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
  Package,
  Boxes,
  AlertTriangle,
  PackageX,
  ArrowDownToLine,
  ArrowUpFromLine,
  SlidersHorizontal,
  History,
  RefreshCw,
  Search,
  CheckCircle,
  X,
} from "lucide-react";

import { getProducts } from "../../api/productApi";
import { getErrorMessage } from "../../utils/apiErrors";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";

import ProductsTable from "../../components/products/ProductsTable";
import StockMovementForm from "../../components/stock/StockMovementForm";

const stockOperations = [
  {
    type: "IN",
    title: "Stock In",
    description: "Add received inventory.",
    icon: ArrowDownToLine,
    style: "bg-emerald-50 text-emerald-600",
  },
  {
    type: "OUT",
    title: "Stock Out",
    description: "Remove inventory from stock.",
    icon: ArrowUpFromLine,
    style: "bg-red-50 text-red-600",
  },
  {
    type: "ADJUST",
    title: "Stock Adjustment",
    description: "Correct inventory quantities.",
    icon: SlidersHorizontal,
    style: "bg-blue-50 text-blue-600",
  },
];

export default function StockPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [search, setSearch] = useState("");
  const [stockFilter, setStockFilter] = useState("ALL");
  const [operationType, setOperationType] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    async function loadProducts() {
      setLoading(true);
      setError("");

      try {
        const data = await getProducts(controller.signal);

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

    loadProducts();

    return () => controller.abort();
  }, [refreshKey]);

  function handleRefresh() {
    setLoading(true);
    setRefreshKey((previous) => previous + 1);
  }

  function handleOpenForm(type) {
    if (loading || error || operationType || !products.length) {
      return;
    }

    setSuccess("");
    setOperationType(type);
  }

  function handleCloseForm() {
    setOperationType(null);
  }

  function handleMovementSuccess(movement) {
    const operation = stockOperations.find(
      (item) => item.type === operationType
    );

    const message = `${operation?.title ?? "Stock movement"} completed successfully.`;

    setSuccess(
      Number.isInteger(movement?.newQuantity)
        ? `${message} New stock: ${movement.newQuantity} units.`
        : message
    );

    setOperationType(null);
    handleRefresh();
  }

  const totalProducts = products.length;

  const totalUnits = products.reduce(
    (total, product) => total + product.quantity,
    0
  );

  const lowStockProducts = products.filter(
    (product) =>
      product.quantity > 0 &&
      product.quantity <= product.lowStockThreshold
  ).length;

  const outOfStockProducts = products.filter(
    (product) => product.quantity === 0
  ).length;

  const searchTerm = search.trim().toLowerCase();

  const filteredProducts = products.filter((product) => {
    const matchesSearch =
      product.name.toLowerCase().includes(searchTerm) ||
      product.sku.toLowerCase().includes(searchTerm);

    let matchesStock = true;

    if (stockFilter === "IN_STOCK") {
      matchesStock =
        product.quantity > product.lowStockThreshold;
    }

    if (stockFilter === "LOW_STOCK") {
      matchesStock =
        product.quantity > 0 &&
        product.quantity <= product.lowStockThreshold;
    }

    if (stockFilter === "OUT_OF_STOCK") {
      matchesStock = product.quantity === 0;
    }

    return matchesSearch && matchesStock;
  });

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-800">
            Stock Management
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            Manage inventory quantities and stock movements.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading || Boolean(operationType)}
          className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw
            size={17}
            className={loading ? "animate-spin" : ""}
          />
          Refresh
        </button>
      </div>

      {/* Success notification */}
      {success && (
        <div
          role="status"
          className="flex items-center gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-emerald-700"
        >
          <CheckCircle size={20} className="shrink-0" />

          <p className="flex-1 text-sm font-medium">
            {success}
          </p>

          <button
            type="button"
            onClick={() => setSuccess("")}
            aria-label="Dismiss success notification"
            className="rounded p-1 hover:bg-emerald-100"
          >
            <X size={18} />
          </button>
        </div>
      )}

      {loading ? (
        <LoadingSpinner message="Loading inventory..." />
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

          {/* Inventory statistics */}
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">

            <StatCard
              title="Total Products"
              value={totalProducts}
              icon={Package}
              variant="blue"
              description="Inventory products"
            />

            <StatCard
              title="Total Units"
              value={totalUnits}
              icon={Boxes}
              variant="green"
              description="Available inventory units"
            />

            <StatCard
              title="Low Stock"
              value={lowStockProducts}
              icon={AlertTriangle}
              variant="orange"
              description="Products below or at threshold"
            />

            <StatCard
              title="Out of Stock"
              value={outOfStockProducts}
              icon={PackageX}
              variant="red"
              description="Products with zero quantity"
            />

          </div>

          {/* Stock operation cards */}
          <div className="grid gap-4 md:grid-cols-3">

            {stockOperations.map((operation) => {
              const Icon = operation.icon;

              return (
                <button
                  key={operation.type}
                  type="button"
                  onClick={() => handleOpenForm(operation.type)}
                  disabled={
                    Boolean(operationType) ||
                    products.length === 0
                  }
                  className="rounded-xl border border-slate-200 bg-white p-5 text-left shadow-sm transition hover:border-blue-300 hover:shadow-md disabled:cursor-not-allowed disabled:opacity-60"
                >
                  <div className={`mb-4 inline-flex rounded-xl p-3 ${operation.style}`}>
                    <Icon size={26} aria-hidden="true" />
                  </div>

                  <h2 className="font-semibold text-slate-800">
                    {operation.title}
                  </h2>

                  <p className="mt-1 text-sm text-slate-500">
                    {operation.description}
                  </p>
                </button>
              );
            })}

          </div>

          {/* Empty inventory notice */}
          {products.length === 0 && (
            <div className="rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
              Create a product before recording stock movements.
              {" "}
              <Link
                to="/products"
                className="font-semibold underline"
              >
                Go to Product Management
              </Link>
            </div>
          )}

          {/* Stock movement form */}
          {operationType && (
            <StockMovementForm
              key={operationType}
              type={operationType}
              products={products}
              onSuccess={handleMovementSuccess}
              onCancel={handleCloseForm}
            />
          )}

          {/* Search and filter */}
          <div className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <h2 className="font-semibold text-slate-800">
              Current Inventory
            </h2>

            <div className="flex flex-col gap-3 md:flex-row">

              <div className="relative flex-1">

                <Search
                  size={18}
                  className="absolute left-3 top-3 text-slate-400"
                  aria-hidden="true"
                />

                <input
                  type="search"
                  aria-label="Search inventory"
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                  placeholder="Search by product name or SKU..."
                  className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                />

              </div>

              <select
                aria-label="Filter by stock status"
                value={stockFilter}
                onChange={(event) => setStockFilter(event.target.value)}
                className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm text-slate-700"
              >
                <option value="ALL">All Stock Statuses</option>
                <option value="IN_STOCK">In Stock</option>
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
              Showing {filteredProducts.length} of {products.length} products
            </p>

          </div>

          {/* Reuse existing inventory table */}
          <ProductsTable products={filteredProducts} />

          {/* Related stock pages */}
          <div className="grid gap-4 md:grid-cols-2">

            <Link
              to="/stock/history"
              className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-blue-300"
            >
              <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
                <History size={24} aria-hidden="true" />
              </div>

              <div>
                <h2 className="font-semibold text-slate-800">
                  Movement History
                </h2>

                <p className="text-sm text-slate-500">
                  View recorded stock changes.
                </p>
              </div>
            </Link>

            <Link
              to="/stock/low"
              className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-orange-300"
            >
              <div className="rounded-xl bg-orange-50 p-3 text-orange-600">
                <AlertTriangle size={24} aria-hidden="true" />
              </div>

              <div>
                <h2 className="font-semibold text-slate-800">
                  Low Stock
                </h2>

                <p className="text-sm text-slate-500">
                  Monitor products requiring restocking.
                </p>
              </div>
            </Link>

          </div>

        </>
      )}

    </div>
  );
}
