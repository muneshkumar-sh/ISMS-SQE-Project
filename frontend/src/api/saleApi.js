import api from "./axiosConfig";

/**
 * Create a new sale.
 * Accessible by OWNER, MANAGER and STAFF.
 */
export async function createSale(saleData) {
  const response = await api.post("/sales", saleData);

  return response.data;
}

/**
 * Retrieve all sales.
 * Accessible by OWNER and MANAGER.
 */
export async function getAllSales(signal) {
  const response = await api.get("/sales", {
    signal,
  });

  return response.data;
}

/**
 * Retrieve a specific sale.
 * Accessible by OWNER and MANAGER.
 */
export async function getSaleById(id, signal) {
  const response = await api.get(`/sales/${id}`, {
    signal,
  });

  return response.data;
}

/**
 * Retrieve the authenticated user's sales.
 * Accessible by OWNER, MANAGER and STAFF.
 */
export async function getMySales(signal) {
  const response = await api.get("/sales/my", {
    signal,
  });

  return response.data;
}

/**
 * Retrieve a specific sale owned by the current user.
 * Accessible by OWNER, MANAGER and STAFF.
 */
export async function getMySaleById(id, signal) {
  const response = await api.get(`/sales/my/${id}`, {
    signal,
  });

  return response.data;
}