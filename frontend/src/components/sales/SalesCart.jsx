import {
  ShoppingCart,
  Plus,
  Minus,
  Trash2,
} from "lucide-react";

const currency = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
});

export default function SalesCart({
  cart = [],
  onQuantityChange,
  onRemove,
  onClear,
  disabled = false,
}) {
  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="flex items-center justify-between border-b border-slate-200 p-5">
        <div className="flex items-center gap-3">
          <div className="rounded-lg bg-blue-50 p-2 text-blue-600">
            <ShoppingCart size={22} />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              Sales Cart
            </h2>
            <p className="text-sm text-slate-500">
              {cart.length} selected products
            </p>
          </div>
        </div>

        {cart.length > 0 && (
          <button
            type="button"
            disabled={disabled}
            onClick={onClear}
            className="text-sm font-medium text-red-600 hover:text-red-700 disabled:opacity-50"
          >
            Clear Cart
          </button>
        )}
      </div>

      {cart.length === 0 ? (
        <div className="flex flex-col items-center px-5 py-12 text-center">
          <ShoppingCart
            size={44}
            className="mb-3 text-slate-300"
          />

          <h3 className="font-semibold text-slate-700">
            Your cart is empty
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            Select products to create a sale.
          </p>
        </div>
      ) : (
        <div className="divide-y divide-slate-100">
          {cart.map((item) => {
            const subtotal =
              (Math.round(Number(item.unitPrice) * 100) *
                item.quantity) /
              100;

            const exceedsStock =
              item.quantity > item.availableStock;

            return (
              <div key={item.productId} className="p-5">
                <div className="flex items-start justify-between gap-3">
                  <div className="min-w-0">
                    <h3 className="break-words font-semibold text-slate-800">
                      {item.name}
                    </h3>

                    <p className="text-xs text-slate-500">
                      SKU: {item.sku}
                    </p>

                    <p className="mt-1 text-sm text-slate-600">
                      {currency.format(item.unitPrice)} per unit
                    </p>
                  </div>

                  <button
                    type="button"
                    disabled={disabled}
                    onClick={() => onRemove(item.productId)}
                    aria-label={`Remove ${item.name}`}
                    className="rounded-lg p-2 text-red-500 hover:bg-red-50 disabled:opacity-50"
                  >
                    <Trash2 size={18} />
                  </button>
                </div>

                <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      disabled={disabled || item.quantity <= 1}
                      onClick={() =>
                        onQuantityChange(
                          item.productId,
                          item.quantity - 1
                        )
                      }
                      aria-label={`Decrease ${item.name} quantity`}
                      className="rounded-lg border border-slate-300 p-2 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
                    >
                      <Minus size={16} />
                    </button>

                    <input
                      type="number"
                      min="1"
                      max={item.availableStock}
                      step="1"
                      value={item.quantity}
                      disabled={disabled}
                      aria-label={`${item.name} quantity`}
                      onChange={(event) => {
                        const quantity = Number(
                          event.target.value
                        );

                        if (
                          Number.isInteger(quantity) &&
                          quantity >= 1 &&
                          quantity <= item.availableStock
                        ) {
                          onQuantityChange(
                            item.productId,
                            quantity
                          );
                        }
                      }}
                      className="w-20 rounded-lg border border-slate-300 p-2 text-center text-sm outline-none focus:border-blue-500"
                    />

                    <button
                      type="button"
                      disabled={
                        disabled ||
                        item.quantity >= item.availableStock
                      }
                      onClick={() =>
                        onQuantityChange(
                          item.productId,
                          item.quantity + 1
                        )
                      }
                      aria-label={`Increase ${item.name} quantity`}
                      className="rounded-lg border border-slate-300 p-2 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
                    >
                      <Plus size={16} />
                    </button>
                  </div>

                  <p className="font-semibold text-slate-800">
                    {currency.format(subtotal)}
                  </p>
                </div>

                <p className="mt-2 text-xs text-slate-500">
                  Available stock: {item.availableStock}
                </p>

                {exceedsStock && (
                  <p
                    role="alert"
                    className="mt-2 text-sm text-red-600"
                  >
                    Selected quantity exceeds available stock.
                    Reduce the quantity or remove this product.
                  </p>
                )}
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}