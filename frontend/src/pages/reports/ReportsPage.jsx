import { useEffect, useState } from "react";

import {
  BarChart3,
  Package,
  AlertTriangle,
  Receipt,
  Printer,
  RefreshCw,
  CalendarDays,
} from "lucide-react";

import {
  getInventoryReport,
  getLowStockReport,
  getSalesReport,
} from "../../api/reportApi";

import { getErrorMessage } from "../../utils/apiErrors";

import useAuth from "../../hooks/useAuth";

import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";

import InventoryReport from "../../components/reports/InventoryReport";
import LowStockReport from "../../components/reports/LowStockReport";
import SalesReport from "../../components/reports/SalesReport";
import ReportPrintHeader from "../../components/reports/ReportPrintHeader";

const reportTypes = [
  {
    id: "inventory",
    title: "Inventory Report",
    description: "Stock quantities and inventory valuation",
    icon: Package,
  },
  {
    id: "low-stock",
    title: "Low Stock Report",
    description: "Products requiring stock attention",
    icon: AlertTriangle,
  },
  {
    id: "sales",
    title: "Sales Report",
    description: "Date-based transactions and revenue",
    icon: Receipt,
  },
];

function formatLocalDate(date) {
  const year = date.getFullYear();

  const month = String(
    date.getMonth() + 1
  ).padStart(2, "0");

  const day = String(
    date.getDate()
  ).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

function getDefaultDateRange() {
  const today = new Date();

  const firstDay = new Date(
    today.getFullYear(),
    today.getMonth(),
    1
  );

  return {
    startDate: formatLocalDate(firstDay),
    endDate: formatLocalDate(today),
  };
}

export default function ReportsPage() {
  const { user } = useAuth();

  const [activeReport, setActiveReport] =
    useState("inventory");

  const [dateRange, setDateRange] =
    useState(getDefaultDateRange);

  const [appliedRange, setAppliedRange] =
    useState(getDefaultDateRange);

  const [report, setReport] = useState(null);
  const [generatedAt, setGeneratedAt] = useState(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [dateError, setDateError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  const selectedReport = reportTypes.find(
    (item) => item.id === activeReport
  );

  // Load the selected report.
  useEffect(() => {
    const controller = new AbortController();

    async function loadReport() {
      try {
        let data;

        if (activeReport === "inventory") {
          data = await getInventoryReport(
            controller.signal
          );
        } else if (activeReport === "low-stock") {
          data = await getLowStockReport(
            controller.signal
          );
        } else {
          data = await getSalesReport(
            appliedRange.startDate,
            appliedRange.endDate,
            controller.signal
          );
        }

        if (!controller.signal.aborted) {
          setReport(data);
          setGeneratedAt(new Date().toISOString());
          setError("");
        }
      } catch (requestError) {
        if (!controller.signal.aborted) {
          setReport(null);

          setError(
            getErrorMessage(
              requestError,
              "Unable to generate report."
            )
          );
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadReport();

    return () => controller.abort();
  }, [activeReport, appliedRange, refreshKey]);

  function handleReportChange(reportId) {
    if (reportId === activeReport) return;

    setReport(null);
    setError("");
    setDateError("");
    setLoading(true);
    setActiveReport(reportId);
  }

  function handleRefresh() {
    setLoading(true);
    setError("");
    setReport(null);
    setRefreshKey((previous) => previous + 1);
  }

  function handleDateChange(event) {
    const { name, value } = event.target;

    setDateRange((previous) => ({
      ...previous,
      [name]: value,
    }));

    setDateError("");
  }

  function handleGenerateSalesReport(event) {
    event.preventDefault();

    const { startDate, endDate } = dateRange;

    if (!startDate || !endDate) {
      setDateError("Both start date and end date are required.");
      return;
    }

    if (
      startDate < "1000-01-01" ||
      endDate > "9999-12-30" ||
      !/^\d{4}-\d{2}-\d{2}$/.test(startDate) ||
      !/^\d{4}-\d{2}-\d{2}$/.test(endDate)
    ) {
      setDateError("Unsupported date range.");
      return;
    }

    if (startDate > endDate) {
      setDateError("Start date cannot be after end date.");
      return;
    }

    setDateError("");
    setError("");
    setReport(null);
    setLoading(true);

    setAppliedRange({
      startDate,
      endDate,
    });

    setRefreshKey((previous) => previous + 1);
  }

  const hasUnappliedDates =
    activeReport === "sales" &&
    (
      dateRange.startDate !== appliedRange.startDate ||
      dateRange.endDate !== appliedRange.endDate
    );

  const canPrint =
    !loading &&
    !error &&
    report !== null &&
    !hasUnappliedDates;

  return (
    <div className="space-y-6">

      {/* Print styles */}
      <style>{`
        @media print {
          @page {
            size: A4 landscape;
            margin: 12mm;
          }

          html, body, #root {
            height: auto !important;
            overflow: visible !important;
            background: white !important;
          }

          body * {
            visibility: hidden !important;
          }

          #report-print-area,
          #report-print-area * {
            visibility: visible !important;
          }

          #report-print-area {
            position: absolute !important;
            left: 0 !important;
            top: 0 !important;
            width: 100% !important;
            max-width: none !important;
            margin: 0 !important;
            background: white !important;
          }

          #report-print-area * {
            box-shadow: none !important;
          }

          #report-print-area .overflow-x-auto {
            overflow: visible !important;
          }

          #report-print-area table {
            width: 100% !important;
            white-space: normal !important;
            font-size: 10px !important;
          }

          #report-print-area th,
          #report-print-area td {
            padding: 6px !important;
            overflow-wrap: anywhere !important;
          }

          #report-print-area thead {
            display: table-header-group;
          }

          #report-print-area tr {
            break-inside: avoid;
          }

          .print-hide {
            display: none !important;
          }

          body {
            -webkit-print-color-adjust: exact;
            print-color-adjust: exact;
          }
        }
      `}</style>

      {/* Page header */}
      <div className="print-hide flex flex-wrap items-center justify-between gap-4">

        <div>
          <div className="flex items-center gap-2">
            <BarChart3
              size={26}
              className="text-blue-600"
            />

            <h1 className="text-2xl font-bold text-slate-800">
              Reports and Analytics
            </h1>
          </div>

          <p className="mt-1 text-sm text-slate-500">
            Generate inventory, low-stock and sales reports.
          </p>
        </div>

        <div className="flex flex-wrap gap-3">

          <button
            type="button"
            onClick={handleRefresh}
            disabled={loading || hasUnappliedDates}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            <RefreshCw
              size={18}
              className={loading ? "animate-spin" : ""}
            />
            Refresh
          </button>

          <button
            type="button"
            disabled={!canPrint}
            onClick={() => window.print()}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:bg-slate-300"
          >
            <Printer size={18} />
            Print Report
          </button>

        </div>
      </div>

      {/* Report selection */}
      <div className="print-hide grid grid-cols-1 gap-4 md:grid-cols-3">

        {reportTypes.map((item) => {
          const Icon = item.icon;

          const isActive = activeReport === item.id;

          return (
            <button
              key={item.id}
              type="button"
              aria-pressed={isActive}
              onClick={() => handleReportChange(item.id)}
              className={`rounded-xl border p-5 text-left transition ${
                isActive
                  ? "border-blue-500 bg-blue-50 ring-1 ring-blue-500"
                  : "border-slate-200 bg-white hover:border-blue-300"
              }`}
            >
              <Icon
                size={26}
                className={
                  isActive
                    ? "text-blue-600"
                    : "text-slate-500"
                }
              />

              <h2 className="mt-3 font-semibold text-slate-800">
                {item.title}
              </h2>

              <p className="mt-1 text-xs text-slate-500">
                {item.description}
              </p>
            </button>
          );
        })}

      </div>

      {/* Sales report date filters */}
      {activeReport === "sales" && (
        <section className="print-hide rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

          <div className="mb-4 flex items-center gap-2">
            <CalendarDays
              size={20}
              className="text-blue-600"
            />

            <h2 className="font-semibold text-slate-800">
              Select Report Period
            </h2>
          </div>

          <form
            onSubmit={handleGenerateSalesReport}
            noValidate
            className="grid grid-cols-1 items-end gap-4 md:grid-cols-3"
          >

            <div>
              <label
                htmlFor="report-start-date"
                className="mb-1 block text-sm font-medium text-slate-700"
              >
                Start Date
              </label>

              <input
                id="report-start-date"
                type="date"
                name="startDate"
                value={dateRange.startDate}
                onChange={handleDateChange}
                min="1000-01-01"
                max="9999-12-30"
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm outline-none focus:border-blue-500"
              />
            </div>

            <div>
              <label
                htmlFor="report-end-date"
                className="mb-1 block text-sm font-medium text-slate-700"
              >
                End Date
              </label>

              <input
                id="report-end-date"
                type="date"
                name="endDate"
                value={dateRange.endDate}
                onChange={handleDateChange}
                min="1000-01-01"
                max="9999-12-30"
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm outline-none focus:border-blue-500"
              />
            </div>

            <button
              type="submit"
              disabled={loading}
              className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              Generate Report
            </button>

          </form>

          {dateError && (
            <p
              role="alert"
              className="mt-3 text-sm text-red-600"
            >
              {dateError}
            </p>
          )}

          {hasUnappliedDates && (
            <p className="mt-3 text-sm text-orange-600">
              Date selection has changed. Generate the report
              to apply the new period.
            </p>
          )}

        </section>
      )}

      {/* Report content */}
      {loading ? (
        <LoadingSpinner message="Generating report..." />
      ) : error ? (
        <div className="space-y-3">
          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            disabled={hasUnappliedDates}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-50"
          >
            Try Again
          </button>
        </div>
      ) : report !== null ? (
        <div
          id="report-print-area"
          className="space-y-6"
        >

          <ReportPrintHeader
            title={selectedReport.title}
            generatedAt={generatedAt}
            generatedBy={user?.username}
            startDate={
              activeReport === "sales"
                ? report.startDate
                : undefined
            }
            endDate={
              activeReport === "sales"
                ? report.endDate
                : undefined
            }
          />

          {activeReport === "inventory" && (
            <InventoryReport report={report} />
          )}

          {activeReport === "low-stock" && (
            <LowStockReport products={report} />
          )}

          {activeReport === "sales" && (
            <SalesReport report={report} />
          )}

          <footer className="border-t border-slate-200 py-4 text-center text-xs text-slate-500">
            ISMS — System-generated report
          </footer>

        </div>
      ) : null}

    </div>
  );
}