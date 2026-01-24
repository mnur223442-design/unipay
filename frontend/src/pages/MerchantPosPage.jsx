import React, { useEffect, useMemo, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import QrCode from "../components/QrCode";
import { useAuth } from "../components/AuthProvider";
import { createReceipt } from "../services/receiptService";
import { getMerchantItems } from "../services/merchantItemService";
import { validatePositive, validateRequired } from "../utils/validation";

const initialCustom = { itemCode: "", itemName: "", unitPrice: "", quantity: "1" };

export default function MerchantPosPage() {
  const { session } = useAuth();
  const [items, setItems] = useState([]);
  const [search, setSearch] = useState("");
  const [cart, setCart] = useState([]);
  const [customItem, setCustomItem] = useState(initialCustom);
  const [status, setStatus] = useState({ loading: true, message: null });
  const [receipt, setReceipt] = useState(null);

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

  const filteredItems = useMemo(() => {
    if (!search.trim()) {
      return items;
    }
    const needle = search.trim().toLowerCase();
    return items.filter(
      (item) =>
        item.itemCode?.toLowerCase().includes(needle) || item.itemName?.toLowerCase().includes(needle)
    );
  }, [items, search]);

  const addToCart = (item) => {
    setCart((prev) => {
      const existing = prev.find((line) => line.itemId === item.id);
      if (existing) {
        return prev.map((line) =>
          line.itemId === item.id ? { ...line, quantity: line.quantity + 1 } : line
        );
      }
      return [
        ...prev,
        {
          itemId: item.id,
          itemCode: item.itemCode,
          itemName: item.itemName,
          unitPrice: Number(item.price),
          quantity: 1,
        },
      ];
    });
  };

  const updateQuantity = (index, value) => {
    setCart((prev) =>
      prev.map((line, idx) => (idx === index ? { ...line, quantity: Math.max(1, value) } : line))
    );
  };

  const removeLine = (index) => {
    setCart((prev) => prev.filter((_, idx) => idx !== index));
  };

  const handleAddCustom = (event) => {
    event.preventDefault();
    const nameError = validateRequired("Item name", customItem.itemName);
    const priceError = validatePositive("Unit price", customItem.unitPrice);
    const qtyError = validatePositive("Quantity", customItem.quantity);
    if (nameError || priceError || qtyError) {
      setStatus({ loading: false, message: { type: "error", text: nameError || priceError || qtyError } });
      return;
    }
    setCart((prev) => [
      ...prev,
      {
        itemId: null,
        itemCode: customItem.itemCode,
        itemName: customItem.itemName,
        unitPrice: Number(customItem.unitPrice),
        quantity: Number(customItem.quantity),
      },
    ]);
    setCustomItem(initialCustom);
  };

  const total = cart.reduce((sum, line) => sum + line.unitPrice * line.quantity, 0);

  const handleCreateReceipt = async () => {
    if (!cart.length) {
      setStatus({ loading: false, message: { type: "error", text: "Add at least one item to create a receipt." } });
      return;
    }
    try {
      const payload = {
        items: cart.map((line) => ({
          itemId: line.itemId || undefined,
          itemCode: line.itemCode || undefined,
          itemName: line.itemName,
          unitPrice: line.unitPrice,
          quantity: line.quantity,
        })),
      };
      const result = await createReceipt(session.merchantId, payload);
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Receipt failed." } });
        return;
      }
      setReceipt(result);
      setCart([]);
      setStatus({ loading: false, message: { type: "success", text: "Receipt created." } });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const copyReceiptCode = async () => {
    if (!receipt?.receiptCode) {
      return;
    }
    await navigator.clipboard.writeText(receipt.receiptCode);
    setStatus({ loading: false, message: { type: "success", text: "Receipt code copied." } });
  };

  return (
    <div className="stack">
      <PageHeader
        title="POS & receipt builder"
        subtitle="Search products, build a receipt, and generate a QR for student payments."
      />

      {status.loading ? (
        <LoadingSpinner label="Loading catalog" />
      ) : (
        status.message && <Alert type={status.message.type} message={status.message.text} />
      )}

      <section className="grid">
        <Card>
          <h3>Catalog</h3>
          <InputField
            label="Search items"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Type item name or code"
          />
          <DataTable
            columns={[
              { key: "itemCode", label: "Code" },
              { key: "itemName", label: "Item" },
              { key: "price", label: "Price" },
              {
                key: "actions",
                label: "Add",
                render: (value, row) => (
                  <Button variant="ghost" type="button" onClick={() => addToCart(row)}>
                    Add
                  </Button>
                ),
              },
            ]}
            rows={filteredItems}
          />
        </Card>

        <Card>
          <h3>Custom item</h3>
          <p className="muted">Add items not yet saved in your catalog.</p>
          <form onSubmit={handleAddCustom}>
            <InputField
              label="Item name"
              value={customItem.itemName}
              onChange={(event) => setCustomItem((prev) => ({ ...prev, itemName: event.target.value }))}
            />
            <InputField
              label="Item code (optional)"
              value={customItem.itemCode}
              onChange={(event) => setCustomItem((prev) => ({ ...prev, itemCode: event.target.value }))}
            />
            <InputField
              label="Unit price"
              type="number"
              min="1"
              step="0.01"
              value={customItem.unitPrice}
              onChange={(event) => setCustomItem((prev) => ({ ...prev, unitPrice: event.target.value }))}
            />
            <InputField
              label="Quantity"
              type="number"
              min="1"
              value={customItem.quantity}
              onChange={(event) => setCustomItem((prev) => ({ ...prev, quantity: event.target.value }))}
            />
            <Button variant="secondary" type="submit">
              Add to receipt
            </Button>
          </form>
        </Card>
      </section>

      <section className="grid">
        <Card>
          <h3>Receipt items</h3>
          {cart.length ? (
            <DataTable
              columns={[
                { key: "itemName", label: "Item" },
                { key: "unitPrice", label: "Price" },
                {
                  key: "quantity",
                  label: "Qty",
                  render: (value, row, index) => (
                    <input
                      type="number"
                      min="1"
                      value={row.quantity}
                      onChange={(event) => updateQuantity(index, Number(event.target.value))}
                    />
                  ),
                },
                {
                  key: "lineTotal",
                  label: "Line total",
                  render: (value, row) => (row.unitPrice * row.quantity).toFixed(2),
                },
                {
                  key: "remove",
                  label: "Remove",
                  render: (value, row, index) => (
                    <Button variant="ghost" type="button" onClick={() => removeLine(index)}>
                      Remove
                    </Button>
                  ),
                },
              ]}
              rows={cart.map((line, index) => ({ ...line, id: index }))}
            />
          ) : (
            <p className="muted">Add items from the catalog to build a receipt.</p>
          )}
          <div className="section-title" style={{ marginTop: "16px" }}>
            <h3>Total</h3>
            <span className="tag">BDT {total.toFixed(2)}</span>
          </div>
          <Button variant="primary" type="button" onClick={handleCreateReceipt}>
            Create receipt
          </Button>
        </Card>

        <Card>
          <h3>Receipt QR</h3>
          <p className="muted">Share the QR or receipt code for student payment.</p>
          <QrCode text={receipt?.qrData} />
          <div className="result-card">
            <p>
              <strong>Receipt code:</strong> {receipt?.receiptCode || "-"}
            </p>
            <p>
              <strong>Total:</strong> {receipt?.totalAmount ? `BDT ${receipt.totalAmount}` : "-"}
            </p>
          </div>
          <Button variant="ghost" type="button" onClick={copyReceiptCode} disabled={!receipt?.receiptCode}>
            Copy receipt code
          </Button>
        </Card>
      </section>
    </div>
  );
}
