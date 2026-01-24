import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";
import { createMerchantItem, getMerchantItems } from "../services/merchantItemService";
import { validatePositive, validateRequired } from "../utils/validation";

const initialForm = {
  itemCode: "",
  itemName: "",
  price: "",
  stockQty: "",
};

export default function MerchantItemsPage() {
  const { session } = useAuth();
  const [items, setItems] = useState([]);
  const [search, setSearch] = useState("");
  const [form, setForm] = useState(initialForm);
  const [status, setStatus] = useState({ loading: true, message: null });

  const loadItems = async (query = "") => {
    if (!session.merchantId) {
      return;
    }
    setStatus((prev) => ({ ...prev, loading: true }));
    try {
      const result = await getMerchantItems(session.merchantId, { q: query });
      if (!result.success) {
        throw new Error(result.message || "Unable to load items.");
      }
      setItems(result.items || []);
      setStatus({ loading: false, message: null });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: error.message } });
    }
  };

  useEffect(() => {
    loadItems("");
  }, [session.merchantId]);

  const handleSearch = (event) => {
    event.preventDefault();
    loadItems(search.trim());
  };

  const handleAdd = async (event) => {
    event.preventDefault();
    const codeError = validateRequired("Item code", form.itemCode);
    const nameError = validateRequired("Item name", form.itemName);
    const priceError = validatePositive("Price", form.price);
    if (codeError || nameError || priceError) {
      setStatus({ loading: false, message: { type: "error", text: codeError || nameError || priceError } });
      return;
    }
    try {
      const result = await createMerchantItem(session.merchantId, {
        itemCode: form.itemCode,
        itemName: form.itemName,
        price: form.price,
        stockQty: form.stockQty,
      });
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Item not saved." } });
        return;
      }
      setStatus({ loading: false, message: { type: "success", text: "Item added to catalog." } });
      setForm(initialForm);
      await loadItems(search.trim());
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  return (
    <div className="stack">
      <PageHeader title="Item catalog" subtitle="Manage product codes, pricing, and stock levels." />

      {status.loading ? (
        <LoadingSpinner label="Loading items" />
      ) : (
        status.message && <Alert type={status.message.type} message={status.message.text} />
      )}

      <section className="grid">
        <Card>
          <h3>Add a new item</h3>
          <form onSubmit={handleAdd}>
            <InputField
              label="Item code"
              value={form.itemCode}
              onChange={(event) => setForm((prev) => ({ ...prev, itemCode: event.target.value }))}
              placeholder="CAF-ESP-01"
            />
            <InputField
              label="Item name"
              value={form.itemName}
              onChange={(event) => setForm((prev) => ({ ...prev, itemName: event.target.value }))}
              placeholder="Espresso"
            />
            <InputField
              label="Price (BDT)"
              type="number"
              min="1"
              step="0.01"
              value={form.price}
              onChange={(event) => setForm((prev) => ({ ...prev, price: event.target.value }))}
            />
            <InputField
              label="Stock available"
              type="number"
              min="0"
              value={form.stockQty}
              onChange={(event) => setForm((prev) => ({ ...prev, stockQty: event.target.value }))}
            />
            <Button variant="primary" type="submit">
              Add item
            </Button>
          </form>
        </Card>
        <Card>
          <h3>Search items</h3>
          <form onSubmit={handleSearch}>
            <InputField
              label="Search by code or name"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search catalog"
            />
            <Button variant="ghost" type="submit">
              Search
            </Button>
          </form>
          <DataTable
            columns={[
              { key: "itemCode", label: "Code" },
              { key: "itemName", label: "Item" },
              { key: "price", label: "Price" },
              { key: "stockQty", label: "Stock" },
              { key: "isActive", label: "Active" },
            ]}
            rows={items}
          />
        </Card>
      </section>
    </div>
  );
}
