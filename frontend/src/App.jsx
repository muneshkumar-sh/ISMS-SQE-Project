
import { useState } from "react";

import AuthProvider from "./context/AuthProvider";
import useAuth from "./hooks/useAuth";

import LoginPage from "./pages/auth/LoginPage";
import LoadingSpinner from "./components/common/LoadingSpinner";
import Button from "./components/common/Button";
import StatusBadge from "./components/common/StatusBadge";
import ErrorMessage from "./components/common/ErrorMessage";

import { getRoleLabel } from "./utils/constants";

function AuthenticationView() {
  const {
    user,
    loading,
    isAuthenticated,
    logout,
    authError,
  } = useAuth();

  const [loggingOut, setLoggingOut] = useState(false);

  async function handleLogout() {
    setLoggingOut(true);

    try {
      await logout();
    } catch {
      // AuthProvider exposes the error through authError.
    } finally {
      setLoggingOut(false);
    }
  }

  if (loading) {
    return (
      <LoadingSpinner
        fullScreen
        message="Checking your session..."
      />
    );
  }

  if (!isAuthenticated) {
    return <LoginPage />;
  }

  return (
    <main className="flex min-h-screen items-center justify-center bg-app-background p-6">

      <div className="w-full max-w-lg space-y-5 rounded-xl border border-slate-200 bg-white p-8 shadow-sm">

        <h1 className="text-2xl font-bold text-primary">
          ISMS - Authentication Successful
        </h1>

        <p className="text-slate-500">
          You are connected to the Spring Boot backend.
        </p>

        <ErrorMessage message={authError} />

        <div className="space-y-3 rounded-lg bg-slate-50 p-4">

          <p>
            <strong>Username:</strong> {user.username}
          </p>

          <div className="flex items-center gap-2">
            <strong>Role:</strong>
            <StatusBadge status={getRoleLabel(user)} />
          </div>

          <p>
            <strong>Session:</strong> Authenticated
          </p>

          <p>
            <strong>Authentication:</strong> Session-based
          </p>

        </div>

        <Button
          variant="danger"
          loading={loggingOut}
          onClick={handleLogout}
          className="w-full"
        >
          {loggingOut ? "Signing out..." : "Logout"}
        </Button>

      </div>

    </main>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AuthenticationView />
    </AuthProvider>
  );
}
