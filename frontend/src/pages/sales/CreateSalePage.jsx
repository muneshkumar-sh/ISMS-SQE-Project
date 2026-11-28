import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";

import {
  ShoppingCart,
  RefreshCw,
  CheckCircle,
  History,
  Receipt,
  X,
} from "lucide-react";

import { getProducts } from "../../api/productApi";
import { createSale } from "../../api/saleApi";

import { getErrorMessage } from "../../utils/apiErrors";

import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";

import SaleProductSelector from "../../components/sales/SaleProductSelector";
import SalesCart from "../../components/sales/SalesCart";
import SaleSummary from "../../components/sales/SaleSummary";

const currency = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
});

export default function CreateSalePage() {
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState([]);

  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");

  const [saleError, setSaleError] = useState("");
  const [completedSale, setCompletedSale] = useState(null);

  const [submitting, setSubmitting] = useState(false);
  const [uncertainSale, setUncertainSale] = useState(false);

  const [refreshKey, setRefreshKey] = useState(0);

  const submittingRef = useRef(false);

  // Warn before leaving during an uncertain or pending sale.
  useEffect(() => {
    if (!submitting && !uncertainSale) return;

    function handleBeforeUnload(event) {
      event.preventDefault();
      event.returnValue = "";
    }

    window.addEventListener(
      "beforeunload",
      handleBeforeUnload
    );

    return () => {
      window.removeEventListener(
        "beforeunload",
        handleBeforeUnload
      );
    };
  }, [submitting, uncertainSale]);

  // Load inventory and synchronize existing cart items.
  useEffect(() => {
    const controller = new AbortController();

    async function loadProducts() {
      try {
        const data = await getProducts(controller.signal);

        if (controller.signal.aborted) return;

        setProducts(data);

        setCart((previousCart) =>
          previousCart.map((item) => {
            const product = data.find(
              (p) => p.id === item.productId
            );

            if (!product) {
              return {
                ...item,
                availableStock: 0,
              };
            }

            return {
              ...item,
              name: product.name,
              sku: product.sku,
              unitPrice: Number(product.price),
              availableStock: product.quantity,
            };
          })
        );

        setLoadError("");
      } catch (error) {
        if (!controller.signal.aborted) {
          setLoadError(
            getErrorMessage(
              error,
              "Unable to load inventory products."
            )
          );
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
    if (submittingRef.current) return;

    setLoading(true);
    setLoadError("");
    setRefreshKey((previous) => previous + 1);
  }

  // Add one unit of a product to the cart.
  function handleAddProduct(product) {
    if (
      submittingRef.current ||
      uncertainSale ||
      loading ||
      product.quantity <= 0
    ) {
      return;
    }

    setSaleError("");
    setCompletedSale(null);

    setCart((previousCart) => {
      const existing = previousCart.find(
        (item) => item.productId === product.id
      );

      if (existing) {
        if (existing.quantity >= product.quantity) {
          return previousCart;
        }

        return previousCart.map((item) =>
          item.productId === product.id
            ? {
                ...item,
                quantity: item.quantity + 1,
                availableStock: product.quantity,
              }
            : item
        );
      }

      return [
        ...previousCart,
        {
          productId: product.id,
          name: product.name,
          sku: product.sku,
          unitPrice: Number(product.price),
          quantity: 1,
          availableStock: product.quantity,
        },
      ];
    });
  }

  // Update cart quantity.
  function handleQuantityChange(productId, quantity) {
    if (
      submittingRef.current ||
      uncertainSale ||
      !Number.isInteger(quantity) ||
      quantity < 1
    ) {
      return;
    }

    setSaleError("");

    setCart((previousCart) =>
      previousCart.map((item) => {
        if (item.productId !== productId) {
          return item;
        }

        if (quantity > item.availableStock) {
          return item;
        }

        return {
          ...item,
          quantity,
        };
      })
    );
  }

  // Remove a product from the cart.
  function handleRemove(productId) {
    if (submittingRef.current || uncertainSale) return;

    setSaleError("");

    setCart((previousCart) =>
      previousCart.filter(
        (item) => item.productId !== productId
      )
    );
  }

  function handleClearCart() {
    if (submittingRef.current || uncertainSale) return;

    if (!window.confirm("Clear all products from the cart?")) {
      return;
    }

    setCart([]);
    setSaleError("");
  }

  // Validate and submit the sale.
  async function handleSubmitSale() {
    if (
      submittingRef.current ||
      uncertainSale ||
      loading ||
      loadError
    ) {
      return;
    }

    setSaleError("");

    if (cart.length === 0) {
      setSaleError("Add at least one product.");
      return;
    }

    const invalidItem = cart.find(
      (item) =>
        !Number.isInteger(item.quantity) ||
        item.quantity <= 0 ||
        item.quantity > item.availableStock
    );

    if (invalidItem) {
      setSaleError(
        `Invalid quantity for ${invalidItem.name}.`
      );
      return;
    }

    const totalInCents = cart.reduce(
      (sum, item) =>
        sum +
        Math.round(item.unitPrice * 100) * item.quantity,
      0
    );

    if (!Number.isSafeInteger(totalInCents)) {
      setSaleError("Sale total exceeds the supported limit.");
      return;
    }

    const confirmed = window.confirm(
      `Complete this sale for an estimated ${currency.format(
        totalInCents / 100
      )}?`
    );

    if (!confirmed) return;

    const payload = {
      items: cart.map((item) => ({
        productId: item.productId,
        quantity: item.quantity,
      })),
    };

    submittingRef.current = true;
    setSubmitting(true);
    setCompletedSale(null);

    try {
      const sale = await createSale(payload);

      setCompletedSale(sale);
      setCart([]);

      // Reload stock after the successful transaction.
      setLoading(true);
      setLoadError("");
      setRefreshKey((previous) => previous + 1);
    } catch (error) {
      const status = error.response?.status;

      // A timeout, network failure or server error may
      // leave the final transaction outcome uncertain.
      if (!error.response || status >= 500) {
        setUncertainSale(true);

        setSaleError(
          "The sale outcome could not be confirmed. Check My Sales before attempting another transaction."
        );
      } else {
        setSaleError(
          getErrorMessage(
            error,
            "Unable to complete the sale."
          )
        );

        if (status === 409 || status === 404) {
          setLoading(true);
          setLoadError("");
          setRefreshKey((previous) => previous + 1);
        }
      }
    } finally {
      submittingRef.current = false;
      setSubmitting(false);
    }
  }

  function handleResolveUncertainSale() {
    const confirmed = window.confirm(
      "Have you checked My Sales and confirmed that the previous sale was not created?"
    );

    if (!confirmed) return;

    setUncertainSale(false);
    setSaleError("");
    handleRefresh();
  }

  const controlsDisabled =
    submitting || loading || uncertainSale;

  return (
    <div className="space-y-6">
      {/* Page header */}
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <ShoppingCart
              size={26}
              className="text-blue-600"
            />

            <h1 className="text-2xl font-bold text-slate-800">
              Create New Sale
            </h1>
          </div>

          <p className="mt-1 text-sm text-slate-500">
            Select products and complete a sales transaction.
          </p>
        </div>

        <div className="flex flex-wrap gap-3">
          <Link
            to="/sales/my"
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            <History size={18} />
            My Sales
          </Link>

          <button
            type="button"
            disabled={loading || submitting}
            onClick={handleRefresh}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            <RefreshCw
              size={18}
              className={loading ? "animate-spin" : ""}
            />
            Refresh Stock
          </button>
        </div>
      </div>

      {/* Successful sale */}
      {completedSale && (
        <div
          role="status"
          className="rounded-xl border border-green-200 bg-green-50 p-5"
        >
          <div className="flex items-start gap-3">
            <CheckCircle
              size={26}
              className="shrink-0 text-green-600"
            />

            <div className="flex-1">
              <h2 className="font-semibold text-green-800">
                Sale completed successfully
              </h2>

              <p className="mt-1 text-sm text-green-700">
                Sale #{completedSale.id} has been recorded
                and inventory has been updated.
              </p>

              <p className="mt-2 text-lg font-bold text-green-800">
                {currency.format(completedSale.totalAmount)}
              </p>

              <Link
                to={`/sales/my/${completedSale.id}`}
                className="mt-3 inline-flex items-center gap-2 rounded-lg bg-green-600 px-4 py-2 text-sm font-medium text-white hover:bg-green-700"
              >
                <Receipt size={16} />
                View Receipt
              </Link>
            </div>

            <button
              type="button"
              aria-label="Dismiss success message"
              onClick={() => setCompletedSale(null)}
              className="text-green-700 hover:text-green-900"
            >
              <X size={20} />
            </button>
          </div>
        </div>
      )}

      {/* Sale errors */}
      {saleError && <ErrorMessage message={saleError} />}

      {uncertainSale && (
        <div className="flex flex-wrap items-center gap-3 rounded-lg border border-orange-200 bg-orange-50 p-4">
          <Link
            to="/sales/my"
            className="rounded-lg bg-orange-600 px-4 py-2 text-sm font-medium text-white"
          >
            Check My Sales
          </Link>

          <button
            type="button"
            onClick={handleResolveUncertainSale}
            className="rounded-lg border border-orange-300 px-4 py-2 text-sm font-medium text-orange-800"
          >
            Confirm Sale Was Not Created
          </button>
        </div>
      )}

      {/* Main content */}
      {loading ? (
        <LoadingSpinner message="Loading inventory..." />
      ) : loadError ? (
        <div className="space-y-3">
          <ErrorMessage message={loadError} />

          <button
            type="button"
            onClick={handleRefresh}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white"
          >
            Try Again
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 items-start gap-6 xl:grid-cols-2">
          <SaleProductSelector
            products={products}
            cart={cart}
            onAddProduct={handleAddProduct}
            disabled={controlsDisabled}
          />

          <div className="min-w-0 space-y-6">
            <SalesCart
              cart={cart}
              onQuantityChange={handleQuantityChange}
              onRemove={handleRemove}
              onClear={handleClearCart}
              disabled={controlsDisabled}
            />

            <SaleSummary
              cart={cart}
              onSubmit={handleSubmitSale}
              submitting={submitting}
              disabled={uncertainSale || loading}
            />
          </div>
        </div>
      )}
    </div>
  );
}