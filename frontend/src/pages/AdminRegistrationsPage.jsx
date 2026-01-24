import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { decideRegistrationRequest, getRegistrationRequests } from "../services/adminService";

const defaultFilters = {
  status: "PENDING",
  role: "",
  q: "",
  page: "1",
  size: "20",
};

export default function AdminRegistrationsPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [requests, setRequests] = useState([]);
  const [summary, setSummary] = useState("");
  const [status, setStatus] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [decisionForm, setDecisionForm] = useState({ requestId: "", decision: "APPROVED", adminNote: "" });

  const loadRequests = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getRegistrationRequests(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load registration requests.");
      }
      setRequests(data.requests || []);
      setSummary(`Total requests: ${data.total}`);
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
      const result = await decideRegistrationRequest(decisionForm);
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

  const handleQuickDecision = async (requestId, decision) => {
    try {
      const result = await decideRegistrationRequest({ requestId, decision, adminNote: "" });
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Decision saved." });
      if (result.success) {
        await loadRequests(filters);
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="Registration approvals"
        subtitle="Approve or reject new student and merchant accounts after email verification."
        actions={
          <Button variant="ghost" onClick={() => setModalOpen(true)}>
            Decide with note
          </Button>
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
            label="Role"
            value={filters.role}
            onChange={(event) => setFilters((prev) => ({ ...prev, role: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "STUDENT", label: "Student" },
              { value: "MERCHANT", label: "Merchant" },
            ]}
          />
          <InputField
            label="Search"
            value={filters.q}
            onChange={(event) => setFilters((prev) => ({ ...prev, q: event.target.value }))}
            placeholder="Name, email, student ID, merchant"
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
          </div>
        </form>
        {summary && <p className="notice">{summary}</p>}
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "fullName", label: "Name" },
            { key: "email", label: "Email" },
            { key: "role", label: "Role" },
            {
              key: "details",
              label: "Details",
              render: (value, row) =>
                row.role === "STUDENT"
                  ? `${row.studentId || "-"} | ${row.department || "-"} | ${row.level || "-"}`
                  : `${row.merchantName || "-"} | ${row.merchantType || "-"}`,
            },
            { key: "status", label: "Status" },
            { key: "createdAt", label: "Requested" },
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
          <Button variant="primary" type="submit" form="registrationDecisionForm">
            Save decision
          </Button>
        }
      >
        <form id="registrationDecisionForm" onSubmit={handleDecisionSubmit}>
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
