
import {
  Navigate,
  Outlet,
} from "react-router-dom";

import useAuth from "../hooks/useAuth";

export default function RoleRoute({
  allowedRoles = [],
}) {
  const { checkRole } = useAuth();

  if (!checkRole(allowedRoles)) {
    return (
      <Navigate
        to="/forbidden"
        replace
      />
    );
  }

  return <Outlet />;
}
