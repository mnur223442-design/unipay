import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import PageHeader from "../components/PageHeader";
import { openCsv } from "../services/api";
import { getDailyReport } from "../services/adminService";

const defaultFilters = {
  from: "",
  to: "",
};

export default function AdminReportsPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [report, setReport] = useState([]);
  const [status, setStatus] = useState(null);

  const loadReport = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getDailyReport(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load report.");
      }
      setReport(data.report || []);
    } catch (error) {
      setStatus({ type: "error", text: error.message });
    }
  };

  useEffect(() => {
    loadReport(filters);
  }, []);

  const handleSubmit = (event) => {
    event.preventDefault();
    loadReport(filters);
  };

  const handleReset = () => {
    setFilters(defaultFilters);
    loadReport(defaultFilters);
  };

  const handleExport = () => {
    openCsv("/api/admin/reports/daily", filters);
  };

  return (
    <div className="stack">
      <PageHeader
        title="Daily reports"
        subtitle="Generate daily payment summaries and export CSVs."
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
            label="From"
            type="date"
            value={filters.from}
            onChange={(event) => setFilters((prev) => ({ ...prev, from: event.target.value }))}
          />
          <InputField
            label="To"
            type="date"
            value={filters.to}
            onChange={(event) => setFilters((prev) => ({ ...prev, to: event.target.value }))}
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
        <DataTable
          columns={[
            { key: "day", label: "Date" },
            { key: "paymentCount", label: "Count" },
            { key: "totalAmount", label: "Total" },
            { key: "paidAmount", label: "Paid" },
            { key: "pendingAmount", label: "Pending" },
            { key: "failedAmount", label: "Failed" },
          ]}
          rows={report}
        />
      </Card>
    </div>
  );
}
