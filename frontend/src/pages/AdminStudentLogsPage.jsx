import React, { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import PageHeader from "../components/PageHeader";
import { openCsv } from "../services/api";
import { getAuditLogs } from "../services/adminService";

export default function AdminStudentLogsPage() {
  const { studentId } = useParams();
  const [filters, setFilters] = useState({ q: studentId || "", page: "1", size: "20" });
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
    const seeded = { q: studentId || "", page: "1", size: "20" };
    setFilters(seeded);
    loadLogs(seeded);
  }, [studentId]);

  const handleSubmit = (event) => {
    event.preventDefault();
    loadLogs(filters);
  };

  const handleReset = () => {
    const reset = { q: studentId || "", page: "1", size: "20" };
    setFilters(reset);
    loadLogs(reset);
  };

  const handleExport = () => {
    openCsv("/api/admin/audit", filters);
  };

  return (
    <div className="stack">
      <PageHeader
        title="Student audit logs"
        subtitle={`Filtered logs for student ID ${studentId}`}
        actions={
          <div className="stack-inline">
            <Link className="button ghost" to="/admin/students">
              Back to lookup
            </Link>
            <Button variant="ghost" onClick={handleExport}>
              Export CSV
            </Button>
          </div>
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
