import {
  Receipt,
  CheckCircle,
  LoaderCircle,
  ShieldCheck,
} from "lucide-react";

const currency = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
});

export default function SaleSummary({
  cart = [],
  onSubmit,
  submitting = false,
  disabled = false,
}) {
  const totalProducts = cart.length;

  const totalUnits = cart.reduce(
    (sum, item) => sum + item.quantity,
    0
  );

  const totalInCents = cart.reduce(
    (sum, item) =>
      sum +
      Math.round(Number(item.unitPrice) * 100) *
        item.quantity,
    0
  );

  const totalAmount = totalInCents / 100;

  const validTotal = Number.isSafeInteger(totalInCents);

  const hasInvalidQuantity = cart.some(
    (item) =>
      !Number.isInteger(item.quantity) ||
      item.quantity <= 0 ||
      item.quantity > item.availableStock
  );

  const cannotSubmit =
    disabled ||
    submitting ||
    cart.length === 0 ||
    hasInvalidQuantity ||
    !validTotal;

  return (
    <section className="rounded-xl border border-slate-200 bg-white shadow-sm">
      <div className="flex items-center gap-3 border-b border-slate-200 p-5">
        <div className="rounded-lg bg-green-50 p-2 text-green-600">
          <Receipt size={22} />
        </div>

        <div>
          <h2 className="text-lg font-semibold text-slate-800">
            Sale Summary
          </h2>

          <p className="text-sm text-slate-500">
            Review before completing the sale.
          </p>
        </div>
      </div>

      <div className="space-y-4 p-5">
        <div className="flex justify-between text-sm">
          <span className="text-slate-500">
            Total Products
          </span>

          <span className="font-medium text-slate-800">
            {totalProducts}
          </span>
        </div>

        <div className="flex justify-between text-sm">
          <span className="text-slate-500">
            Total Units
          </span>

          <span className="font-medium text-slate-800">
            {totalUnits}
          </span>
        </div>

        <div className="flex justify-between text-sm">
          <span className="text-slate-500">
            Subtotal
          </span>

          <span className="font-medium text-slate-800">
            {validTotal
              ? currency.format(totalAmount)
              : "Limit exceeded"}
          </span>
        </div>

        <div className="border-t border-slate-200 pt-4">
          <p className="text-sm font-medium text-slate-500">
            Estimated Grand Total
          </p>

          <p className="mt-1 break-words text-3xl font-bold text-green-600">
            {validTotal
              ? currency.format(totalAmount)
              : "Limit exceeded"}
          </p>
        </div>

        {hasInvalidQuantity && (
          <p role="alert" className="text-sm text-red-600">
            Correct invalid cart quantities before submitting.
          </p>
        )}

        {!validTotal && (
          <p role="alert" className="text-sm text-red-600">
            The total exceeds the supported frontend limit.
          </p>
        )}

        <div className="flex items-start gap-2 rounded-lg bg-blue-50 p-3 text-xs text-blue-700">
          <ShieldCheck size={18} className="shrink-0" />

          <p>
            Final prices and stock availability are verified
            by the server when the sale is submitted.
          </p>
        </div>

        <button
          type="button"
          disabled={cannotSubmit}
          onClick={onSubmit}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-green-600 px-4 py-3 font-semibold text-white transition hover:bg-green-700 disabled:cursor-not-allowed disabled:bg-slate-300"
        >
          {submitting ? (
            <>
              <LoaderCircle
                size={20}
                className="animate-spin"
              />
              Processing Sale...
            </>
          ) : (
            <>
              <CheckCircle size={20} />
              Complete Sale
            </>
          )}
        </button>
      </div>
    </section>
  );
}