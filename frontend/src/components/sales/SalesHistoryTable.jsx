import { Link } from "react-router-dom";

import {
  Receipt,
  Eye,
  History,
} from "lucide-react";

import {
  formatCurrency,
  formatSaleDate,
  getSaleUnits,
} from "../../utils/saleUtils";

export default function SalesHistoryTable({
  sales = [],
  ownSales = false,
}) {
  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

      <div className="flex items-center justify-between border-b border-slate-200 p-5">
        <div className="flex items-center gap-3">
          <div className="rounded-lg bg-blue-50 p-2 text-blue-600">
            <History size={22} />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              {ownSales ? "My Sales History" : "Sales History"}
            </h2>

            <p className="text-sm text-slate-500">
              {sales.length} transactions
            </p>
          </div>
        </div>
      </div>

      {sales.length === 0 ? (
        <div className="flex flex-col items-center px-5 py-12 text-center">
          <Receipt
            size={44}
            className="mb-3 text-slate-300"
          />

          <h3 className="font-semibold text-slate-700">
            No sales found
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            No transactions match the current selection.
          </p>
        </div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full whitespace-nowrap text-left text-sm">

            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-4">Sale ID</th>
                <th className="px-5 py-4">Date and Time</th>

                {!ownSales && (
                  <th className="px-5 py-4">Seller ID</th>
                )}

                <th className="px-5 py-4">Products</th>
                <th className="px-5 py-4">Units</th>
                <th className="px-5 py-4">Total Amount</th>
                <th className="px-5 py-4">Actions</th>
              </tr>
            </thead>

            <tbody className="divide-y divide-slate-100">
              {sales.map((sale) => (
                <tr
                  key={sale.id}
                  className="transition hover:bg-slate-50"
                >
                  <td className="px-5 py-4 font-semibold text-blue-600">
                    #{sale.id}
                  </td>

                  <td className="px-5 py-4 text-slate-600">
                    {formatSaleDate(sale.saleDate)}
                  </td>

                  {!ownSales && (
                    <td className="px-5 py-4 text-slate-600">
                      #{sale.soldBy}
                    </td>
                  )}

                  <td className="px-5 py-4 text-slate-600">
                    {sale.items?.length ?? 0}
                  </td>

                  <td className="px-5 py-4 text-slate-600">
                    {getSaleUnits(sale)}
                  </td>

                  <td className="px-5 py-4 font-semibold text-green-700">
                    {formatCurrency(sale.totalAmount)}
                  </td>

                  <td className="px-5 py-4">
                    <Link
                      to={
                        ownSales
                          ? `/sales/my/${sale.id}`
                          : `/sales/${sale.id}`
                      }
                      className="inline-flex items-center gap-2 rounded-lg bg-blue-50 px-3 py-2 text-xs font-medium text-blue-700 hover:bg-blue-100"
                    >
                      <Eye size={16} />
                      View Receipt
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>

          </table>
        </div>
      )}
    </section>
  );
}