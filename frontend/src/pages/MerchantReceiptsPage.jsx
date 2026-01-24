import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";
import { attachReceiptPayment, downloadReceiptPdf, getMerchantReceipts, markReceiptCash } from "../services/receiptService";

export default function MerchantReceiptsPage() {
  const { session } = useAuth();
  const [receipts, setReceipts] = useState([]);
  const [status, setStatus] = useState({ loading: true, message: null });
  const [activeModal, setActiveModal] = useState("");
  const [selectedReceipt, setSelectedReceipt] = useState(null);
  const [reference, setReference] = useState("");
  const [studentCode, setStudentCode] = useState("");

  const loadReceipts = async () => {
    if (!session.merchantId) {
      return;
    }
    setStatus((prev) => ({ ...prev, loading: true }));
    try {
      const result = await getMerchantReceipts(session.merchantId);
      if (!result.success) {
        throw new Error(result.message || "Unable to load receipts.");
      }
      setReceipts(result.receipts || []);
      setStatus({ loading: false, message: null });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: error.message } });
    }
  };

  useEffect(() => {
    loadReceipts();
  }, [session.merchantId]);

  const openAttachModal = (receipt) => {
    setSelectedReceipt(receipt);
    setReference("");
    setActiveModal("attach");
  };

  const openCashModal = (receipt) => {
    setSelectedReceipt(receipt);
    setStudentCode("");
    setActiveModal("cash");
  };

  const handleAttach = async (event) => {
    event.preventDefault();
    if (!reference.trim()) {
      setStatus({ loading: false, message: { type: "error", text: "Enter a transaction reference." } });
      return;
    }
    try {
      const result = await attachReceiptPayment(selectedReceipt.receiptCode, { reference: reference.trim() });
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Unable to link payment." } });
        return;
      }
      setActiveModal("");
      await loadReceipts();
      setStatus({ loading: false, message: { type: "success", text: "Receipt linked to payment." } });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const handleCash = async (event) => {
    event.preventDefault();
    if (!studentCode.trim()) {
      setStatus({ loading: false, message: { type: "error", text: "Enter the student ID." } });
      return;
    }
    try {
      const result = await markReceiptCash(selectedReceipt.receiptCode, { studentId: studentCode.trim() });
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Unable to mark cash." } });
        return;
      }
      setActiveModal("");
      await loadReceipts();
      setStatus({ loading: false, message: { type: "success", text: "Cash payment recorded." } });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const handleDownload = async (receiptCode) => {
    try {
      const blob = await downloadReceiptPdf(receiptCode);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `receipt-${receiptCode}.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Unable to download receipt." } });
    }
  };

  return (
    <div className="stack">
      <PageHeader title="Receipts" subtitle="Track pending receipts and confirm payments." />

      {status.loading ? (
        <LoadingSpinner label="Loading receipts" />
      ) : (
        status.message && <Alert type={status.message.type} message={status.message.text} />
      )}

      <Card>
        <DataTable
          columns={[
            { key: "receiptCode", label: "Receipt code" },
            { key: "totalAmount", label: "Total" },
            { key: "studentId", label: "Student ID" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "paymentReference", label: "Reference" },
            { key: "createdAt", label: "Created" },
            {
              key: "actions",
              label: "Actions",
              render: (value, row) => (
                <div className="stack-inline">
                  <Button
                    variant="ghost"
                    type="button"
                    disabled={row.status !== "PENDING"}
                    onClick={() => openAttachModal(row)}
                  >
                    Attach payment
                  </Button>
                  <Button
                    variant="ghost"
                    type="button"
                    disabled={row.status !== "PENDING"}
                    onClick={() => openCashModal(row)}
                  >
                    Mark cash
                  </Button>
                  <Button
                    variant="ghost"
                    type="button"
                    disabled={row.status !== "PAID"}
                    onClick={() => handleDownload(row.receiptCode)}
                  >
                    Download
                  </Button>
                </div>
              ),
            },
          ]}
          rows={receipts}
        />
      </Card>

      <Modal
        title="Attach payment reference"
        isOpen={activeModal === "attach"}
        onClose={() => setActiveModal("")}
        footer={
          <Button variant="primary" type="submit" form="attachReceiptForm">
            Link payment
          </Button>
        }
      >
        <form id="attachReceiptForm" onSubmit={handleAttach}>
          <InputField
            label="Receipt code"
            value={selectedReceipt?.receiptCode || ""}
            readOnly
          />
          <InputField
            label="Payment reference"
            value={reference}
            onChange={(event) => setReference(event.target.value)}
            placeholder="UPY-XXXX"
          />
        </form>
      </Modal>

      <Modal
        title="Mark cash payment"
        isOpen={activeModal === "cash"}
        onClose={() => setActiveModal("")}
        footer={
          <Button variant="primary" type="submit" form="cashReceiptForm">
            Confirm cash
          </Button>
        }
      >
        <form id="cashReceiptForm" onSubmit={handleCash}>
          <InputField
            label="Receipt code"
            value={selectedReceipt?.receiptCode || ""}
            readOnly
          />
          <InputField
            label="Student ID"
            value={studentCode}
            onChange={(event) => setStudentCode(event.target.value)}
            placeholder="STU1001"
          />
        </form>
      </Modal>
    </div>
  );
}
