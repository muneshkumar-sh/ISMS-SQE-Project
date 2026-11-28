
import { NavLink } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  Package,
  Warehouse,
  ShoppingCart,
  BarChart3,
  Boxes,
} from "lucide-react";

import useAuth from "../../hooks/useAuth";
import {
  ROLES,
  MANAGEMENT_ROLES,
  OWNER_ROLES,
} from "../../utils/constants";

const navigation = [
  {
    title: "Dashboard",
    path: "/dashboard",
    icon: LayoutDashboard,
    roles: [ROLES.OWNER, ROLES.MANAGER, ROLES.STAFF],
  },
  {
    title: "Users",
    path: "/users",
    icon: Users,
    roles: OWNER_ROLES,
  },
  {
    title: "Products",
    path: "/products",
    icon: Package,
    roles: [ROLES.OWNER, ROLES.MANAGER, ROLES.STAFF],
  },
  {
    title: "Stock Management",
    path: "/stock",
    icon: Warehouse,
    roles: MANAGEMENT_ROLES,
  },
  {
    title: "Sales",
    path: "/sales",
    icon: ShoppingCart,
    roles: [ROLES.OWNER, ROLES.MANAGER, ROLES.STAFF],
  },
  {
    title: "Reports",
    path: "/reports",
    icon: BarChart3,
    roles: MANAGEMENT_ROLES,
  },
];

export default function Sidebar() {
  const { user, checkRole } = useAuth();

  return (
    <aside className="flex h-full w-64 shrink-0 flex-col bg-sidebar text-white">

      {/* Brand */}
      <div className="flex h-20 items-center gap-3 border-b border-slate-700 px-6">
        <div className="rounded-lg bg-primary p-2">
          <Boxes size={25} />
        </div>

        <div>
          <h1 className="text-xl font-bold">ISMS</h1>
          <p className="text-xs text-slate-400">
            Inventory Management
          </p>
        </div>
      </div>

      {/* Navigation */}
      <nav className="flex-1 space-y-2 overflow-y-auto px-4 py-6">

        <p className="mb-4 px-3 text-xs font-semibold uppercase tracking-wider text-slate-400">
          Main Menu
        </p>

        {navigation
          .filter((item) => checkRole(item.roles))
          .map((item) => {
            const Icon = item.icon;

            return (
              <NavLink
                key={item.path}
                to={item.path}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-lg px-3 py-3 text-sm font-medium transition ${
                    isActive
                      ? "bg-primary text-white"
                      : "text-slate-300 hover:bg-slate-700 hover:text-white"
                  }`
                }
              >
                <Icon size={19} />
                {item.title}
              </NavLink>
            );
          })}

      </nav>

      {/* Footer */}
      <div className="border-t border-slate-700 p-4">
        <p className="truncate text-sm font-medium">
          {user?.username || "User"}
        </p>

        <p className="mt-1 text-xs text-slate-400">
          Inventory System
        </p>
      </div>

    </aside>
  );
}
