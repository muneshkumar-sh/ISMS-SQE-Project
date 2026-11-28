import { useState } from "react";

import {
  PackagePlus,
  Pencil,
  Save,
  X,
} from "lucide-react";

import {
  createProduct,
  updateProduct,
} from "../../api/productApi";

import {
  getErrorMessage,
  getFieldErrors,
} from "../../utils/apiErrors";

import ErrorMessage from "../common/ErrorMessage";

const MAX_INTEGER = 2147483647;

const inputClass =
  "w-full rounded-lg border border-slate-200 px-3 py-2.5 text-sm text-slate-700 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100 disabled:cursor-not-allowed";

const labelClass =
  "mb-2 block text-sm font-medium text-slate-700";

function FieldError({ message }) {
  if (!message) return null;

  return (
    <p role="alert" className="mt-1 text-xs text-red-600">
      {message}
    </p>
  );
}

function isValidInteger(value) {
  return (
    /^\d+$/.test(value) &&
    Number.isInteger(Number(value)) &&
    Number(value) >= 0 &&
    Number(value) <= MAX_INTEGER
  );
}

export default function ProductForm({
  product = null,
  onSuccess,
  onCancel,
}) {
  const isEditing = Boolean(product);

  const [form, setForm] = useState({
    name: product?.name ?? "",
    sku: product?.sku ?? "",
    description: product?.description ?? "",
    price: String(product?.price ?? ""),
    quantity: String(product?.quantity ?? 0),
    lowStockThreshold: String(
      product?.lowStockThreshold ?? 5
    ),
  });

  const [errors, setErrors] = useState({});
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));

    setErrors((previous) => ({
      ...previous,
      [name]: undefined,
    }));

    setError("");
  }

  function validate() {
    const nextErrors = {};

    // Product name validation.
    if (!form.name.trim()) {
      nextErrors.name = "Product name is required.";
    } else if (form.name.trim().length > 150) {
      nextErrors.name =
        "Product name must not exceed 150 characters.";
    }

    // SKU validation.
    if (!form.sku.trim()) {
      nextErrors.sku = "SKU is required.";
    } else if (form.sku.trim().length > 50) {
      nextErrors.sku =
        "SKU must not exceed 50 characters.";
    }

    // Price validation.
    if (!form.price.trim()) {
      nextErrors.price = "Unit price is required.";
    } else if (
      !/^\d{1,8}(\.\d{1,2})?$/.test(form.price) ||
      Number(form.price) <= 0 ||
      Number(form.price) > 99999999.99
    ) {
      nextErrors.price =
        "Enter a positive price with up to 8 integer and 2 decimal digits.";
    }

    // Initial quantity validation.
    if (!isEditing && !isValidInteger(form.quantity)) {
      nextErrors.quantity =
        "Initial quantity must be a valid non-negative integer.";
    }

    // Reorder threshold validation.
    if (!isValidInteger(form.lowStockThreshold)) {
      nextErrors.lowStockThreshold =
        "Low stock threshold must be a valid non-negative integer.";
    }

    setErrors(nextErrors);

    return Object.keys(nextErrors).length === 0;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (submitting) return;

    setError("");

    if (!validate()) return;

    setSubmitting(true);

    let savedProduct;

    try {
      const payload = {
        name: form.name.trim(),
        sku: form.sku.trim(),
        description: form.description.trim(),
        price: Number(form.price),
        lowStockThreshold: Number(
          form.lowStockThreshold
        ),
      };

      if (isEditing) {
        savedProduct = await updateProduct(
          product.id,
          payload
        );
      } else {
        savedProduct = await createProduct({
          ...payload,
          quantity: Number(form.quantity),
        });
      }

    } catch (err) {
      setError(getErrorMessage(err));
      setErrors(getFieldErrors(err));
      return;

    } finally {
      setSubmitting(false);
    }

    onSuccess?.(savedProduct);
  }

  const HeadingIcon = isEditing
    ? Pencil
    : PackagePlus;

  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Form heading */}
      <div className="flex items-center justify-between gap-4 border-b border-slate-200 p-5">

        <div className="flex items-center gap-3">

          <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
            <HeadingIcon
              size={24}
              aria-hidden="true"
            />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              {isEditing
                ? "Edit Product"
                : "Add New Product"}
            </h2>

            <p className="text-sm text-slate-500">
              {isEditing
                ? "Update existing product information."
                : "Enter product information and stock details."}
            </p>
          </div>

        </div>

        <button
          type="button"
          onClick={onCancel}
          disabled={submitting}
          aria-label="Close product form"
          className="cursor-pointer rounded-lg p-2 text-slate-500 hover:bg-slate-100 disabled:opacity-50"
        >
          <X size={20} aria-hidden="true" />
        </button>

      </div>

      <form
        onSubmit={handleSubmit}
        noValidate
        className="space-y-5 p-5"
      >

        {error && (
          <ErrorMessage message={error} />
        )}

        <fieldset
          disabled={submitting}
          className="grid grid-cols-1 gap-5 md:grid-cols-2"
        >

          {/* Product name */}
          <div>
            <label
              htmlFor="product-name"
              className={labelClass}
            >
              Product Name *
            </label>

            <input
              id="product-name"
              name="name"
              type="text"
              value={form.name}
              onChange={handleChange}
              maxLength={150}
              required
              aria-invalid={Boolean(errors.name)}
              placeholder="Enter product name"
              className={inputClass}
            />

            <FieldError message={errors.name} />
          </div>

          {/* SKU */}
          <div>
            <label
              htmlFor="product-sku"
              className={labelClass}
            >
              SKU *
            </label>

            <input
              id="product-sku"
              name="sku"
              type="text"
              value={form.sku}
              onChange={handleChange}
              maxLength={50}
              required
              aria-invalid={Boolean(errors.sku)}
              placeholder="e.g. PRD-001"
              className={inputClass}
            />

            <FieldError message={errors.sku} />
          </div>

          {/* Description */}
          <div className="md:col-span-2">
            <label
              htmlFor="product-description"
              className={labelClass}
            >
              Description
            </label>

            <textarea
              id="product-description"
              name="description"
              value={form.description}
              onChange={handleChange}
              rows={3}
              aria-invalid={Boolean(errors.description)}
              placeholder="Enter product description"
              className={inputClass}
            />

            <FieldError
              message={errors.description}
            />
          </div>

          {/* Unit price */}
          <div>
            <label
              htmlFor="product-price"
              className={labelClass}
            >
              Unit Price (PKR) *
            </label>

            <input
              id="product-price"
              name="price"
              type="number"
              min="0.01"
              max="99999999.99"
              step="0.01"
              value={form.price}
              onChange={handleChange}
              required
              aria-invalid={Boolean(errors.price)}
              placeholder="0.00"
              className={inputClass}
            />

            <FieldError message={errors.price} />
          </div>

          {/* Quantity */}
          <div>
            <label
              htmlFor="product-quantity"
              className={labelClass}
            >
              {isEditing
                ? "Current Quantity"
                : "Initial Quantity *"}
            </label>

            <input
              id="product-quantity"
              name="quantity"
              type="number"
              min="0"
              max={MAX_INTEGER}
              step="1"
              value={form.quantity}
              onChange={handleChange}
              disabled={isEditing}
              required={!isEditing}
              aria-invalid={Boolean(errors.quantity)}
              className={inputClass}
            />

            {isEditing && (
              <p className="mt-1 text-xs text-slate-500">
                Use Stock Management to change quantity.
              </p>
            )}

            <FieldError
              message={errors.quantity}
            />
          </div>

          {/* Low stock threshold */}
          <div>
            <label
              htmlFor="product-threshold"
              className={labelClass}
            >
              Low Stock Threshold *
            </label>

            <input
              id="product-threshold"
              name="lowStockThreshold"
              type="number"
              min="0"
              max={MAX_INTEGER}
              step="1"
              value={form.lowStockThreshold}
              onChange={handleChange}
              required
              aria-invalid={
                Boolean(errors.lowStockThreshold)
              }
              className={inputClass}
            />

            <p className="mt-1 text-xs text-slate-500">
              A product is considered low stock when its
              quantity reaches or falls below this value.
            </p>

            <FieldError
              message={errors.lowStockThreshold}
            />
          </div>

        </fieldset>

        {/* Form actions */}
        <div className="flex flex-wrap justify-end gap-3 border-t border-slate-200 pt-5">

          <button
            type="button"
            onClick={onCancel}
            disabled={submitting}
            className="cursor-pointer rounded-lg border border-slate-200 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-50 disabled:opacity-50"
          >
            Cancel
          </button>

          <button
            type="submit"
            disabled={submitting}
            className="flex cursor-pointer items-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Save size={18} aria-hidden="true" />

            {submitting
              ? "Saving..."
              : isEditing
                ? "Save Changes"
                : "Create Product"}
          </button>

        </div>

      </form>

    </section>
  );
}
