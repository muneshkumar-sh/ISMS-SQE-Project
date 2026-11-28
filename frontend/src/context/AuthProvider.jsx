
import { useCallback, useEffect, useState } from "react";

import { AuthContext } from "./AuthContext";

import {
  login as loginRequest,
  logout as logoutRequest,
  getCurrentUser,
} from "../api/authApi";

import api, {
  clearCsrfToken,
} from "../api/axiosConfig";

import {
  getErrorMessage,
  isSessionExpired,
} from "../utils/apiErrors";

import {
  hasRole,
  getPrimaryRole,
} from "../utils/constants";

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [authError, setAuthError] = useState("");

  // Restore the existing session on application startup.
  useEffect(() => {
    let active = true;

    async function restoreSession() {
      try {
        const currentUser = await getCurrentUser();

        if (active) {
          setUser(currentUser);
          setAuthError("");
        }
      } catch (error) {
        if (active) {
          setUser(null);

          if (!isSessionExpired(error)) {
            setAuthError(getErrorMessage(error));
          }
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    restoreSession();

    return () => {
      active = false;
    };
  }, []);

  // Detect expired sessions during API requests.
  useEffect(() => {
    const interceptor = api.interceptors.response.use(
      (response) => response,
      (error) => {
        if (isSessionExpired(error)) {
          setUser(null);
          clearCsrfToken();
        }

        return Promise.reject(error);
      }
    );

    return () => {
      api.interceptors.response.eject(interceptor);
    };
  }, []);

  const login = useCallback(async (credentials) => {
    setAuthError("");

    try {
      const currentUser = await loginRequest(credentials);

      setUser(currentUser);

      return currentUser;
    } catch (error) {
      setAuthError(getErrorMessage(error));

      throw error;
    }
  }, []);

  const logout = useCallback(async () => {
    setAuthError("");

    try {
      await logoutRequest();

      setUser(null);
      clearCsrfToken();
    } catch (error) {
      if (isSessionExpired(error)) {
        setUser(null);
        clearCsrfToken();
        return;
      }

      setAuthError(getErrorMessage(error));

      throw error;
    }
  }, []);

  const checkRole = useCallback(
    (allowedRoles) => hasRole(user, allowedRoles),
    [user]
  );

  const value = {
    user,
    loading,
    authError,
    isAuthenticated: Boolean(user),
    role: getPrimaryRole(user),
    login,
    logout,
    checkRole,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}
