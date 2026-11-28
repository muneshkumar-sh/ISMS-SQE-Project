import { Construction } from "lucide-react";

export default function ModulePlaceholder({ title }) {
  return (
    <section className="space-y-6">

      <div>
        <h1 className="text-2xl font-bold text-slate-800">
          {title}
        </h1>

        <p className="mt-1 text-sm text-slate-500">
          Inventory and Stock Management System
        </p>
      </div>

      <div className="flex flex-col items-center justify-center rounded-xl border border-slate-200 bg-white px-6 py-20 text-center shadow-sm">

        <div className="mb-5 rounded-full bg-blue-50 p-5">
          <Construction
            size={40}
            className="text-blue-600"
            aria-hidden="true"
          />
        </div>

        <h2 className="text-xl font-semibold text-slate-800">
          {title}
        </h2>

        <p className="mt-2 text-sm text-slate-500">
          This module is currently under development.
        </p>

      </div>

    </section>
  );
}
