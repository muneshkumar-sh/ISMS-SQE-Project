import { NavLink, useLocation } from "react-router-dom";

import {
  LayoutDashboard,
  Users,
  Package,
  Warehouse,
  ShoppingCart,
  BarChart3,
  Boxes,
  AlertTriangle,
  History,
  Receipt,
} from "lucide-react";

import useAuth from "../../hooks/useAuth";

import {
  ALL_ROLES,
  MANAGEMENT_ROLES,
  OWNER_ROLES,
} from "../../utils/constants";

const navigation = [
  {
    title: "Dashboard",
    path: "/dashboard",
    icon: LayoutDashboard,
    roles: ALL_ROLES,
  },
  {
    title: "User Management",
    path: "/users",
    icon: Users,
    roles: OWNER_ROLES,
  },
  {
    title: "Products",
    path: "/products",
    icon: Package,
    roles: ALL_ROLES,
  },
  {
    title: "Stock Management",
    path: "/stock",
    icon: Warehouse,
    roles: MANAGEMENT_ROLES,
  },
  {
    title: "Low Stock",
    path: "/stock/low",
    icon: AlertTriangle,
    roles: ALL_ROLES,
  },
  {
    title: "New Sale",
    path: "/sales/new",
    icon: ShoppingCart,
    roles: ALL_ROLES,
  },
  {
    title: "All Sales",
    path: "/sales",
    icon: Receipt,
    roles: MANAGEMENT_ROLES,
  },
  {
    title: "My Sales",
    path: "/sales/my",
    icon: History,
    roles: ALL_ROLES,
  },
  {
    title: "Reports",
    path: "/reports",
    icon: BarChart3,
    roles: MANAGEMENT_ROLES,
  },
];

export default function Sidebar({ onNavigate }) {
  const { user, checkRole } = useAuth();
  const { pathname } = useLocation();
  
  const visibleNavigation = navigation.filter(
    (item) => checkRole(item.roles)
  );

  return (
    <aside className="flex h-full w-64 shrink-0 flex-col bg-sidebar text-white">

      {/* Application branding */}
      <div className="flex items-center gap-3 border-b border-white/10 px-6 py-6">
        <div className="rounded-xl bg-primary p-2.5">
          <Boxes size={26} aria-hidden="true" />
        </div>

        <div>
          <h1 className="text-xl font-bold">
            ISMS
          </h1>

          <p className="text-xs text-slate-400">
            Inventory Management
          </p>
        </div>
      </div>

      {/* Navigation */}
      <nav
        aria-label="Main navigation"
        className="flex-1 space-y-2 overflow-y-auto px-4 py-6"
      >
        <p className="mb-4 px-3 text-xs font-semibold uppercase tracking-wider text-slate-400">
          Main Menu
        </p>

        {visibleNavigation.map((item) => {
          const Icon = item.icon;

          return (
            <NavLink
              key={item.path}
              to={item.path}
              onClick={onNavigate}
              end={
                item.path === "/stock" ||
                item.path === "/sales"
              }
              className={({ isActive }) => {
                const isDetailPage =
                  (item.path === "/stock" &&
                    pathname === "/stock/history") ||
                  (item.path === "/sales" &&
                    /^\/sales\/\d+$/.test(pathname));

                return `flex items-center gap-3 rounded-lg px-4 py-3 text-sm font-medium transition-colors ${
                  isActive || isDetailPage
                    ? "bg-primary text-white"
                    : "text-slate-300 hover:bg-white/10 hover:text-white"
                }`;
              }}
            >
              <Icon size={20} aria-hidden="true" />

              <span>{item.title}</span>
            </NavLink>
          );
        })}
      </nav>

      {/* Sidebar footer */}
      <div className="border-t border-white/10 px-6 py-4">
        <p className="truncate text-sm font-medium">
          {user?.username || "User"}
        </p>

        <p className="mt-1 text-xs text-slate-400">
          Inventory System - Version 1.0
        </p>
      </div>

    </aside>
  );
}