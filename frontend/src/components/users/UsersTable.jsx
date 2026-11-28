import {
  Users,
  Pencil,
  UserCheck,
  UserX,
} from "lucide-react";

const roleStyles = {
  OWNER: "bg-purple-100 text-purple-700",
  MANAGER: "bg-blue-100 text-blue-700",
  STAFF: "bg-slate-100 text-slate-700",
};

function getInitials(name) {
  return (name || "User")
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join("");
}

function formatDate(value) {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) return "—";

  return date.toLocaleDateString("en-PK", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

export default function UsersTable({
  users = [],
  onEdit,
  onToggleStatus,
  busyUserId = null,
}) {
  return (
    <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

      {/* Table heading */}
      <div className="flex items-center justify-between gap-3 border-b border-slate-200 p-5">

        <div className="flex items-center gap-3">

          <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
            <Users size={24} aria-hidden="true" />
          </div>

          <div>
            <h2 className="text-lg font-semibold text-slate-800">
              System Users
            </h2>

            <p className="text-sm text-slate-500">
              Manage registered user accounts
            </p>
          </div>

        </div>

        <span className="rounded-full bg-slate-100 px-3 py-1 text-sm font-medium text-slate-600">
          {users.length} users
        </span>

      </div>

      {users.length === 0 ? (

        /* Empty state */
        <div className="flex flex-col items-center justify-center px-4 py-12 text-center">

          <Users
            size={42}
            className="mb-3 text-slate-300"
            aria-hidden="true"
          />

          <h3 className="font-semibold text-slate-700">
            No users found
          </h3>

          <p className="mt-1 text-sm text-slate-500">
            No users match the current selection.
          </p>

        </div>

      ) : (

        <div className="overflow-x-auto">

          <table className="w-full text-left text-sm">

            <thead className="bg-slate-50 text-xs uppercase text-slate-500">

              <tr>
                <th scope="col" className="px-5 py-4">User</th>
                <th scope="col" className="px-5 py-4">Role</th>
                <th scope="col" className="px-5 py-4">Status</th>
                <th scope="col" className="px-5 py-4">Created At</th>
                <th scope="col" className="px-5 py-4">Actions</th>
              </tr>

            </thead>

            <tbody className="divide-y divide-slate-100">

              {users.map((user) => {

                const isOwner = user.role === "OWNER";
                const isBusy = busyUserId === user.id;

                return (
                  <tr
                    key={user.id}
                    className="hover:bg-slate-50"
                  >

                    {/* User identity */}
                    <td className="px-5 py-4">

                      <div className="flex items-center gap-3">

                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-blue-100 text-sm font-semibold text-blue-700">
                          {getInitials(user.fullName)}
                        </div>

                        <div>
                          <p className="font-medium text-slate-800">
                            {user.fullName}
                          </p>

                          <p className="text-xs text-slate-500">
                            {user.username}
                          </p>
                        </div>

                      </div>

                    </td>

                    {/* User role */}
                    <td className="px-5 py-4">

                      <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
                        roleStyles[user.role] ||
                        roleStyles.STAFF
                      }`}>
                        {user.role}
                      </span>

                    </td>

                    {/* Account status */}
                    <td className="px-5 py-4">

                      <span className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-semibold ${
                        user.active
                          ? "bg-emerald-100 text-emerald-700"
                          : "bg-red-100 text-red-700"
                      }`}>

                        <span className={`h-2 w-2 rounded-full ${
                          user.active
                            ? "bg-emerald-500"
                            : "bg-red-500"
                        }`} />

                        {user.active ? "Active" : "Inactive"}

                      </span>

                    </td>

                    {/* Creation date */}
                    <td className="whitespace-nowrap px-5 py-4 text-slate-500">
                      {formatDate(user.createdAt)}
                    </td>

                    {/* User actions */}
                    <td className="px-5 py-4">

                      <div className="flex items-center gap-2">

                        {onEdit && (
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => onEdit(user)}
                            title="Edit user"
                            aria-label={`Edit ${user.username}`}
                            className="cursor-pointer rounded-lg p-2 text-blue-600 hover:bg-blue-50 disabled:cursor-not-allowed disabled:opacity-50"
                          >
                            <Pencil size={18} aria-hidden="true" />
                          </button>
                        )}

                        {!isOwner && onToggleStatus && (
                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => onToggleStatus(user)}
                            title={
                              user.active
                                ? "Deactivate account"
                                : "Activate account"
                            }
                            aria-label={`${
                              user.active
                                ? "Deactivate"
                                : "Activate"
                            } ${user.username}`}
                            className={`cursor-pointer rounded-lg p-2 disabled:cursor-not-allowed disabled:opacity-50 ${
                              user.active
                                ? "text-red-600 hover:bg-red-50"
                                : "text-emerald-600 hover:bg-emerald-50"
                            }`}
                          >

                            {user.active ? (
                              <UserX size={18} aria-hidden="true" />
                            ) : (
                              <UserCheck size={18} aria-hidden="true" />
                            )}

                          </button>
                        )}

                        {!onEdit && !onToggleStatus && (
                          <span className="text-slate-400">—</span>
                        )}

                      </div>

                    </td>

                  </tr>
                );
              })}

            </tbody>

          </table>

        </div>

      )}

    </section>
  );
}
