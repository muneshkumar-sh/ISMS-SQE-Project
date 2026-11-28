
import { useId } from "react";

export default function Input({
  label,
  error,
  id,
  className = "",
  required = false,
  ...props
}) {
  const generatedId = useId();
  const inputId = id || generatedId;

  return (
    <div className="w-full">
      {label && (
        <label
          htmlFor={inputId}
          className="mb-1.5 block text-sm font-medium text-slate-700"
        >
          {label}

          {required && (
            <span className="ml-1 text-danger">*</span>
          )}
        </label>
      )}

      <input
        {...props}
        id={inputId}
        required={required}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${inputId}-error` : undefined}
        className={`
          w-full rounded-lg border bg-white px-3 py-2.5
          text-sm text-slate-900
          placeholder:text-slate-400
          focus:border-primary focus:ring-2 focus:ring-blue-100
          focus:outline-none
          disabled:bg-slate-100
          ${error ? "border-danger" : "border-slate-300"}
          ${className}
        `}
      />

      {error && (
        <p
          id={`${inputId}-error`}
          className="mt-1 text-sm text-danger"
          role="alert"
        >
          {error}
        </p>
      )}
    </div>
  );
}
