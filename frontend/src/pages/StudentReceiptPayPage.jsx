import React, { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { useAuth } from "../components/AuthProvider";
import { createLimitRequest } from "../services/limitRequestService";
import { downloadReceiptPdf, getReceiptDetails, payReceipt } from "../services/receiptService";

export default function StudentReceiptPayPage() {
  const location = useLocation();
  const { session } = useAuth();
  const [codeInput, setCodeInput] = useState("");
  const [receipt, setReceipt] = useState(null);
  const [items, setItems] = useState([]);
  const [status, setStatus] = useState(null);
  const [payForm, setPayForm] = useState({ paymentMethod: "WALLET", password: "" });
  const [limitModal, setLimitModal] = useState({ open: false, detail: null });
  const [requestReason, setRequestReason] = useState("");
  const [requestStatus, setRequestStatus] = useState(null);

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    const code = params.get("code");
    if (code) {
      setCodeInput(code);
      loadReceipt(code);
    }
  }, [location.search]);

  const parseReceiptCode = (value) => {
    if (!value) {
      return "";
    }
    const trimmed = value.trim();
    if (trimmed.startsWith("UNIPAY|RECEIPT|")) {
      const parts = trimmed.split("|");
      return parts.length >= 3 ? parts[2] : "";
    }
    return trimmed;
  };

  const loadReceipt = async (code) => {
    const parsedCode = parseReceiptCode(code);
    if (!parsedCode) {
      return;
    }
    setStatus({ type: "info", text: "Loading receipt..." });
    try {
      const result = await getReceiptDetails(parsedCode);
      if (!result.success) {
        setStatus({ type: "error", text: result.message || "Receipt not found." });
        setReceipt(null);
        return;
      }
      setReceipt(result.receipt);
      setItems(result.items || []);
      setStatus(null);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleLookup = (event) => {
    event.preventDefault();
    loadReceipt(codeInput);
  };

  const openLimitModal = (detail) => {
    setLimitModal({ open: true, detail });
    setRequestReason("");
    setRequestStatus(null);
  };

  const handlePay = async (event) => {
    event.preventDefault();
    if (!receipt?.receiptCode) {
      setStatus({ type: "error", text: "Load a receipt first." });
      return;
    }
    if (!payForm.password.trim()) {
      setStatus({ type: "error", text: "Enter your password to confirm payment." });
      return;
    }
    setStatus({ type: "info", text: "Processing payment..." });
    try {
      const result = await payReceipt(receipt.receiptCode, payForm);
      if (!result.success) {
        if (result.code === "LIMIT_EXCEEDED") {
          openLimitModal(result);
          setStatus(null);
          return;
        }
        setStatus({ type: "error", text: result.message || "Payment failed." });
        return;
      }
      setStatus({ type: "success", text: result.message || "Payment completed." });
      await loadReceipt(receipt.receiptCode);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleConfirmOverpay = async () => {
    try {
      const result = await payReceipt(receipt.receiptCode, { ...payForm, confirmOverride: true });
      if (!result.success) {
        setRequestStatus({ type: "error", text: result.message || "Payment failed." });
        return;
      }
      setLimitModal({ open: false, detail: null });
      setStatus({ type: "success", text: result.message || "Payment completed." });
      await loadReceipt(receipt.receiptCode);
    } catch (error) {
      setRequestStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleLimitRequest = async () => {
    if (!requestReason.trim()) {
      setRequestStatus({ type: "error", text: "Provide a reason for the request." });
      return;
    }
    try {
      const result = await createLimitRequest(session.studentId, {
        requestType: "OVERPAY",
        limitType: limitModal.detail?.limitType,
        reason: requestReason.trim(),
        paymentAmount: receipt?.totalAmount,
        paymentMethod: payForm.paymentMethod,
        merchantId: receipt?.merchantId,
      });
      if (!result.success) {
        setRequestStatus({ type: "error", text: result.message || "Request failed." });
        return;
      }
      setRequestStatus({ type: "success", text: result.message || "Request submitted." });
      setLimitModal({ open: false, detail: null });
    } catch (error) {
      setRequestStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleDownload = async () => {
    if (!receipt?.receiptCode) {
      return;
    }
    try {
      const blob = await downloadReceiptPdf(receipt.receiptCode);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `receipt-${receipt.receiptCode}.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (error) {
      setStatus({ type: "error", text: "Unable to download receipt." });
    }
  };

  return (
    <div className="stack">
      <PageHeader title="Receipt payment" subtitle="Pay a merchant receipt by scanning QR or entering the code." />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleLookup}>
          <InputField
            label="Receipt code"
            value={codeInput}
            onChange={(event) => setCodeInput(event.target.value)}
            placeholder="RCT-XXXX"
          />
          <div className="page-actions">
            <Button variant="primary" type="submit">
              Load receipt
            </Button>
          </div>
        </form>
      </Card>

      {receipt && (
        <>
          <section className="grid">
            <Card>
              <h3>Receipt summary</h3>
              <div className="result-card">
                <p>
                  <strong>Merchant:</strong> {receipt.merchantName}
                </p>
                <p>
                  <strong>Total:</strong> BDT {receipt.totalAmount}
                </p>
                <p>
                  <strong>Status:</strong> {receipt.status}
                </p>
                <p>
                  <strong>Payment method:</strong> {receipt.paymentMethod || "-"}
                </p>
              </div>
              {receipt.status === "PAID" && (
                <Button variant="ghost" type="button" onClick={handleDownload}>
                  Download receipt PDF
                </Button>
              )}
            </Card>
            <Card>
              <h3>Confirm payment</h3>
              <form onSubmit={handlePay}>
                <SelectField
                  label="Payment method"
                  value={payForm.paymentMethod}
                  onChange={(event) => setPayForm((prev) => ({ ...prev, paymentMethod: event.target.value }))}
                  options={[
                    { value: "WALLET", label: "Wallet" },
                    { value: "PAY_LATER", label: "Pay later" },
                  ]}
                />
                <InputField
                  label="Password"
                  type="password"
                  value={payForm.password}
                  onChange={(event) => setPayForm((prev) => ({ ...prev, password: event.target.value }))}
                />
                <Button variant="primary" type="submit" disabled={receipt.status === "PAID"}>
                  Pay receipt
                </Button>
              </form>
              {receipt.status === "PAID" && (
                <p className="muted" style={{ marginTop: "8px" }}>
                  Receipt already paid. Download the PDF above.
                </p>
              )}
            </Card>
          </section>

          <Card>
            <h3>Receipt items</h3>
            <DataTable
              columns={[
                { key: "itemName", label: "Item" },
                { key: "quantity", label: "Qty" },
                { key: "unitPrice", label: "Unit price" },
                { key: "lineTotal", label: "Line total" },
              ]}
              rows={items}
            />
          </Card>
        </>
      )}

      <Modal
        title="Limit exceeded"
        isOpen={limitModal.open}
        onClose={() => setLimitModal({ open: false, detail: null })}
        footer={
          limitModal.detail?.reasonCode === "CONFIRM_REQUIRED" ? (
            <Button variant="primary" type="button" onClick={handleConfirmOverpay}>
              Confirm overpay
            </Button>
          ) : limitModal.detail?.limitType === "DAILY" || limitModal.detail?.limitType === "MONTHLY" ? (
            <Button variant="primary" type="button" onClick={handleLimitRequest}>
              Send request
            </Button>
          ) : null
        }
      >
        <p className="muted">{limitModal.detail?.message}</p>
        {limitModal.detail?.reasonCode === "CONFIRM_REQUIRED" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Confirming will lock future overpays until the admin approves again.
          </div>
        )}
        {limitModal.detail?.limitType === "PER_TXN" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Per-transaction limits cannot be exceeded.
          </div>
        )}
        {limitModal.detail?.limitType === "CREDIT" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Pay later limit reached. Submit a limit increase request.
          </div>
        )}
        {(limitModal.detail?.limitType === "DAILY" || limitModal.detail?.limitType === "MONTHLY") &&
          limitModal.detail?.reasonCode !== "CONFIRM_REQUIRED" && (
            <>
              <InputField
                label="Reason for overpay"
                value={requestReason}
                onChange={(event) => setRequestReason(event.target.value)}
                placeholder="Explain why you need to exceed the limit"
              />
            </>
          )}
        {requestStatus && <Alert type={requestStatus.type} message={requestStatus.text} />}
      </Modal>
    </div>
  );
}
