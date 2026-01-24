import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { decideLimitRequest, getLimitRequests } from "../services/limitRequestService";

const defaultFilters = {
  status: "",
  type: "",
  q: "",
  page: "1",
  size: "20",
};

export default function AdminRequestsPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [requests, setRequests] = useState([]);
  const [summary, setSummary] = useState("");
  const [status, setStatus] = useState(null);
  const [selectedIds, setSelectedIds] = useState(new Set());
  const [modalOpen, setModalOpen] = useState(false);
  const [decisionForm, setDecisionForm] = useState({ requestId: "", decision: "APPROVED", adminNote: "" });

  const loadRequests = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getLimitRequests(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load requests.");
      }
      setRequests(data.requests || []);
      setSummary(`Total requests: ${data.total}`);
      setSelectedIds(new Set());
    } catch (error) {
      setStatus({ type: "error", text: error.message });
    }
  };

  useEffect(() => {
    loadRequests(filters);
  }, []);

  const handleSubmit = (event) => {
    event.preventDefault();
    loadRequests(filters);
  };

  const handleReset = () => {
    setFilters(defaultFilters);
    loadRequests(defaultFilters);
  };

  const handleDecisionSubmit = async (event) => {
    event.preventDefault();
    try {
      const result = await decideLimitRequest(decisionForm);
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Decision saved." });
      if (result.success) {
        setModalOpen(false);
        setDecisionForm({ requestId: "", decision: "APPROVED", adminNote: "" });
        await loadRequests(filters);
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const toggleSelection = (requestId, checked) => {
    setSelectedIds((prev) => {
      const updated = new Set(prev);
      if (checked) {
        updated.add(requestId);
      } else {
        updated.delete(requestId);
      }
      return updated;
    });
  };

  const selectAllPending = (checked) => {
    if (!checked) {
      setSelectedIds(new Set());
      return;
    }
    const pendingIds = requests.filter((item) => item.status === "PENDING").map((item) => item.id);
    setSelectedIds(new Set(pendingIds));
  };

  const handleQuickDecision = async (requestId, decision) => {
    try {
      const result = await decideLimitRequest({ requestId, decision, adminNote: "" });
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Decision saved." });
      if (result.success) {
        await loadRequests(filters);
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleBatchApprove = async () => {
    const pendingIds = requests.filter((item) => item.status === "PENDING").map((item) => item.id);
    const idsToApprove = pendingIds.filter((id) => selectedIds.has(id));
    if (!idsToApprove.length) {
      setStatus({ type: "info", text: "Select pending requests to approve." });
      return;
    }
    try {
      const results = await Promise.all(
        idsToApprove.map((requestId) =>
          decideLimitRequest({ requestId, decision: "APPROVED", adminNote: "Batch approved" })
        )
      );
      const failures = results.filter((result) => !result.success);
      if (failures.length) {
        setStatus({ type: "error", text: "Some approvals failed. Refresh to review." });
      } else {
        setStatus({ type: "success", text: `Approved ${idsToApprove.length} request(s).` });
      }
      await loadRequests(filters);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const pendingCount = requests.filter((item) => item.status === "PENDING").length;
  const selectedPendingCount = requests.filter((item) => item.status === "PENDING" && selectedIds.has(item.id)).length;
  const allPendingSelected = pendingCount > 0 && selectedPendingCount === pendingCount;

  return (
    <div className="stack">
      <PageHeader
        title="Limit requests"
        subtitle="Review overpay and limit increase requests before approving access."
        actions={
          <div className="stack-inline">
            <Button variant="ghost" onClick={() => setModalOpen(true)}>
              Decide with note
            </Button>
            <Button variant="primary" onClick={handleBatchApprove} disabled={!selectedPendingCount}>
              Approve selected ({selectedPendingCount || 0})
            </Button>
          </div>
        }
      />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleSubmit} onReset={handleReset}>
          <SelectField
            label="Status"
            value={filters.status}
            onChange={(event) => setFilters((prev) => ({ ...prev, status: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "PENDING", label: "Pending" },
              { value: "APPROVED", label: "Approved" },
              { value: "REJECTED", label: "Rejected" },
            ]}
          />
          <SelectField
            label="Type"
            value={filters.type}
            onChange={(event) => setFilters((prev) => ({ ...prev, type: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "OVERPAY", label: "Overpay" },
              { value: "INCREASE", label: "Increase" },
            ]}
          />
          <InputField
            label="Search"
            value={filters.q}
            onChange={(event) => setFilters((prev) => ({ ...prev, q: event.target.value }))}
            placeholder="Student name or ID"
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
            <Button variant="ghost" type="button" onClick={() => selectAllPending(true)}>
              Select all pending
            </Button>
            <Button variant="ghost" type="button" onClick={() => selectAllPending(false)}>
              Clear selection
            </Button>
          </div>
        </form>
        {summary && (
          <p className="notice">
            {summary} | Pending: {pendingCount} | Selected: {selectedPendingCount}
          </p>
        )}
        <DataTable
          columns={[
            {
              key: "select",
              label: (
                <input
                  type="checkbox"
                  checked={allPendingSelected}
                  onChange={(event) => selectAllPending(event.target.checked)}
                  aria-label="Select all pending requests"
                />
              ),
              render: (value, row) => (
                <input
                  type="checkbox"
                  checked={selectedIds.has(row.id)}
                  disabled={row.status !== "PENDING"}
                  onChange={(event) => toggleSelection(row.id, event.target.checked)}
                  aria-label={`Select request ${row.id}`}
                />
              ),
            },
            { key: "id", label: "ID" },
            { key: "studentName", label: "Student" },
            { key: "studentId", label: "Student ID" },
            { key: "requestType", label: "Type" },
            { key: "limitType", label: "Limit" },
            { key: "requestedValue", label: "Requested" },
            { key: "paymentAmount", label: "Overpay" },
            { key: "reason", label: "Reason" },
            { key: "status", label: "Status" },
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
                    onClick={() => handleQuickDecision(row.id, "APPROVED")}
                  >
                    Approve
                  </Button>
                  <Button
                    variant="ghost"
                    type="button"
                    disabled={row.status !== "PENDING"}
                    onClick={() => handleQuickDecision(row.id, "REJECTED")}
                  >
                    Reject
                  </Button>
                </div>
              ),
            },
          ]}
          rows={requests}
        />
      </Card>

      <Modal
        title="Approve or reject"
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        footer={
          <Button variant="primary" type="submit" form="decisionForm">
            Save decision
          </Button>
        }
      >
        <form id="decisionForm" onSubmit={handleDecisionSubmit}>
          <InputField
            label="Request ID"
            type="number"
            value={decisionForm.requestId}
            onChange={(event) => setDecisionForm((prev) => ({ ...prev, requestId: event.target.value }))}
          />
          <SelectField
            label="Decision"
            value={decisionForm.decision}
            onChange={(event) => setDecisionForm((prev) => ({ ...prev, decision: event.target.value }))}
            options={[
              { value: "APPROVED", label: "Approve" },
              { value: "REJECTED", label: "Reject" },
            ]}
          />
          <InputField
            label="Admin note"
            value={decisionForm.adminNote}
            onChange={(event) => setDecisionForm((prev) => ({ ...prev, adminNote: event.target.value }))}
            placeholder="Optional notes"
          />
        </form>
      </Modal>
    </div>
  );
}
