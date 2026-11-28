import { useState } from "react";
import {
  Eye,
  EyeOff,
  UserPlus,
  Pencil,
  X,
} from "lucide-react";

import {
  createUser,
  updateUser,
} from "../../api/userApi";

import {
  getErrorMessage,
  getFieldErrors,
} from "../../utils/apiErrors";

import ErrorMessage from "../common/ErrorMessage";

const inputClass =
  "w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100 disabled:text-slate-500";

function FieldError({ message }) {
  if (!message) return null;

  return (
    <p className="mt-1 text-xs text-red-600" role="alert">
      {message}
    </p>
  );
}

export default function UserForm({
  user = null,
  onSuccess,
  onCancel,
}) {
  const isEditing = Boolean(user);
  const isOwner = user?.role === "OWNER";

  const [form, setForm] = useState({
    fullName: user?.fullName || "",
    username: user?.username || "",
    role: user?.role || "STAFF",
    password: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState("");

  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));

    setErrors((previous) => ({
      ...previous,
      [name]: "",
    }));

    setError("");
  }

  function validate() {
    const nextErrors = {};

    const fullName = form.fullName.trim();
    const username = form.username.trim();

    if (!fullName) {
      nextErrors.fullName = "Full name is required.";
    } else if (fullName.length > 100) {
      nextErrors.fullName =
        "Full name cannot exceed 100 characters.";
    }

    if (!isEditing) {
      if (!username) {
        nextErrors.username = "Username is required.";
      } else if (username.length > 100) {
        nextErrors.username =
          "Username cannot exceed 100 characters.";
      }
    }

    const allowedRoles = isOwner
      ? ["OWNER"]
      : ["MANAGER", "STAFF"];

    if (!allowedRoles.includes(form.role)) {
      nextErrors.role = "Please select a valid role.";
    }

    if (!isEditing && !form.password) {
      nextErrors.password = "Password is required.";
    }

    if (form.password) {
      const passwordBytes =
        new TextEncoder().encode(form.password).length;

      if (!form.password.trim()) {
        nextErrors.password =
          "Password cannot contain only whitespace.";
      } else if (form.password.length < 12) {
        nextErrors.password =
          "Password must contain at least 12 characters.";
      } else if (passwordBytes > 72) {
        nextErrors.password =
          "Password cannot exceed 72 UTF-8 bytes.";
      }
    }

    setErrors(nextErrors);

    return Object.keys(nextErrors).length === 0;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (submitting) return;

    setError("");

    if (!validate()) return;

    setSubmitting(true);

    let savedUser;

    try {
      if (isEditing) {
        savedUser = await updateUser(user.id, {
          fullName: form.fullName.trim(),
          role: form.role,
          password: form.password || null,
        });
      } else {
        savedUser = await createUser({
          fullName: form.fullName.trim(),
          username: form.username.trim(),
          role: form.role,
          password: form.password,
        });
      }

    } catch (err) {
      setError(getErrorMessage(err));
      setErrors(getFieldErrors(err) || {});
      return;

    } finally {
      setSubmitting(false);
    }

    setForm((previous) => ({
      ...previous,
      password: "",
    }));

    onSuccess?.(savedUser);
  }

  return (
    <section
      aria-labelledby="user-form-title"
      className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm"
    >

      {/* Form heading */}
      <div className="flex items-center justify-between gap-3 border-b border-slate-200 p-5">

        <div className="flex items-center gap-3">

          <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
            {isEditing ? (
              <Pencil size={22} aria-hidden="true" />
            ) : (
              <UserPlus size={22} aria-hidden="true" />
            )}
          </div>

          <div>
            <h2
              id="user-form-title"
              className="text-lg font-semibold text-slate-800"
            >
              {isEditing ? "Edit User" : "Add User"}
            </h2>

            <p className="text-sm text-slate-500">
              {isEditing
                ? "Update existing account details."
                : "Create a new system account."}
            </p>
          </div>

        </div>

        <button
          type="button"
          onClick={onCancel}
          disabled={submitting}
          aria-label="Close user form"
          className="cursor-pointer rounded-lg p-2 text-slate-500 hover:bg-slate-100 disabled:opacity-50"
        >
          <X size={20} aria-hidden="true" />
        </button>

      </div>

      <form
        onSubmit={handleSubmit}
        noValidate
        className="space-y-5 p-5"
      >

        {error && <ErrorMessage message={error} />}

        <fieldset
          disabled={submitting}
          className="grid grid-cols-1 gap-5 md:grid-cols-2"
        >

          {/* Full name */}
          <div>
            <label
              htmlFor="user-full-name"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Full Name *
            </label>

            <input
              id="user-full-name"
              name="fullName"
              type="text"
              value={form.fullName}
              onChange={handleChange}
              placeholder="Enter full name"
              maxLength={100}
              autoComplete="name"
              required
              aria-invalid={Boolean(errors.fullName)}
              className={inputClass}
            />

            <FieldError message={errors.fullName} />
          </div>

          {/* Username */}
          <div>
            <label
              htmlFor="user-username"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Username *
            </label>

            <input
              id="user-username"
              name="username"
              type="text"
              value={form.username}
              onChange={handleChange}
              placeholder="Enter username"
              maxLength={100}
              autoComplete="username"
              disabled={isEditing}
              required
              aria-invalid={Boolean(errors.username)}
              className={inputClass}
            />

            {isEditing && (
              <p className="mt-1 text-xs text-slate-500">
                Username cannot be changed.
              </p>
            )}

            <FieldError message={errors.username} />
          </div>

          {/* Role */}
          <div>
            <label
              htmlFor="user-role"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              Role *
            </label>

            <select
              id="user-role"
              name="role"
              value={form.role}
              onChange={handleChange}
              disabled={isOwner}
              required
              aria-invalid={Boolean(errors.role)}
              className={inputClass}
            >
              {isOwner ? (
                <option value="OWNER">Owner</option>
              ) : (
                <>
                  <option value="MANAGER">Manager</option>
                  <option value="STAFF">Staff</option>
                </>
              )}
            </select>

            <FieldError message={errors.role} />
          </div>

          {/* Password */}
          <div>
            <label
              htmlFor="user-password"
              className="mb-2 block text-sm font-medium text-slate-700"
            >
              {isEditing
                ? "New Password (optional)"
                : "Password *"}
            </label>

            <div className="relative">

              <input
                id="user-password"
                name="password"
                type={showPassword ? "text" : "password"}
                value={form.password}
                onChange={handleChange}
                placeholder={
                  isEditing
                    ? "Enter new password"
                    : "Enter password"
                }
                autoComplete="new-password"
                required={!isEditing}
                aria-invalid={Boolean(errors.password)}
                className={`${inputClass} pr-12`}
              />

              <button
                type="button"
                onClick={() =>
                  setShowPassword((previous) => !previous)
                }
                aria-label={
                  showPassword
                    ? "Hide password"
                    : "Show password"
                }
                className="absolute right-3 top-1/2 -translate-y-1/2 cursor-pointer text-slate-500"
              >
                {showPassword ? (
                  <EyeOff size={18} aria-hidden="true" />
                ) : (
                  <Eye size={18} aria-hidden="true" />
                )}
              </button>

            </div>

            <p className="mt-1 text-xs text-slate-500">
              {isEditing
                ? "Leave blank to keep existing password."
                : "Minimum 12 characters, maximum 72 UTF-8 bytes."}
            </p>

            <FieldError message={errors.password} />
          </div>

        </fieldset>

        {/* Form actions */}
        <div className="flex justify-end gap-3 border-t border-slate-200 pt-5">

          <button
            type="button"
            onClick={onCancel}
            disabled={submitting}
            className="cursor-pointer rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
          >
            Cancel
          </button>

          <button
            type="submit"
            disabled={submitting}
            className="cursor-pointer rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {submitting
              ? "Saving..."
              : isEditing
                ? "Save Changes"
                : "Create User"}
          </button>

        </div>

      </form>

    </section>
  );
}
