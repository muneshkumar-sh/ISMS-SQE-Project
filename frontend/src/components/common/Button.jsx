
import { LoaderCircle } from "lucide-react";

const variants = {
  primary: "bg-primary text-white hover:bg-primary-hover",
  secondary: "bg-slate-200 text-slate-700 hover:bg-slate-300",
  danger: "bg-danger text-white hover:bg-red-700",
  outline: "border border-slate-300 bg-white text-slate-700 hover:bg-slate-50",
};

export default function Button({
  children,
  variant = "primary",
  type = "button",
  loading = false,
  disabled = false,
  className = "",
  ...props
}) {
  return (
    <button
      {...props}
      type={type}
      disabled={disabled || loading}
      aria-busy={loading}
      className={`
        inline-flex items-center justify-center gap-2
        rounded-lg px-4 py-2.5 text-sm font-medium
        transition-colors
        disabled:opacity-50
        ${variants[variant] || variants.primary}
        ${className}
      `}
    >
      {loading && (
        <LoaderCircle
          size={18}
          className="animate-spin"
          aria-hidden="true"
        />
      )}

      {children}
    </button>
  );
}
