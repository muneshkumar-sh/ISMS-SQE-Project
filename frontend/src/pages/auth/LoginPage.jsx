
import { useState } from "react";

import {
  Package,
  ShieldCheck,
  BarChart3,
  Boxes,
  Eye,
  EyeOff,
} from "lucide-react";

import Button from "../../components/common/Button";
import Input from "../../components/common/Input";
import ErrorMessage from "../../components/common/ErrorMessage";

import useAuth from "../../hooks/useAuth";

import { getErrorMessage } from "../../utils/apiErrors";

export default function LoginPage() {
  const { login, authError } = useAuth();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();

    if (submitting) return;

    setError("");

    if (!username.trim() || !password) {
      setError("Username and password are required.");
      return;
    }

    setSubmitting(true);

    try {
      await login({
        username: username.trim(),
        password,
      });

      setPassword("");
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="min-h-screen bg-app-background lg:grid lg:grid-cols-2">

      {/* Left branding section */}
      <section className="hidden min-h-screen flex-col justify-between bg-sidebar p-12 text-white lg:flex">

        <div className="flex items-center gap-3">
          <div className="rounded-xl bg-primary p-3">
            <Package size={30} />
          </div>

          <span className="text-3xl font-bold">
            ISMS
          </span>
        </div>

        <div>
          <h1 className="text-4xl font-bold leading-tight xl:text-5xl">
            Manage inventory.
            <span className="mt-2 block text-blue-400">
              Simplify operations.
            </span>
          </h1>

          <p className="mt-6 max-w-md text-slate-300">
            Inventory and Stock Management System
          </p>

          <div className="mt-10 space-y-5">

            <div className="flex items-center gap-3">
              <Boxes className="text-blue-400" />
              Product and stock management
            </div>

            <div className="flex items-center gap-3">
              <BarChart3 className="text-blue-400" />
              Sales and inventory reports
            </div>

            <div className="flex items-center gap-3">
              <ShieldCheck className="text-blue-400" />
              Secure role-based access
            </div>

          </div>
        </div>

        <p className="text-sm text-slate-400">
          Software Quality Engineering Project
        </p>

      </section>

      {/* Right login section */}
      <section className="flex min-h-screen items-center justify-center p-6">

        <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">

          <div className="mb-6 flex items-center gap-2 text-primary lg:hidden">
            <Package size={28} />
            <span className="text-2xl font-bold">ISMS</span>
          </div>

          <h2 className="text-3xl font-bold text-slate-900">
            Welcome back
          </h2>

          <p className="mt-2 text-sm text-slate-500">
            Sign in to access your account.
          </p>

          <div className="mt-6">
            <ErrorMessage message={error || authError} />
          </div>

          <form
            onSubmit={handleSubmit}
            className="mt-6 space-y-5"
          >

            <Input
              label="Username"
              name="username"
              value={username}
              onChange={(event) =>
                setUsername(event.target.value)
              }
              placeholder="Enter your username"
              autoComplete="username"
              disabled={submitting}
              required
            />

            <div className="relative">
              <Input
                label="Password"
                name="password"
                type={showPassword ? "text" : "password"}
                value={password}
                onChange={(event) =>
                  setPassword(event.target.value)
                }
                placeholder="Enter your password"
                autoComplete="current-password"
                className="pr-12"
                disabled={submitting}
                required
              />

              <button
                type="button"
                onClick={() =>
                  setShowPassword(!showPassword)
                }
                aria-label={
                  showPassword
                    ? "Hide password"
                    : "Show password"
                }
                className="absolute right-3 bottom-3 text-slate-400 hover:text-slate-700"
              >
                {showPassword ? (
                  <EyeOff size={18} />
                ) : (
                  <Eye size={18} />
                )}
              </button>
            </div>

            <Button
              type="submit"
              loading={submitting}
              className="w-full"
            >
              {submitting ? "Signing in..." : "Sign in"}
            </Button>

          </form>

          <div className="mt-8 flex items-center justify-center gap-2 text-xs text-slate-400">
            <ShieldCheck size={16} />
            Secure session-based authentication
          </div>

        </div>
      </section>

    </main>
  );
}
