import { useState } from "react";

import {
  Search,
  Package,
  Plus,
  PackageX,
  ShoppingCart,
} from "lucide-react";

const currencyFormatter = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export default function SaleProductSelector({
  products = [],
  cart = [],
  onAddProduct,
  disabled = false,
}) {
  const [search, setSearch] = useState("");

  const normalizedSearch = search.trim().toLowerCase();

  const filteredProducts = products.filter((product) => {
    return (
      product.name.toLowerCase().includes(normalizedSearch) ||
      product.sku.toLowerCase().includes(normalizedSearch)
    );
  });

  function getCartQuantity(productId) {
    const cartItem = cart.find(
      (item) => item.productId === productId
    );

    return cartItem?.quantity ?? 0;
  }

  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Header */}
      <div className="border-b border-slate-200 p-5">
        <div className="flex items-center gap-3">
          <div className="rounded-lg bg-blue-50 p-2 text-blue-600">
            <Package size={22} />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              Select Products
            </h2>

            <p className="text-sm text-slate-500">
              Search and add products to the sales cart.
            </p>
          </div>
        </div>

        {/* Search */}
        <div className="relative mt-5">
          <Search
            size={18}
            className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
          />

          <input
            type="search"
            aria-label="Search products by name or SKU"
            placeholder="Search by product name or SKU..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            disabled={disabled}
            className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
          />
        </div>
      </div>

      {/* Product count */}
      <div className="flex items-center justify-between border-b border-slate-100 px-5 py-3">
        <p className="text-sm text-slate-500">
          {filteredProducts.length} of {products.length} products
        </p>

        {search && (
          <button
            type="button"
            onClick={() => setSearch("")}
            disabled={disabled}
            className="text-sm font-medium text-blue-600 hover:text-blue-700 disabled:opacity-50"
          >
            Clear search
          </button>
        )}
      </div>

      {/* Product list */}
      <div className="max-h-[500px] overflow-y-auto">

        {filteredProducts.length === 0 ? (
          <div className="flex flex-col items-center px-5 py-12 text-center">
            <PackageX
              size={42}
              className="mb-3 text-slate-300"
            />

            <h3 className="font-semibold text-slate-700">
              {products.length === 0
                ? "No products available"
                : "No matching products"}
            </h3>

            <p className="mt-1 text-sm text-slate-500">
              {products.length === 0
                ? "Products must be added to inventory first."
                : "Try searching with another product name or SKU."}
            </p>
          </div>
        ) : (
          <div className="divide-y divide-slate-100">

            {filteredProducts.map((product) => {
              const cartQuantity = getCartQuantity(product.id);

              const availableQuantity = Math.max(
                0,
                product.quantity - cartQuantity
              );

              const isOutOfStock = product.quantity === 0;

              const hasReachedLimit =
                !isOutOfStock && availableQuantity === 0;

              const isLowStock =
                product.quantity > 0 &&
                product.quantity <= product.lowStockThreshold;

              const cannotAdd =
                disabled ||
                availableQuantity <= 0 ||
                !onAddProduct;

              return (
                <div
                  key={product.id}
                  className="flex flex-col gap-4 p-5 transition hover:bg-slate-50 sm:flex-row sm:items-center"
                >

                  {/* Product icon */}
                  <div className="hidden rounded-lg bg-slate-100 p-3 text-slate-500 sm:block">
                    <Package size={24} />
                  </div>

                  {/* Product information */}
                  <div className="min-w-0 flex-1">

                    <h3 className="truncate font-semibold text-slate-800">
                      {product.name}
                    </h3>

                    <p className="mt-1 text-xs text-slate-500">
                      SKU: {product.sku}
                    </p>

                    <div className="mt-2 flex flex-wrap items-center gap-2">

                      <span
                        className={`rounded-full px-2.5 py-1 text-xs font-medium ${
                          isOutOfStock
                            ? "bg-red-50 text-red-700"
                            : isLowStock
                              ? "bg-orange-50 text-orange-700"
                              : "bg-green-50 text-green-700"
                        }`}
                      >
                        {isOutOfStock
                          ? "Out of Stock"
                          : `${product.quantity} in stock`}
                      </span>

                      {cartQuantity > 0 && (
                        <span className="inline-flex items-center gap-1 rounded-full bg-blue-50 px-2.5 py-1 text-xs font-medium text-blue-700">
                          <ShoppingCart size={12} />
                          {cartQuantity} in cart
                        </span>
                      )}

                    </div>

                    {!isOutOfStock && (
                      <p className="mt-2 text-xs text-slate-500">
                        Available to add: {availableQuantity}
                      </p>
                    )}

                  </div>

                  {/* Price and add button */}
                  <div className="flex items-center justify-between gap-4 sm:flex-col sm:items-end">

                    <p className="whitespace-nowrap font-semibold text-slate-800">
                      {currencyFormatter.format(product.price)}
                    </p>

                    <button
                      type="button"
                      aria-label={`Add ${product.name} to cart`}
                      disabled={cannotAdd}
                      onClick={() => {
                        if (!cannotAdd) {
                          onAddProduct(product);
                        }
                      }}
                      className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:bg-slate-200 disabled:text-slate-500"
                    >
                      {!isOutOfStock && !hasReachedLimit && (
                        <Plus size={16} />
                      )}

                      {isOutOfStock
                        ? "Unavailable"
                        : hasReachedLimit
                          ? "Limit reached"
                          : "Add"}
                    </button>

                  </div>

                </div>
              );
            })}

          </div>
        )}

      </div>

    </section>
  );
}