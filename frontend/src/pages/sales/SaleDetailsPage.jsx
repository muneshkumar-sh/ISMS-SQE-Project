import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";

import {
  ArrowLeft,
  Printer,
  Receipt,
  CheckCircle,
  ShoppingCart,
} from "lucide-react";

import {
  getSaleById,
  getMySaleById,
} from "../../api/saleApi";

import { getProducts } from "../../api/productApi";

import {
  formatCurrency,
  formatSaleDate,
  getSaleUnits,
} from "../../utils/saleUtils";

import { getErrorMessage } from "../../utils/apiErrors";

import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";

export default function SaleDetailsPage({
  ownSale = false,
}) {
  const { id } = useParams();

  const [sale, setSale] = useState(null);
  const [products, setProducts] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    async function loadSale() {
      try {
        const data = ownSale
          ? await getMySaleById(id, controller.signal)
          : await getSaleById(id, controller.signal);

        if (controller.signal.aborted) return;

        setSale(data);
        setError("");

        // Product names are optional display information.
        // Receipt prices always come from the sale response.
        try {
          const inventory = await getProducts(
            controller.signal
          );

          if (!controller.signal.aborted) {
            setProducts(inventory);
          }
        } catch {
          if (!controller.signal.aborted) {
            setProducts([]);
          }
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setSale(null);

          setError(
            getErrorMessage(
              requestError,
              "Unable to load sale details."
            )
          );
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadSale();

    return () => controller.abort();
  }, [id, ownSale, refreshKey]);

  function handleRefresh() {
    setLoading(true);
    setError("");
    setRefreshKey((previous) => previous + 1);
  }

  function getProduct(productId) {
    return products.find(
      (product) => product.id === productId
    );
  }

  const backPath = ownSale ? "/sales/my" : "/sales";

  return (
    <div className="space-y-6">

      {/* Print-specific layout */}
      <style>{`
        @media print {
          @page {
            margin: 15mm;
          }

          html, body, #root {
            height: auto !important;
            overflow: visible !important;
          }

          body * {
            visibility: hidden !important;
          }

          #sale-receipt,
          #sale-receipt * {
            visibility: visible !important;
          }

          #sale-receipt {
            position: absolute !important;
            left: 0 !important;
            top: 0 !important;
            width: 100% !important;
            max-width: none !important;
            margin: 0 !important;
            border: none !important;
            box-shadow: none !important;
          }

          #sale-receipt table {
            width: 100% !important;
            white-space: normal !important;
          }

          #sale-receipt tr {
            break-inside: avoid;
          }

          .print-hide {
            display: none !important;
          }
        }
      `}</style>

      {/* Page actions */}
      <div className="print-hide flex flex-wrap items-center justify-between gap-4">
        <div>
          <Link
            to={backPath}
            className="mb-3 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-700"
          >
            <ArrowLeft size={18} />
            Back to Sales
          </Link>

          <h1 className="text-2xl font-bold text-slate-800">
            Sale Details
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            View transaction information and print the receipt.
          </p>
        </div>

        {sale && !loading && !error && (
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
          >
            <Printer size={18} />
            Print Receipt
          </button>
        )}
      </div>

      {loading ? (
        <LoadingSpinner message="Loading sale details..." />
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
      ) : sale ? (
        <>
          <article
            id="sale-receipt"
            className="mx-auto max-w-4xl rounded-xl border border-slate-200 bg-white p-6 shadow-sm md:p-10"
          >

            {/* Receipt header */}
            <div className="border-b border-slate-200 pb-6 text-center">
              <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
                <Receipt size={30} />
              </div>

              <h2 className="text-2xl font-bold text-slate-800">
                ISMS
              </h2>

              <p className="mt-1 text-sm text-slate-500">
                Inventory and Stock Management System
              </p>

              <h3 className="mt-5 text-xl font-semibold text-slate-800">
                Sales Receipt
              </h3>

              <p className="mt-2 inline-flex items-center gap-2 rounded-full bg-green-50 px-3 py-1 text-xs font-medium text-green-700">
                <CheckCircle size={15} />
                Recorded Sale
              </p>
            </div>

            {/* Transaction information */}
            <div className="grid grid-cols-2 gap-5 border-b border-slate-200 py-6">
              <div>
                <p className="text-xs uppercase text-slate-500">
                  Sale ID
                </p>

                <p className="mt-1 font-semibold text-slate-800">
                  #{sale.id}
                </p>
              </div>

              <div>
                <p className="text-xs uppercase text-slate-500">
                  Sale Date
                </p>

                <p className="mt-1 font-semibold text-slate-800">
                  {formatSaleDate(sale.saleDate)}
                </p>
              </div>

              <div>
                <p className="text-xs uppercase text-slate-500">
                  Seller ID
                </p>

                <p className="mt-1 font-semibold text-slate-800">
                  #{sale.soldBy}
                </p>
              </div>

              <div>
                <p className="text-xs uppercase text-slate-500">
                  Total Units
                </p>

                <p className="mt-1 font-semibold text-slate-800">
                  {getSaleUnits(sale)}
                </p>
              </div>
            </div>

            {/* Receipt items */}
            <div className="py-6">
              <h3 className="mb-4 font-semibold text-slate-800">
                Purchased Items
              </h3>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                    <tr>
                      <th className="px-3 py-3">Product</th>
                      <th className="px-3 py-3 text-center">Qty</th>
                      <th className="px-3 py-3 text-right">Unit Price</th>
                      <th className="px-3 py-3 text-right">Subtotal</th>
                    </tr>
                  </thead>

                  <tbody className="divide-y divide-slate-100">
                    {(sale.items ?? []).map((item) => {
                      const product = getProduct(
                        item.productId
                      );

                      return (
                        <tr key={item.id}>
                          <td className="px-3 py-4">
                            <p className="font-medium text-slate-800">
                              {product?.name ??
                                `Product #${item.productId}`}
                            </p>

                            <p className="mt-1 text-xs text-slate-500">
                              ID: {item.productId}

                              {product?.sku &&
                                ` · ${product.sku}`}
                            </p>
                          </td>

                          <td className="px-3 py-4 text-center text-slate-700">
                            {item.quantity}
                          </td>

                          <td className="px-3 py-4 text-right text-slate-700">
                            {formatCurrency(item.unitPrice)}
                          </td>

                          <td className="px-3 py-4 text-right font-medium text-slate-800">
                            {formatCurrency(item.subtotal)}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Authoritative transaction total */}
            <div className="border-t border-slate-200 pt-6">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <span className="text-lg font-semibold text-slate-800">
                  Grand Total
                </span>

                <span className="text-2xl font-bold text-green-700">
                  {formatCurrency(sale.totalAmount)}
                </span>
              </div>

              <p className="mt-3 text-xs text-slate-500">
                Prices and quantities reflect the recorded sale.
                Product names and SKUs reflect the current inventory.
              </p>
            </div>

            <div className="mt-8 border-t border-dashed border-slate-300 pt-5 text-center">
              <p className="text-sm font-medium text-slate-700">
                Thank you!
              </p>

              <p className="mt-1 text-xs text-slate-500">
                System-generated sales receipt.
              </p>
            </div>

          </article>

          <div className="print-hide flex justify-center">
            <Link
              to="/sales/new"
              className="inline-flex items-center gap-2 rounded-lg bg-green-600 px-5 py-3 text-sm font-medium text-white hover:bg-green-700"
            >
              <ShoppingCart size={18} />
              Create Another Sale
            </Link>
          </div>
        </>
      ) : null}
    </div>
  );
}