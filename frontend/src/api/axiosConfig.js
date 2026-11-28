
import axios from "axios";

const api = axios.create({
  baseURL: "/api",
  withCredentials: true,
  withXSRFToken: false,
  timeout: 15000,
  headers: {
    Accept: "application/json",
  },
});

let csrfToken = null;
let csrfHeaderName = null;
let csrfRequest = null;

export function clearCsrfToken() {
  csrfToken = null;
  csrfHeaderName = null;
}

export async function fetchCsrfToken() {
  if (!csrfRequest) {
    csrfRequest = api
      .get("/auth/csrf")
      .then(({ data }) => {
        csrfToken = data.token;
        csrfHeaderName = data.headerName;

        if (!csrfToken || !csrfHeaderName) {
          clearCsrfToken();
          throw new Error("Invalid CSRF token response");
        }

        return data;
      })
      .finally(() => {
        csrfRequest = null;
      });
  }

  return csrfRequest;
}

api.interceptors.request.use(async (config) => {
  const method = (config.method || "get").toUpperCase();

  const requiresCsrf = ![
    "GET",
    "HEAD",
    "OPTIONS",
    "TRACE",
  ].includes(method);

  if (requiresCsrf) {
    if (!csrfToken || !csrfHeaderName) {
      await fetchCsrfToken();
    }

    config.headers.set(csrfHeaderName, csrfToken);
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response?.status === 403 &&
      error.response?.data?.message ===
        "Invalid or missing CSRF token"
    ) {
      clearCsrfToken();
    }

    return Promise.reject(error);
  }
);

export default api;
