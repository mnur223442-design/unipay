import React, { useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import PageHeader from "../components/PageHeader";
import { getMerchantSummary } from "../services/adminService";

export default function AdminMerchantLookupPage() {
  const [merchantId, setMerchantId] = useState("");
  const [summary, setSummary] = useState(null);
  const [status, setStatus] = useState(null);

  const handleSearch = async (event) => {
    event.preventDefault();
    if (!merchantId.trim()) {
      setStatus({ type: "error", text: "Enter a merchant ID." });
      return;
    }
    setStatus({ type: "info", text: "Loading merchant summary..." });
    try {
      const result = await getMerchantSummary(merchantId.trim());
      if (!result.success) {
        setStatus({ type: "error", text: result.message || "Merchant not found." });
        setSummary(null);
        return;
      }
      setSummary(result);
      setStatus(null);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader title="Merchant lookup" subtitle="Search merchant history and payment activity." />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleSearch}>
          <InputField
            label="Merchant ID"
            value={merchantId}
            onChange={(event) => setMerchantId(event.target.value)}
            placeholder="1"
          />
          <div className="page-actions">
            <Button variant="primary" type="submit">
              Search
            </Button>
          </div>
        </form>
      </Card>

      {summary && (
        <>
          <section className="grid">
            <Card>
              <h3>Merchant profile</h3>
              <div className="result-card">
                <p>
                  <strong>Name:</strong> {summary.merchant.merchantName}
                </p>
                <p>
                  <strong>Type:</strong> {summary.merchant.merchantType}
                </p>
                <p>
                  <strong>Contact:</strong> {summary.merchant.contactName}
                </p>
                <p>
                  <strong>Email:</strong> {summary.merchant.email}
                </p>
                <p>
                  <strong>Phone:</strong> {summary.merchant.phone || "-"}
                </p>
                <p>
                  <strong>Address:</strong> {summary.merchant.address || "-"}
                </p>
              </div>
            </Card>
          </section>

          <Card>
            <h3>Payment history</h3>
            <DataTable
              columns={[
                { key: "id", label: "ID" },
                { key: "studentName", label: "Student" },
                { key: "studentId", label: "Student ID" },
                { key: "amount", label: "Amount" },
                { key: "status", label: "Status" },
                { key: "paymentMethod", label: "Method" },
                { key: "reference", label: "Reference" },
                { key: "createdAt", label: "Created" },
              ]}
              rows={summary.payments || []}
            />
          </Card>
        </>
      )}
    </div>
  );
}
