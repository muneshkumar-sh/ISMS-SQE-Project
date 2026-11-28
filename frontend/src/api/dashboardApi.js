import api from "./axiosConfig";

// Available to OWNER and MANAGER.
export async function getDashboardSummary(signal) {
  const response = await api.get("/dashboard", {
    signal,
  });

  return response.data;
}

// Available to OWNER, MANAGER and STAFF.
export async function getLowStockProducts(signal) {
  const response = await api.get("/dashboard/low-stock", {
    signal,
  });

  return response.data;
}
