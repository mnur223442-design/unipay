import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import PageHeader from "../components/PageHeader";
import { openCsv } from "../services/api";
import { getAuditLogs } from "../services/adminService";

const defaultFilters = {
  q: "",
  page: "1",
  size: "20",
};

export default function AdminAuditPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [logs, setLogs] = useState([]);
  const [summary, setSummary] = useState("");
  const [status, setStatus] = useState(null);

  const loadLogs = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getAuditLogs(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load audit logs.");
      }
      setLogs(data.logs || []);
      setSummary(`Total logs: ${data.total}`);
    } catch (error) {
      setStatus({ type: "error", text: error.message });
    }
  };

  useEffect(() => {
    loadLogs(filters);
  }, []);

  const handleSubmit = (event) => {
    event.preventDefault();
    loadLogs(filters);
  };

  const handleReset = () => {
    setFilters(defaultFilters);
    loadLogs(defaultFilters);
  };

  const handleExport = () => {
    openCsv("/api/admin/audit", filters);
  };

  return (
    <div className="stack">
      <PageHeader
        title="Audit logs"
        subtitle="Review admin actions, security events, and system history."
        actions={
          <Button variant="ghost" onClick={handleExport}>
            Export CSV
          </Button>
        }
      />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleSubmit} onReset={handleReset}>
          <InputField
            label="Search"
            value={filters.q}
            onChange={(event) => setFilters((prev) => ({ ...prev, q: event.target.value }))}
            placeholder="Action, user, details"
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
            { key: "actionType", label: "Action" },
            { key: "actionDetails", label: "Details" },
            { key: "ipAddress", label: "IP" },
            { key: "actorName", label: "Actor" },
            { key: "actorEmail", label: "Email" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={logs}
        />
      </Card>
    </div>
  );
}
