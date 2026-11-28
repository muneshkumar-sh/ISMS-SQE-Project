import { useEffect, useState } from "react";

import {
  Package,
  Boxes,
  AlertTriangle,
  PackageX,
  Search,
  RefreshCw,
  PackagePlus,
  CheckCircle,
  X,
} from "lucide-react";

import { getProducts } from "../../api/productApi";
import { getErrorMessage } from "../../utils/apiErrors";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";
import ProductsTable from "../../components/products/ProductsTable";
import ProductForm from "../../components/products/ProductForm";

import useAuth from "../../hooks/useAuth";
import { MANAGEMENT_ROLES } from "../../utils/constants";

export default function ProductsPage() {
  const { checkRole } = useAuth();
  const canManage = checkRole(MANAGEMENT_ROLES);

  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [stockFilter, setStockFilter] = useState("ALL");
  const [refreshKey, setRefreshKey] = useState(0);

  const [formOpen, setFormOpen] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [success, setSuccess] = useState("");

  // Retrieve products from the backend.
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

    loadProducts();

    return () => controller.abort();
  }, [refreshKey]);

  function handleRefresh() {
    setRefreshKey((previous) => previous + 1);
  }

  function handleAddProduct() {
    if (!canManage || formOpen || loading || error) return;

    setSelectedProduct(null);
    setSuccess("");
    setFormOpen(true);
  }

  function handleEditProduct(product) {
    if (!canManage || formOpen || loading || error) return;

    setSelectedProduct(product);
    setSuccess("");
    setFormOpen(true);
  }

  function handleCloseForm() {
    setFormOpen(false);
    setSelectedProduct(null);
  }

  function handleFormSuccess(savedProduct) {
    setSuccess(
      selectedProduct
        ? `Product "${savedProduct.name}" updated successfully.`
        : `Product "${savedProduct.name}" created successfully.`
    );

    handleCloseForm();
    setLoading(true);
    handleRefresh();
  }

  function clearFilters() {
    setSearch("");
    setStockFilter("ALL");
  }

  // Calculate inventory statistics.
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

  // Search and filter products.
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

  const hasFilters =
    searchTerm !== "" || stockFilter !== "ALL";

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">

        <div>
          <h1 className="text-2xl font-bold text-slate-800">
            Product Management
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            View and manage inventory products and stock availability.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">

          {canManage && (
            <button
              type="button"
              onClick={handleAddProduct}
              disabled={loading || formOpen || Boolean(error)}
              className="flex cursor-pointer items-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white shadow-sm hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
            >
              <PackagePlus size={18} aria-hidden="true" />
              Add Product
            </button>
          )}

          <button
            type="button"
            onClick={handleRefresh}
            disabled={loading || formOpen}
            className="flex cursor-pointer items-center gap-2 rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 shadow-sm hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <RefreshCw
              size={18}
              className={loading ? "animate-spin" : ""}
              aria-hidden="true"
            />

            Refresh
          </button>

        </div>

      </div>

      {/* Success notification */}
      {success && (
        <div
          role="status"
          className="flex items-center justify-between gap-3 rounded-lg border border-green-200 bg-green-50 p-4 text-sm text-green-700"
        >
          <div className="flex items-center gap-2">
            <CheckCircle size={20} aria-hidden="true" />
            <span>{success}</span>
          </div>

          <button
            type="button"
            onClick={() => setSuccess("")}
            aria-label="Dismiss success notification"
            className="cursor-pointer rounded p-1 hover:bg-green-100"
          >
            <X size={18} aria-hidden="true" />
          </button>
        </div>
      )}

      {/* Loading state */}
      {loading && (
        <LoadingSpinner message="Loading products..." />
      )}

      {/* Error state */}
      {!loading && error && (
        <div className="space-y-3">

          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            className="cursor-pointer rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white hover:opacity-90"
          >
            Try Again
          </button>

        </div>
      )}

      {!loading && !error && (
        <>

          {/* Create and edit product form */}
          {canManage && formOpen && (
            <ProductForm
              key={selectedProduct?.id ?? "new"}
              product={selectedProduct}
              onSuccess={handleFormSuccess}
              onCancel={handleCloseForm}
            />
          )}

          {/* Statistics */}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

            <StatCard
              title="Total Products"
              value={totalProducts}
              icon={Package}
              description="Registered inventory products"
              variant="blue"
            />

            <StatCard
              title="Total Units"
              value={totalUnits.toLocaleString("en-PK")}
              icon={Boxes}
              description="Available inventory units"
              variant="green"
            />

            <StatCard
              title="Low Stock"
              value={lowStockProducts}
              icon={AlertTriangle}
              description="Positive stock at or below threshold"
              variant="orange"
            />

            <StatCard
              title="Out of Stock"
              value={outOfStockProducts}
              icon={PackageX}
              description="Products with zero quantity"
              variant="red"
            />

          </div>

          {/* Search and filters */}
          <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <div className="flex flex-wrap items-end gap-4">

              {/* Search */}
              <div className="min-w-56 flex-1">

                <label
                  htmlFor="product-search"
                  className="mb-2 block text-sm font-medium text-slate-700"
                >
                  Search Products
                </label>

                <div className="relative">

                  <Search
                    size={18}
                    className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                    aria-hidden="true"
                  />

                  <input
                    id="product-search"
                    type="search"
                    value={search}
                    onChange={(event) =>
                      setSearch(event.target.value)
                    }
                    placeholder="Search by name or SKU..."
                    className="w-full rounded-lg border border-slate-200 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                  />

                </div>

              </div>

              {/* Stock status filter */}
              <div className="w-full sm:w-56">

                <label
                  htmlFor="stock-filter"
                  className="mb-2 block text-sm font-medium text-slate-700"
                >
                  Stock Status
                </label>

                <select
                  id="stock-filter"
                  value={stockFilter}
                  onChange={(event) =>
                    setStockFilter(event.target.value)
                  }
                  className="w-full cursor-pointer rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-700 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                >
                  <option value="ALL">
                    All Stock Statuses
                  </option>

                  <option value="IN_STOCK">
                    In Stock
                  </option>

                  <option value="LOW_STOCK">
                    Low Stock
                  </option>

                  <option value="OUT_OF_STOCK">
                    Out of Stock
                  </option>
                </select>

              </div>

              {hasFilters && (
                <button
                  type="button"
                  onClick={clearFilters}
                  className="cursor-pointer rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-50"
                >
                  Clear Filters
                </button>
              )}

            </div>

            <p
              role="status"
              className="mt-4 text-sm text-slate-500"
            >
              Showing {filteredProducts.length} of{" "}
              {totalProducts} products
            </p>

          </section>

          {/* Product records */}
          <ProductsTable
            products={filteredProducts}
            onEdit={
              canManage && !formOpen
                ? handleEditProduct
                : undefined
            }
          />

        </>
      )}

    </div>
  );
}

