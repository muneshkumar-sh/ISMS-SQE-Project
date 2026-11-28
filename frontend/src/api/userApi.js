import api from "./axiosConfig";

// Retrieve all users.
export async function getUsers(signal) {
  const response = await api.get("/users", {
    signal,
  });

  return response.data;
}

// Retrieve a specific user.
export async function getUserById(id, signal) {
  const response = await api.get(`/users/${id}`, {
    signal,
  });

  return response.data;
}

// Create a new user.
export async function createUser(userData) {
  const response = await api.post("/users", userData);

  return response.data;
}

// Update user details.
export async function updateUser(id, userData) {
  const response = await api.put(
    `/users/${id}`,
    userData
  );

  return response.data;
}

// Activate or deactivate a user account.
export async function updateUserStatus(id, active) {
  const response = await api.patch(
    `/users/${id}/status`,
    { active }
  );

  return response.data;
}
