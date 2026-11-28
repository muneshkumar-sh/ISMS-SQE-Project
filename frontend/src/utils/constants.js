
export const ROLES = Object.freeze({
  OWNER: "ROLE_OWNER",
  MANAGER: "ROLE_MANAGER",
  STAFF: "ROLE_STAFF",
});

export const ALL_ROLES = [
  ROLES.OWNER,
  ROLES.MANAGER,
  ROLES.STAFF,
];

export const MANAGEMENT_ROLES = [
  ROLES.OWNER,
  ROLES.MANAGER,
];

export const OWNER_ROLES = [
  ROLES.OWNER,
];

export const APP_NAME = "ISMS";

export const APP_FULL_NAME =
  "Inventory and Stock Management System";

export const CURRENCY = "PKR";

export function hasRole(user, allowedRoles = []) {
  return allowedRoles.some((role) =>
    user?.roles?.includes(role)
  );
}

export function getPrimaryRole(user) {
  return (
    ALL_ROLES.find((role) =>
      user?.roles?.includes(role)
    ) || null
  );
}

export function getRoleLabel(user) {
  const role = getPrimaryRole(user);

  return role
    ? role.replace("ROLE_", "")
    : "Unknown";
}
