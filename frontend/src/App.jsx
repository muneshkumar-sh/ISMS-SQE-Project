
import { Plus } from "lucide-react";
import Button from "./components/common/Button";
import Input from "./components/common/Input";

function App() {
  return (
    <main className="min-h-screen bg-app-background flex items-center justify-center p-6">
      <div className="w-full max-w-lg rounded-xl bg-white p-8 shadow-sm border border-slate-200">

        <h1 className="text-2xl font-bold text-primary">
          ISMS - Frontend Foundation
        </h1>

        <p className="mt-2 text-sm text-slate-500">
          Reusable UI components verification
        </p>

        <div className="mt-6 space-y-4">
          <Input
            label="Product Name"
            placeholder="Enter product name"
            required
          />

          <Input
            label="SKU"
            placeholder="Enter SKU"
            error="SKU is required"
            required
          />

          <div className="flex flex-wrap gap-3">
            <Button>
              <Plus size={18} />
              Add Product
            </Button>

            <Button variant="secondary">
              Cancel
            </Button>

            <Button variant="danger">
              Delete
            </Button>

            <Button variant="outline">
              View Details
            </Button>

            <Button loading>
              Saving...
            </Button>
          </div>
        </div>

      </div>
    </main>
  );
}

export default App;
