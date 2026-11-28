import { useState } from "react";
import { Menu, LogOut, UserCircle, ChevronDown } from "lucide-react";

import useAuth from "../../hooks/useAuth";
import { getRoleLabel } from "../../utils/constants";
import { getErrorMessage } from "../../utils/apiErrors";

export default function Navbar({ onMenuClick }) {
  const { user, logout } = useAuth();

  const [menuOpen, setMenuOpen] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const [error, setError] = useState("");

  async function handleLogout() {
    setLoggingOut(true);
    setError("");

    try {
      await logout();
      setMenuOpen(false);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoggingOut(false);
    }
  }

  return (
    <header className="relative z-20 flex h-20 shrink-0 items-center justify-between border-b border-slate-200 bg-white px-4 sm:px-6">

      <div className="flex items-center gap-4">

        <button
          type="button"
          onClick={onMenuClick}
          className="cursor-pointer rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
          aria-label="Open navigation"
        >
          <Menu size={24} />
        </button>

        <div>
          <h1 className="text-lg font-semibold text-slate-800">
            ISMS
          </h1>

          <p className="hidden text-sm text-slate-500 sm:block">
            Inventory and Stock Management System
          </p>
        </div>

      </div>

      <div className="relative">

        <button
          type="button"
          onClick={() => setMenuOpen(!menuOpen)}
          aria-expanded={menuOpen}
          className="flex cursor-pointer items-center gap-3 rounded-lg p-2 hover:bg-slate-100"
        >
          <UserCircle size={34} className="text-slate-500" />

          <div className="hidden text-left sm:block">
            <p className="text-sm font-semibold text-slate-800">
              {user?.username}
            </p>

            <p className="text-xs text-slate-500">
              {getRoleLabel(user)}
            </p>
          </div>

          <ChevronDown size={16} />
        </button>

        {menuOpen && (
          <div className="absolute right-0 mt-3 w-64 rounded-xl border border-slate-200 bg-white p-3 shadow-lg">

            <div className="border-b border-slate-200 px-3 pb-3">
              <p className="font-semibold text-slate-800">
                {user?.username}
              </p>

              <p className="text-sm text-slate-500">
                {getRoleLabel(user)}
              </p>
            </div>

            {error && (
              <p role="alert" className="mt-3 text-sm text-red-600">
                {error}
              </p>
            )}

            <button
              type="button"
              onClick={handleLogout}
              disabled={loggingOut}
              className="mt-2 flex w-full cursor-pointer items-center gap-3 rounded-lg px-3 py-3 text-sm font-medium text-red-600 hover:bg-red-50 disabled:opacity-50"
            >
              <LogOut size={18} />

              {loggingOut ? "Logging out..." : "Logout"}
            </button>

          </div>
        )}

      </div>

    </header>
  );
}
