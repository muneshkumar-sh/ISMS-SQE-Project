import {
  Routes,
  Route,
  Navigate,
} from "react-router-dom";

import ProtectedRoute from "./ProtectedRoute";
import PublicRoute from "./PublicRoute";
import RoleRoute from "./RoleRoute";

import MainLayout from "../components/layout/MainLayout";
import ModulePlaceholder from "../components/common/ModulePlaceholder";

import LoginPage from "../pages/auth/LoginPage";
import DashboardPage from "../pages/dashboard/DashboardPage";
import UsersPage from "../pages/users/UsersPage";
import ProductsPage from "../pages/products/ProductsPage";

import StockPage from "../pages/stock/StockPage";
import StockHistoryPage from "../pages/stock/StockHistoryPage";
import LowStockPage from "../pages/stock/LowStockPage";

import CreateSalePage from "../pages/sales/CreateSalePage";
import SalesHistoryPage from "../pages/sales/SalesHistoryPage";
import MySalesPage from "../pages/sales/MySalesPage";
import SaleDetailsPage from "../pages/sales/SaleDetailsPage";

import ForbiddenPage from "../pages/errors/ForbiddenPage";
import NotFoundPage from "../pages/errors/NotFoundPage";

import useAuth from "../hooks/useAuth";

import {
  OWNER_ROLES,
  MANAGEMENT_ROLES,
} from "../utils/constants";

function SalesLanding() {
  const { checkRole } = useAuth();

  if (!checkRole(MANAGEMENT_ROLES)) {
    return <Navigate to="/sales/my" replace />;
  }

  return <SalesHistoryPage />;
}

export default function AppRoutes() {
  return (
    <Routes>

      <Route
        path="/"
        element={<Navigate to="/dashboard" replace />}
      />

      {/* Public routes */}
      <Route element={<PublicRoute />}>
        <Route
          path="/login"
          element={<LoginPage />}
        />
      </Route>

      {/* Authenticated routes */}
      <Route element={<ProtectedRoute />}>

        <Route element={<MainLayout />}>

          <Route
            path="/dashboard"
            element={<DashboardPage />}
          />

          <Route
            path="/products"
            element={<ProductsPage />}
          />

          <Route
            path="/stock/low"
            element={<LowStockPage />}
          />

          {/* Sales routes for all authenticated roles */}
          <Route
            path="/sales"
            element={<SalesLanding />}
          />

          <Route
            path="/sales/new"
            element={<CreateSalePage />}
          />

          <Route
            path="/sales/my"
            element={<MySalesPage />}
          />

          <Route
            path="/sales/my/:id"
            element={<SaleDetailsPage ownSale={true} />}
          />

          {/* OWNER-only routes */}
          <Route
            element={
              <RoleRoute allowedRoles={OWNER_ROLES} />
            }
          >
            <Route
              path="/users"
              element={<UsersPage />}
            />
          </Route>

          {/* OWNER and MANAGER routes */}
          <Route
            element={
              <RoleRoute allowedRoles={MANAGEMENT_ROLES} />
            }
          >
            <Route
              path="/stock"
              element={<StockPage />}
            />

            <Route
              path="/stock/history"
              element={<StockHistoryPage />}
            />

            <Route
              path="/sales/:id"
              element={<SaleDetailsPage />}
            />

            <Route
              path="/reports"
              element={<ModulePlaceholder title="Reports" />}
            />
          </Route>

        </Route>

        <Route
          path="/forbidden"
          element={<ForbiddenPage />}
        />

      </Route>

      {/* Unknown routes */}
      <Route
        path="*"
        element={<NotFoundPage />}
      />

    </Routes>
  );
}