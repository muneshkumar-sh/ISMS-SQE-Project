import api from "./axiosConfig";

// Retrieve all products.
export async function getProducts(signal) {
  const response = await api.get("/products", {
    signal,
  });

  return response.data;
}

// Retrieve a specific product.
export async function getProductById(id, signal) {
  const response = await api.get(`/products/${id}`, {
    signal,
  });

  return response.data;
}

// Create a new product.
export async function createProduct(productData) {
  const response = await api.post(
    "/products",
    productData
  );

  return response.data;
}

// Update existing product details.
export async function updateProduct(id, productData) {
  const response = await api.put(
    `/products/${id}`,
    productData
  );

  return response.data;
}
