import api from "./axiosConfig";

// Add stock to an existing product.
export async function stockIn(productId, movementData) {
  const response = await api.post(
    `/products/${productId}/stock/in`,
    movementData
  );

  return response.data;
}

// Remove stock from an existing product.
export async function stockOut(productId, movementData) {
  const response = await api.post(
    `/products/${productId}/stock/out`,
    movementData
  );

  return response.data;
}

// Adjust stock using a signed quantity change.
export async function adjustStock(productId, movementData) {
  const response = await api.post(
    `/products/${productId}/stock/adjust`,
    movementData
  );

  return response.data;
}

// Retrieve movement history for a specific product.
export async function getStockMovements(productId, signal) {
  const response = await api.get(
    `/products/${productId}/stock/movements`,
    { signal }
  );

  return response.data;
}
