
import { useState } from "react";
import { Plus } from "lucide-react";

import Button from "./components/common/Button";
import Input from "./components/common/Input";
import LoadingSpinner from "./components/common/LoadingSpinner";
import ErrorMessage from "./components/common/ErrorMessage";
import StatusBadge from "./components/common/StatusBadge";
import SearchBar from "./components/common/SearchBar";
import DataTable from "./components/common/DataTable";
import Modal from "./components/common/Modal";
import ConfirmDialog from "./components/common/ConfirmDialog";
import EmptyState from "./components/common/EmptyState";

const products = [
  {
    id: 1,
    sku: "P001",
    name: "Keyboard",
    price: 2500,
    quantity: 20,
    status: "IN_STOCK",
  },
  {
    id: 2,
    sku: "P002",
    name: "Mouse",
    price: 1200,
    quantity: 3,
    status: "LOW_STOCK",
  },
  {
    id: 3,
    sku: "P003",
    name: "USB Cable",
    price: 500,
    quantity: 0,
    status: "OUT_OF_STOCK",
  },
];

function App() {
  const [search, setSearch] = useState("");
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [error, setError] = useState(
    "This is a sample backend error message."
  );
  const [feedback, setFeedback] = useState("");

  const filteredProducts = products.filter((product) =>
    `${product.name} ${product.sku}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  const columns = [
    { key: "sku", label: "SKU" },
    { key: "name", label: "Product Name" },
    {
      key: "price",
      label: "Price",
      render: (row) =>
        `Rs. ${row.price.toLocaleString()}`,
    },
    { key: "quantity", label: "Quantity" },
    {
      key: "status",
      label: "Status",
      render: (row) => (
        <StatusBadge status={row.status} />
      ),
    },
    {
      key: "actions",
      label: "Actions",
      render: () => (
        <Button
          variant="danger"
          onClick={() => setConfirmOpen(true)}
        >
          Deactivate
        </Button>
      ),
    },
  ];

  return (
    <main className="min-h-screen bg-app-background p-6">
      <div className="mx-auto max-w-6xl space-y-6">

        <div>
          <h1 className="text-3xl font-bold text-primary">
            ISMS - UI Components
          </h1>

          <p className="mt-2 text-slate-500">
            Frontend foundation verification
          </p>
        </div>

        <ErrorMessage
          message={error}
          onDismiss={() => setError("")}
        />

        {feedback && (
          <div
            role="status"
            className="rounded-lg bg-green-50 p-4 text-green-700"
          >
            {feedback}
          </div>
        )}

        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-6">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <h2 className="text-xl font-semibold">
              Products
            </h2>

            <Button onClick={() => setModalOpen(true)}>
              <Plus size={18} />
              Add Product
            </Button>
          </div>

          <SearchBar
            value={search}
            onChange={setSearch}
            placeholder="Search products..."
          />

          <DataTable
            columns={columns}
            data={filteredProducts}
            emptyMessage="No matching products found."
          />
        </section>

        <div className="grid gap-6 md:grid-cols-2">
          <section className="rounded-xl border border-slate-200 bg-white p-6">
            <h2 className="font-semibold">
              Loading State
            </h2>

            <LoadingSpinner message="Loading products..." />
          </section>

          <section className="rounded-xl border border-slate-200 bg-white p-6">
            <h2 className="font-semibold">
              Empty State
            </h2>

            <EmptyState
              title="No sales found"
              message="Sales records will appear here."
            />
          </section>
        </div>

        <Modal
          open={modalOpen}
          onClose={() => setModalOpen(false)}
          title="Add Product"
          footer={
            <>
              <Button
                variant="outline"
                onClick={() => setModalOpen(false)}
              >
                Cancel
              </Button>

              <Button
                onClick={() => {
                  setModalOpen(false);
                  setFeedback("Modal action verified.");
                }}
              >
                Test Save
              </Button>
            </>
          }
        >
          <div className="space-y-4">
            <Input
              label="Product Name"
              placeholder="Enter product name"
              required
            />

            <Input
              label="SKU"
              placeholder="Enter SKU"
              required
            />

            <Input
              label="Price"
              type="number"
              placeholder="Enter price"
              min="0.01"
              step="0.01"
              required
            />
          </div>
        </Modal>

        <ConfirmDialog
          open={confirmOpen}
          onClose={() => setConfirmOpen(false)}
          onConfirm={() => {
            setConfirmOpen(false);
            setFeedback("Confirmation action verified.");
          }}
          title="Deactivate Product"
          message="Are you sure you want to deactivate this product?"
          confirmText="Deactivate"
        />

      </div>
    </main>
  );
}

export default App;
