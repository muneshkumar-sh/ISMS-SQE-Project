import { useState } from "react";
import {
  ArrowDownToLine,
  ArrowUpFromLine,
  SlidersHorizontal,
  Save,
  X,
} from "lucide-react";

import {
  stockIn,
  stockOut,
  adjustStock,
} from "../../api/stockApi";

import {
  getErrorMessage,
  getFieldErrors,
} from "../../utils/apiErrors";

import ErrorMessage from "../common/ErrorMessage";

const MAX_INTEGER = 2147483647;
const MIN_INTEGER = -2147483648;

const operations = {
  IN: {
    title: "Stock In",
    description: "Add inventory received from suppliers.",
    icon: ArrowDownToLine,
    color: "text-emerald-600",
    submit: stockIn,
  },
  OUT: {
    title: "Stock Out",
    description: "Remove damaged, lost or other inventory.",
    icon: ArrowUpFromLine,
    color: "text-red-600",
    submit: stockOut,
  },
  ADJUST: {
    title: "Stock Adjustment",
    description: "Correct inventory using a signed quantity change.",
    icon: SlidersHorizontal,
    color: "text-blue-600",
    submit: adjustStock,
  },
};

function FieldError({ message }) {
  if (!message) return null;

  return (
    <p role="alert" className="mt-1 text-sm text-red-600">
      {message}
    </p>
  );
}

export default function StockMovementForm({
  type = "IN",
  products = [],
  initialProductId = "",
  onSuccess,
  onCancel,
}) {
  const operation = operations[type];
  const Icon = operation.icon;

  const [productId, setProductId] = useState(
    String(initialProductId)
  );

  const [quantity, setQuantity] = useState("");
  const [reason, setReason] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const selectedProduct = products.find(
    (product) => String(product.id) === productId
  );

  const currentQuantity = selectedProduct?.quantity ?? 0;
  const numericQuantity = Number(quantity);

  const quantityChange =
    type === "OUT" ? -numericQuantity : numericQuantity;

  const expectedQuantity =
    currentQuantity + quantityChange;

  const validQuantity =
    /^-?\d+$/.test(quantity) &&
    Number.isInteger(numericQuantity) &&
    numericQuantity >= MIN_INTEGER &&
    numericQuantity <= MAX_INTEGER &&
    (type === "ADJUST"
      ? numericQuantity !== 0
      : numericQuantity > 0);

  const validPreview =
    Boolean(selectedProduct) &&
    validQuantity &&
    expectedQuantity >= 0 &&
    expectedQuantity <= MAX_INTEGER;

  function validate() {
    const nextErrors = {};

    if (!selectedProduct) {
      nextErrors.productId = "Please select a product.";
    }

    if (!validQuantity) {
      nextErrors.quantityChange =
        type === "ADJUST"
          ? "Enter a valid non-zero integer adjustment."
          : "Enter a positive whole number.";
    } else if (selectedProduct) {
      if (expectedQuantity < 0) {
        nextErrors.quantityChange =
          `Insufficient stock. Available quantity: ${currentQuantity}`;
      } else if (expectedQuantity > MAX_INTEGER) {
        nextErrors.quantityChange =
          "Stock exceeds the supported quantity limit.";
      }
    }

    if (!reason.trim()) {
      nextErrors.reason = "Reason is required.";
    } else if (reason.trim().length > 255) {
      nextErrors.reason =
        "Reason must not exceed 255 characters.";
    }

    setErrors(nextErrors);

    return Object.keys(nextErrors).length === 0;
  }

  function clearError(field) {
    setErrors((previous) => ({
      ...previous,
      [field]: undefined,
    }));

    setError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (submitting) return;

    setError("");

    if (!validate()) return;

    setSubmitting(true);

    let savedMovement;

    try {
      savedMovement = await operation.submit(
        selectedProduct.id,
        {
          quantityChange: numericQuantity,
          reason: reason.trim(),
        }
      );
    } catch (requestError) {
      setError(getErrorMessage(requestError));
      setErrors(getFieldErrors(requestError));
      return;
    } finally {
      setSubmitting(false);
    }

    onSuccess?.(savedMovement);
  }

  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">

      <div className="flex items-start justify-between gap-4 border-b border-slate-200 p-5">
        <div className="flex items-center gap-3">

          <div className={`rounded-xl bg-slate-50 p-3 ${operation.color}`}>
            <Icon size={24} aria-hidden="true" />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              {operation.title}
            </h2>

            <p className="text-sm text-slate-500">
              {operation.description}
            </p>
          </div>

        </div>

        <button
          type="button"
          onClick={onCancel}
          disabled={submitting}
          aria-label="Close stock form"
          className="rounded-lg p-2 text-slate-500 hover:bg-slate-100 disabled:opacity-50"
        >
          <X size={20} />
        </button>
      </div>

      <form
        onSubmit={handleSubmit}
        noValidate
        className="space-y-5 p-5"
      >
        {error && <ErrorMessage message={error} />}

        <fieldset
          disabled={submitting}
          className="space-y-5 disabled:opacity-70"
        >

          {/* Product selection */}
          <div>
            <label
              htmlFor="stock-product"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Select Product *
            </label>

            <select
              id="stock-product"
              value={productId}
              required
              aria-invalid={Boolean(errors.productId)}
              onChange={(event) => {
                setProductId(event.target.value);
                clearError("productId");
                clearError("quantityChange");
              }}
              className="w-full rounded-lg border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            >
              <option value="">
                Choose a product
              </option>

              {products.map((product) => (
                <option
                  key={product.id}
                  value={product.id}
                >
                  {product.name} - {product.sku}
                  {" "}({product.quantity} available)
                </option>
              ))}
            </select>

            <FieldError message={errors.productId} />
          </div>

          {/* Current inventory */}
          {selectedProduct && (
            <div className="grid grid-cols-2 gap-4 rounded-lg bg-slate-50 p-4">

              <div>
                <p className="text-sm text-slate-500">
                  Current Stock
                </p>

                <p className="text-xl font-semibold text-slate-800">
                  {currentQuantity}
                </p>
              </div>

              <div>
                <p className="text-sm text-slate-500">
                  Low Stock Threshold
                </p>

                <p className="text-xl font-semibold text-slate-800">
                  {selectedProduct.lowStockThreshold}
                </p>
              </div>

            </div>
          )}

          {/* Movement quantity */}
          <div>
            <label
              htmlFor="stock-quantity"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              {type === "ADJUST"
                ? "Quantity Change *"
                : "Quantity *"}
            </label>

            <input
              id="stock-quantity"
              type="number"
              step="1"
              min={type === "ADJUST" ? MIN_INTEGER : 1}
              max={MAX_INTEGER}
              value={quantity}
              required
              aria-invalid={Boolean(errors.quantityChange)}
              onChange={(event) => {
                setQuantity(event.target.value);
                clearError("quantityChange");
              }}
              placeholder={
                type === "ADJUST"
                  ? "Example: -5 or 10"
                  : "Enter quantity"
              }
              className="w-full rounded-lg border border-slate-300 px-4 py-2.5 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            />

            {type === "ADJUST" && (
              <p className="mt-1 text-xs text-slate-500">
                Enter a positive value to increase stock
                or a negative value to decrease stock.
                This is a change, not a final stock count.
              </p>
            )}

            <FieldError message={errors.quantityChange} />
          </div>

          {/* Mandatory reason */}
          <div>
            <label
              htmlFor="stock-reason"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Reason *
            </label>

            <textarea
              id="stock-reason"
              rows={3}
              maxLength={255}
              value={reason}
              required
              aria-invalid={Boolean(errors.reason)}
              onChange={(event) => {
                setReason(event.target.value);
                clearError("reason");
              }}
              placeholder="Enter the reason for this stock movement"
              className="w-full resize-y rounded-lg border border-slate-300 px-4 py-2.5 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            />

            <p className="mt-1 text-right text-xs text-slate-400">
              {reason.length}/255
            </p>

            <FieldError message={errors.reason} />
          </div>

          {/* Estimated stock preview */}
          {validPreview && (
            <div className="rounded-xl border border-blue-100 bg-blue-50 p-4">

              <h3 className="mb-3 text-sm font-semibold text-blue-800">
                Stock Movement Preview
              </h3>

              <div className="grid grid-cols-3 gap-3">

                <div>
                  <p className="text-xs text-slate-500">
                    Previous
                  </p>
                  <p className="text-xl font-semibold text-slate-800">
                    {currentQuantity}
                  </p>
                </div>

                <div>
                  <p className="text-xs text-slate-500">
                    Change
                  </p>

                  <p className={`text-xl font-semibold ${
                    quantityChange > 0
                      ? "text-emerald-600"
                      : "text-red-600"
                  }`}>
                    {quantityChange > 0 ? "+" : ""}
                    {quantityChange}
                  </p>
                </div>

                <div>
                  <p className="text-xs text-slate-500">
                    Expected
                  </p>

                  <p className="text-xl font-semibold text-blue-700">
                    {expectedQuantity}
                  </p>
                </div>

              </div>

              <p className="mt-3 text-xs text-slate-500">
                Estimated using currently displayed stock.
                Final quantity is determined by the server.
              </p>

            </div>
          )}

        </fieldset>

        {/* Form actions */}
        <div className="flex flex-wrap justify-end gap-3 border-t border-slate-200 pt-4">

          <button
            type="button"
            onClick={onCancel}
            disabled={submitting}
            className="rounded-lg border border-slate-300 px-5 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            Cancel
          </button>

          <button
            type="submit"
            disabled={submitting || products.length === 0}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Save size={17} aria-hidden="true" />

            {submitting
              ? "Processing..."
              : `Confirm ${operation.title}`}
          </button>

        </div>

      </form>

    </section>
  );
}
