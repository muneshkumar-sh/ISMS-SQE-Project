import { useEffect, useState } from "react";

import {
  Users,
  UserCheck,
  UserX,
  Search,
  RefreshCw,
} from "lucide-react";

import { getUsers } from "../../api/userApi";
import { getErrorMessage } from "../../utils/apiErrors";

import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorMessage from "../../components/common/ErrorMessage";
import UsersTable from "../../components/users/UsersTable";

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [roleFilter, setRoleFilter] = useState("ALL");
  const [statusFilter, setStatusFilter] = useState("ALL");

  const [refreshKey, setRefreshKey] = useState(0);

  // Retrieve users from the backend.
  useEffect(() => {
    const controller = new AbortController();

    async function loadUsers() {
      setLoading(true);
      setError("");

      try {
        const data = await getUsers(controller.signal);

        if (!controller.signal.aborted) {
          setUsers(data);
        }

      } catch (err) {
        if (!controller.signal.aborted) {
          setError(getErrorMessage(err));
        }

      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    loadUsers();

    return () => controller.abort();

  }, [refreshKey]);

  function handleRefresh() {
    setRefreshKey((previous) => previous + 1);
  }

  function clearFilters() {
    setSearch("");
    setRoleFilter("ALL");
    setStatusFilter("ALL");
  }

  // User statistics.
  const totalUsers = users.length;

  const activeUsers = users.filter(
    (user) => user.active
  ).length;

  const inactiveUsers = totalUsers - activeUsers;

  // Search and filtering.
  const searchTerm = search.trim().toLowerCase();

  const filteredUsers = users.filter((user) => {

    const matchesSearch =
      user.fullName.toLowerCase().includes(searchTerm) ||
      user.username.toLowerCase().includes(searchTerm);

    const matchesRole =
      roleFilter === "ALL" ||
      user.role === roleFilter;

    const matchesStatus =
      statusFilter === "ALL" ||
      (statusFilter === "ACTIVE" && user.active) ||
      (statusFilter === "INACTIVE" && !user.active);

    return matchesSearch && matchesRole && matchesStatus;
  });

  const hasFilters =
    search !== "" ||
    roleFilter !== "ALL" ||
    statusFilter !== "ALL";

  return (
    <div className="space-y-6">

      {/* Page heading */}
      <div className="flex flex-wrap items-center justify-between gap-4">

        <div>
          <h1 className="text-2xl font-bold text-slate-800">
            User Management
          </h1>

          <p className="mt-1 text-sm text-slate-500">
            Manage system users, roles and account access.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="flex cursor-pointer items-center gap-2 rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 shadow-sm hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
        >
          <RefreshCw
            size={17}
            className={loading ? "animate-spin" : ""}
            aria-hidden="true"
          />

          {loading ? "Refreshing..." : "Refresh"}
        </button>

      </div>

      {/* Loading state */}
      {loading && (
        <LoadingSpinner message="Loading users..." />
      )}

      {/* Error state */}
      {!loading && error && (
        <div className="space-y-4">

          <ErrorMessage message={error} />

          <button
            type="button"
            onClick={handleRefresh}
            className="cursor-pointer rounded-lg bg-primary px-4 py-2 text-sm font-medium text-white"
          >
            Try Again
          </button>

        </div>
      )}

      {/* User management content */}
      {!loading && !error && (
        <>

          {/* Statistics */}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">

            <StatCard
              title="Total Users"
              value={totalUsers}
              icon={Users}
              description="Registered system accounts"
              variant="blue"
            />

            <StatCard
              title="Active Users"
              value={activeUsers}
              icon={UserCheck}
              description="Accounts with system access"
              variant="green"
            />

            <StatCard
              title="Inactive Users"
              value={inactiveUsers}
              icon={UserX}
              description="Deactivated accounts"
              variant="red"
            />

          </div>

          {/* Search and filters */}
          <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">

              {/* Search */}
              <div className="xl:col-span-2">

                <label
                  htmlFor="user-search"
                  className="mb-2 block text-sm font-medium text-slate-700"
                >
                  Search Users
                </label>

                <div className="relative">

                  <Search
                    size={18}
                    className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
                    aria-hidden="true"
                  />

                  <input
                    id="user-search"
                    type="search"
                    value={search}
                    onChange={(event) =>
                      setSearch(event.target.value)
                    }
                    placeholder="Search by name or username..."
                    className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                  />

                </div>

              </div>

              {/* Role filter */}
              <div>

                <label
                  htmlFor="role-filter"
                  className="mb-2 block text-sm font-medium text-slate-700"
                >
                  Role
                </label>

                <select
                  id="role-filter"
                  value={roleFilter}
                  onChange={(event) =>
                    setRoleFilter(event.target.value)
                  }
                  className="w-full cursor-pointer rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                >
                  <option value="ALL">All Roles</option>
                  <option value="OWNER">Owner</option>
                  <option value="MANAGER">Manager</option>
                  <option value="STAFF">Staff</option>
                </select>

              </div>

              {/* Status filter */}
              <div>

                <label
                  htmlFor="status-filter"
                  className="mb-2 block text-sm font-medium text-slate-700"
                >
                  Account Status
                </label>

                <select
                  id="status-filter"
                  value={statusFilter}
                  onChange={(event) =>
                    setStatusFilter(event.target.value)
                  }
                  className="w-full cursor-pointer rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                >
                  <option value="ALL">All Statuses</option>
                  <option value="ACTIVE">Active</option>
                  <option value="INACTIVE">Inactive</option>
                </select>

              </div>

            </div>

            {/* Filter results */}
            <div className="flex flex-wrap items-center justify-between gap-3">

              <p
                role="status"
                className="text-sm text-slate-500"
              >
                Showing {filteredUsers.length} of {totalUsers} users
              </p>

              {hasFilters && (
                <button
                  type="button"
                  onClick={clearFilters}
                  className="cursor-pointer text-sm font-medium text-blue-600 hover:text-blue-700 hover:underline"
                >
                  Clear Filters
                </button>
              )}

            </div>

          </section>

          {/* User records */}
          <UsersTable users={filteredUsers} />

        </>
      )}

    </div>
  );
}
