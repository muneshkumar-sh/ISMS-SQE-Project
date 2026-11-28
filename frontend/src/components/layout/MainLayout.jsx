import { useState } from "react";
import { Outlet } from "react-router-dom";
import { X } from "lucide-react";

import Sidebar from "./Sidebar";
import Navbar from "./Navbar";

export default function MainLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="flex h-screen overflow-hidden bg-app-background">

      {/* Desktop sidebar */}
      <div className="hidden lg:block">
        <Sidebar />
      </div>

      {/* Mobile sidebar */}
      {sidebarOpen && (
        <div className="fixed inset-0 z-40 lg:hidden">

          <button
            type="button"
            aria-label="Close sidebar overlay"
            className="absolute inset-0 bg-black/50"
            onClick={() => setSidebarOpen(false)}
          />

          <div className="relative h-full w-64">

            <button
              type="button"
              aria-label="Close navigation"
              onClick={() => setSidebarOpen(false)}
              className="absolute right-3 top-5 z-10 cursor-pointer rounded-lg p-2 text-white hover:bg-slate-700"
            >
              <X size={20} />
            </button>

            <Sidebar onNavigate={() => setSidebarOpen(false)} />

          </div>

        </div>
      )}

      {/* Main application area */}
      <div className="flex min-w-0 flex-1 flex-col">

        <Navbar
          onMenuClick={() => setSidebarOpen(true)}
        />

        <main className="flex-1 overflow-y-auto p-4 sm:p-6 lg:p-8">
          <Outlet />
        </main>

      </div>

    </div>
  );
}
