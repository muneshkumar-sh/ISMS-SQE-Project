
import api, {
  fetchCsrfToken,
  clearCsrfToken,
} from "./axiosConfig";

export async function login(credentials) {
  clearCsrfToken();

  await fetchCsrfToken();

  await api.post("/auth/login", {
    username: credentials.username,
    password: credentials.password,
  });

  // Spring Security clears the old CSRF token after login.
  clearCsrfToken();

  await fetchCsrfToken();

  return getCurrentUser();
}

export async function getCurrentUser() {
  const response = await api.get("/auth/me");

  return response.data;
}

export async function logout() {
  await api.post("/auth/logout");

  clearCsrfToken();
}
