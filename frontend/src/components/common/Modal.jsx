
import { useEffect, useId, useRef } from "react";
import { X } from "lucide-react";

export default function Modal({
  open = false,
  onClose,
  title,
  children,
  footer,
  size = "md",
  busy = false,
}) {
  const dialogRef = useRef(null);
  const titleId = useId();

  const sizes = {
    sm: "max-w-sm",
    md: "max-w-lg",
    lg: "max-w-2xl",
    xl: "max-w-4xl",
  };

  useEffect(() => {
    const dialog = dialogRef.current;

    if (open && !dialog.open) {
      dialog.showModal();
    } else if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  function handleCancel(event) {
    event.preventDefault();

    if (!busy) {
      onClose?.();
    }
  }

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby={titleId}
      onCancel={handleCancel}
      className={`fixed inset-0 m-auto w-[calc(100%-2rem)] ${
        sizes[size] || sizes.md
      } max-h-[90vh] overflow-y-auto rounded-xl bg-white p-0 text-slate-900 shadow-xl backdrop:bg-slate-900/50`}
    >
      <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
        <h2
          id={titleId}
          className="text-lg font-semibold"
        >
          {title}
        </h2>

        <button
          type="button"
          onClick={onClose}
          disabled={busy}
          aria-label="Close dialog"
          className="rounded-lg p-2 text-slate-500 hover:bg-slate-100 disabled:opacity-50"
        >
          <X size={20} />
        </button>
      </div>

      <div className="p-6">
        {children}
      </div>

      {footer && (
        <div className="flex flex-wrap justify-end gap-3 border-t border-slate-200 px-6 py-4">
          {footer}
        </div>
      )}
    </dialog>
  );
}
