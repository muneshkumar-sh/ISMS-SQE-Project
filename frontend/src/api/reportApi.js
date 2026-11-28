import api from "./axiosConfig";

export async function getInventoryReport(signal) {
  const response = await api.get("/reports/inventory", {
    signal,
  });

  return response.data;
}

export async function getLowStockReport(signal) {
  const response = await api.get("/reports/low-stock", {
    signal,
  });

  return response.data;
}

export async function getSalesReport(startDate, endDate, signal) {
  const response = await api.get("/reports/sales", {
    params: {
      startDate,
      endDate,
    },
    signal,
  });

  return response.data;
}