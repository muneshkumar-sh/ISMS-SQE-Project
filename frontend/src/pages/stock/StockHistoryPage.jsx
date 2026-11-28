import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
  History,
  ArrowLeft,
  ArrowDownToLine,
  ArrowUpFromLine,
  SlidersHorizontal,
  RefreshCw,
  Search,
} from "lucide-react";

import { getProducts } from "../../api/productApi";
import { getStockMovements } from "../../api/stockApi";
import { getErrorMessage } from "../../utils/apiErrors";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";
import StockMovementTable from "../../components/stock/StockMovementTable";

export default function StockHistoryPage() {
  const [products, setProducts] = useState([]);
  const [productId, setProductId] = useState("");
  const [movements, setMovements] = useState([]);

  const [productsLoading, setProductsLoading] = useState(true);
  const [historyLoading, setHistoryLoading] = useState(false);

  const [productsError, setProductsError] = useState("");
  const [historyError, setHistoryError] = useState("");

  const [search, setSearch] = useState("");
  const [typeFilter, setTypeFilter] = useState("ALL");

  const [productsRefreshKey, setProductsRefreshKey] = useState(0);
  const [historyRefreshKey, setHistoryRefreshKey] = useState(0);

  // Load products for the selection dropdown.
  useEffect(() => {
    const controller = new AbortController();

    async function loadProducts() {
      setProductsLoading(true);
      setProductsError("");

      try {
        const data = await getProducts(controller.signal);

        if (!controller.signal.aborted) {
          setProducts(data);

          setProductId((previous) => {
            const exists = data.some(
              (product) => String(product.id) === previous
            );

            return exists ? previous : "";
          });
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setProductsError(getErrorMessage(requestError));
        }
      } finally {
        if (!controller.signal.aborted) {
          setProductsLoading(false);
        }
      }
    }

    loadProducts();

    return () => controller.abort();
  }, [productsRefreshKey]);

  // Load movement history for the selected product.
  useEffect(() => {
    if (!productId) return;

    const controller = new AbortController();

    async function loadHistory() {
      setHistoryLoading(true);
      setHistoryError("");
      setMovements([]);

      try {
        const data = await getStockMovements(
          productId,
          controller.signal
        );

        if (!controller.signal.aborted) {
          setMovements(data);
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setHistoryError(getErrorMessage(requestError));
        }
      } finally {
        if (!controller.signal.aborted) {
          setHistoryLoading(false);
        }
      }
    }

    loadHistory();

    return () => controller.abort();
  }, [productId, historyRefreshKey]);

  function handleProductChange(event) {
    const nextProductId = event.target.value;

    if (nextProductId === productId) return;

    setProductId(nextProductId);
    setMovements([]);
    setHistoryError("");
    setHistoryLoading(Boolean(nextProductId));
    setSearch("");
    setTypeFilter("ALL");
  }

  function handleRefresh() {
    if (productId) {
      setHistoryLoading(true);
      setHistoryRefreshKey((previous) => previous + 1);
    }

    setProductsLoading(true);
    setProductsRefreshKey((previous) => previous + 1);
  }

  const selectedProduct = products.find(
    (product) => String(product.id) === productId
  );

  const totalMovements = movements.length;

  const stockInCount = movements.filter(
    (movement) => movement.movementType === "STOCK_IN"
  ).length;

  const stockOutCount = movements.filter(
    (movement) => movement.movementType === "STOCK_OUT"
  ).length;

  const adjustmentCount = movements.filter(
    (movement) => movement.movementType === "ADJUSTMENT"
  ).length;

  const searchTerm = search.trim().toLowerCase();

  const filteredMovements = movements.filter((movement) => {
    const matchesSearch =
      String(movement.id).includes(searchTerm) ||
      (movement.reason ?? "")
        .toLowerCase()
        .includes(searchTerm);

    const matchesType =
      typeFilter === "ALL" ||
      movement.movementType === typeFilter;

    return matchesSearch && matchesType;
  });

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <Link
            to="/stock"
            className="mb-3 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-700"
          >
            <ArrowLeft size={16} />
            Back to Stock Management
          </Link>

          <h1 className="text-2xl font-bold text-slate-800">
            Stock Movement History
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            Track recorded inventory changes for each product.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={productsLoading || (Boolean(productId) && historyLoading)}
          className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          <RefreshCw
            size={17}
            className={
              productsLoading || (productId && historyLoading)
                ? "animate-spin"
                : ""
            }
          />
          Refresh
        </button>
      </div>

      {productsLoading ? (
        <LoadingSpinner message="Loading products..." />
      ) : productsError ? (
        <div className="space-y-3">
          <ErrorMessage message={productsError} />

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

          {/* Product selection */}
          <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <label
              htmlFor="history-product"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Select Product
            </label>

            <select
              id="history-product"
              value={productId}
              onChange={handleProductChange}
              className="w-full rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            >
              <option value="">
                Choose a product to view movement history
              </option>

              {products.map((product) => (
                <option key={product.id} value={product.id}>
                  {product.name} - {product.sku}
                </option>
              ))}
            </select>

            {selectedProduct && (
              <p className="mt-3 text-sm text-slate-500">
                Current stock:{" "}
                <span className="font-semibold text-slate-800">
                  {selectedProduct.quantity} units
                </span>
              </p>
            )}

            {products.length === 0 && (
              <p className="mt-3 text-sm text-slate-500">
                No inventory products are available.
              </p>
            )}

          </section>

          {!productId ? (
            <div className="rounded-xl border border-dashed border-slate-300 bg-white p-12 text-center">

              <History
                size={42}
                className="mx-auto mb-3 text-slate-300"
              />

              <h2 className="font-semibold text-slate-700">
                Select a product
              </h2>

              <p className="mt-1 text-sm text-slate-500">
                Choose a product to view its stock movement history.
              </p>

            </div>
          ) : historyLoading ? (
            <LoadingSpinner message="Loading movement history..." />
          ) : historyError ? (
            <div className="space-y-3">
              <ErrorMessage message={historyError} />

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

              {/* Movement statistics */}
              <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">

                <StatCard
                  title="Total Movements"
                  value={totalMovements}
                  icon={History}
                  variant="blue"
                  description="Recorded stock changes"
                />

                <StatCard
                  title="Stock In"
                  value={stockInCount}
                  icon={ArrowDownToLine}
                  variant="green"
                  description="Stock-in records"
                />

                <StatCard
                  title="Stock Out"
                  value={stockOutCount}
                  icon={ArrowUpFromLine}
                  variant="red"
                  description="Stock-out records"
                />

                <StatCard
                  title="Adjustments"
                  value={adjustmentCount}
                  icon={SlidersHorizontal}
                  variant="purple"
                  description="Stock correction records"
                />

              </div>

              {/* Search and movement filters */}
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
                      aria-label="Search stock movements"
                      placeholder="Search by movement ID or reason..."
                      className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                    />
                  </div>

                  <select
                    value={typeFilter}
                    onChange={(event) => setTypeFilter(event.target.value)}
                    aria-label="Filter movement type"
                    className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm text-slate-700"
                  >
                    <option value="ALL">All Movement Types</option>
                    <option value="STOCK_IN">Stock In</option>
                    <option value="STOCK_OUT">Stock Out</option>
                    <option value="ADJUSTMENT">Adjustment</option>
                  </select>

                  {(search || typeFilter !== "ALL") && (
                    <button
                      type="button"
                      onClick={() => {
                        setSearch("");
                        setTypeFilter("ALL");
                      }}
                      className="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50"
                    >
                      Clear Filters
                    </button>
                  )}

                </div>

                <p className="text-sm text-slate-500">
                  Showing {filteredMovements.length} of {movements.length} movements
                </p>

              </section>

              {/* Movement history table */}
              <StockMovementTable
                movements={filteredMovements}
                product={selectedProduct}
              />

            </>
          )}

        </>
      )}

    </div>
  );
}
