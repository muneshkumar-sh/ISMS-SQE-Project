import {
  Receipt,
  Wallet,
  Package,
  CalendarDays,
} from "lucide-react";

import StatCard from "../common/StatCard";

import {
  formatCurrency,
  formatSaleDate,
  getSaleUnits,
} from "../../utils/saleUtils";

export default function SalesReport({ report }) {
  const sales = report.sales ?? [];

  const totalUnits = sales.reduce(
    (sum, sale) => sum + getSaleUnits(sale),
    0
  );

  return (
    <div className="space-y-6">

      {/* Selected report period */}
      <div className="flex items-center gap-3 rounded-xl border border-blue-200 bg-blue-50 p-4 text-blue-800">
        <CalendarDays size={22} />

        <div>
          <p className="text-sm font-semibold">
            Report Period
          </p>

          <p className="mt-1 text-sm">
            {report.startDate} to {report.endDate}
          </p>
        </div>
      </div>

      {/* Sales statistics */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">

        <StatCard
          title="Total Sales"
          value={report.totalSales}
          icon={Receipt}
          variant="blue"
        />

        <StatCard
          title="Units Sold"
          value={totalUnits}
          icon={Package}
          variant="purple"
        />

        <StatCard
          title="Total Revenue"
          value={formatCurrency(report.totalRevenue)}
          icon={Wallet}
          variant="green"
        />

      </div>

      {/* Sales report table */}
      <section className="rounded-xl border border-slate-200 bg-white shadow-sm">

        <div className="border-b border-slate-200 p-5">
          <h2 className="text-lg font-semibold text-slate-800">
            Sales Transactions
          </h2>

          <p className="mt-1 text-sm text-slate-500">
            {sales.length} transactions in the selected period
          </p>
        </div>

        {sales.length === 0 ? (
          <div className="p-10 text-center text-slate-500">
            No sales recorded during the selected period.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full whitespace-nowrap text-left text-sm">

              <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-4">Sale ID</th>
                  <th className="px-4 py-4">Date and Time</th>
                  <th className="px-4 py-4">Seller ID</th>
                  <th className="px-4 py-4">Products</th>
                  <th className="px-4 py-4">Units</th>
                  <th className="px-4 py-4">Total Amount</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-slate-100">
                {sales.map((sale) => (
                  <tr
                    key={sale.id}
                    className="hover:bg-slate-50"
                  >
                    <td className="px-4 py-4 font-semibold text-blue-600">
                      #{sale.id}
                    </td>

                    <td className="px-4 py-4">
                      {formatSaleDate(sale.saleDate)}
                    </td>

                    <td className="px-4 py-4">
                      #{sale.soldBy}
                    </td>

                    <td className="px-4 py-4">
                      {sale.items?.length ?? 0}
                    </td>

                    <td className="px-4 py-4">
                      {getSaleUnits(sale)}
                    </td>

                    <td className="px-4 py-4 font-semibold text-green-700">
                      {formatCurrency(sale.totalAmount)}
                    </td>
                  </tr>
                ))}
              </tbody>

              <tfoot className="border-t border-slate-200 bg-slate-50 font-semibold">
                <tr>
                  <td colSpan={4} className="px-4 py-4">
                    Grand Total
                  </td>

                  <td className="px-4 py-4">
                    {totalUnits}
                  </td>

                  <td className="px-4 py-4 text-green-700">
                    {formatCurrency(report.totalRevenue)}
                  </td>
                </tr>
              </tfoot>

            </table>
          </div>
        )}

      </section>

    </div>
  );
}