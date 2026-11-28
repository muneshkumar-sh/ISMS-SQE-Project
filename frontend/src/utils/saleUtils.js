const currencyFormatter = new Intl.NumberFormat("en-PK", {
  style: "currency",
  currency: "PKR",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export function formatCurrency(value) {
  return currencyFormatter.format(Number(value ?? 0));
}

export function formatSaleDate(value) {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "—";
  }

  return date.toLocaleString("en-PK", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export function getSaleUnits(sale) {
  return (sale.items ?? []).reduce(
    (sum, item) => sum + Number(item.quantity),
    0
  );
}

export function sortSalesNewestFirst(sales) {
  return [...sales].sort(
    (a, b) =>
      new Date(b.saleDate) - new Date(a.saleDate) ||
      b.id - a.id
  );
}

export function calculateSalesRevenue(sales) {
  return sales.reduce(
    (sum, sale) =>
      sum + Math.round(Number(sale.totalAmount) * 100),
    0
  ) / 100;
}