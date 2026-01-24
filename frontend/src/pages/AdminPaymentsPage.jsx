import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { openCsv } from "../services/api";
import { getPayments, updatePaymentStatus } from "../services/adminService";

const defaultFilters = {
  q: "",
  status: "",
  method: "",
  page: "1",
  size: "20",
};

export default function AdminPaymentsPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [payments, setPayments] = useState([]);
  const [summary, setSummary] = useState("");
  const [status, setStatus] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [updateForm, setUpdateForm] = useState({ paymentId: "", status: "PENDING" });

  const loadPayments = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getPayments(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load payments.");
      }
      setPayments(data.payments || []);
      setSummary(`Total payments: ${data.total}`);
    } catch (error) {
      setStatus({ type: "error", text: error.message });
    }
  };

  useEffect(() => {
    loadPayments(filters);
  }, []);

  const handleFilterSubmit = (event) => {
    event.preventDefault();
    loadPayments(filters);
  };

  const handleFilterReset = () => {
    setFilters(defaultFilters);
    loadPayments(defaultFilters);
  };

  const handleExport = () => {
    openCsv("/api/admin/payments", filters);
  };

  const handleUpdateSubmit = async (event) => {
    event.preventDefault();
    try {
      const result = await updatePaymentStatus(updateForm);
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Payment updated." });
      if (result.success) {
        setModalOpen(false);
        setUpdateForm({ paymentId: "", status: "PENDING" });
        await loadPayments(filters);
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="Payment oversight"
        subtitle="Filter payments, export reports, and update payment statuses."
        actions={
          <Button variant="primary" onClick={() => setModalOpen(true)}>
            Update payment status
          </Button>
        }
      />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleFilterSubmit} onReset={handleFilterReset}>
          <InputField
            label="Search"
            value={filters.q}
            onChange={(event) => setFilters((prev) => ({ ...prev, q: event.target.value }))}
            placeholder="Reference, student, merchant"
          />
          <SelectField
            label="Status"
            value={filters.status}
            onChange={(event) => setFilters((prev) => ({ ...prev, status: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "PENDING", label: "Pending" },
              { value: "PAID", label: "Paid" },
              { value: "FAILED", label: "Failed" },
            ]}
          />
            <SelectField
              label="Method"
              value={filters.method}
              onChange={(event) => setFilters((prev) => ({ ...prev, method: event.target.value }))}
              options={[
                { value: "", label: "All" },
                { value: "WALLET", label: "Wallet" },
                { value: "PAY_LATER", label: "Pay later" },
              ]}
            />
          <InputField
            label="Page"
            type="number"
            min="1"
            value={filters.page}
            onChange={(event) => setFilters((prev) => ({ ...prev, page: event.target.value }))}
          />
          <InputField
            label="Size"
            type="number"
            min="1"
            max="100"
            value={filters.size}
            onChange={(event) => setFilters((prev) => ({ ...prev, size: event.target.value }))}
          />
          <div className="page-actions">
            <Button variant="primary" type="submit">
              Apply
            </Button>
            <Button variant="ghost" type="reset">
              Reset
            </Button>
            <Button variant="ghost" type="button" onClick={handleExport}>
              Export CSV
            </Button>
          </div>
        </form>
        {summary && <p className="notice">{summary}</p>}
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "studentName", label: "Student" },
            { key: "studentId", label: "Student ID" },
            { key: "merchantName", label: "Merchant" },
            { key: "amount", label: "Amount" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "purpose", label: "Purpose" },
            { key: "limitOverride", label: "Override" },
            { key: "overrideReason", label: "Reason" },
            { key: "reference", label: "Reference" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={payments}
        />
      </Card>

      <Modal
        title="Update payment status"
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        footer={
          <Button variant="primary" type="submit" form="paymentStatusForm">
            Update payment
          </Button>
        }
      >
        <form id="paymentStatusForm" onSubmit={handleUpdateSubmit}>
          <InputField
            label="Payment ID"
            type="number"
            value={updateForm.paymentId}
            onChange={(event) => setUpdateForm((prev) => ({ ...prev, paymentId: event.target.value }))}
          />
          <SelectField
            label="Status"
            value={updateForm.status}
            onChange={(event) => setUpdateForm((prev) => ({ ...prev, status: event.target.value }))}
            options={[
              { value: "PENDING", label: "Pending" },
              { value: "PAID", label: "Paid" },
              { value: "FAILED", label: "Failed" },
            ]}
          />
        </form>
      </Modal>
    </div>
  );
}
