import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";
import { getMerchantPayments, searchPayment } from "../services/paymentService";

export default function MerchantPaymentsPage() {
  const { session } = useAuth();
  const [payments, setPayments] = useState([]);
  const [searchRef, setSearchRef] = useState("");
  const [searchResult, setSearchResult] = useState(null);
  const [status, setStatus] = useState({ loading: true, error: "" });

  useEffect(() => {
    let isMounted = true;
    const loadPayments = async () => {
      setStatus({ loading: true, error: "" });
      try {
        const response = session.merchantId ? await getMerchantPayments(session.merchantId) : null;
        if (!response?.success) {
          throw new Error(response?.message || "Unable to load payments.");
        }
        if (isMounted) {
          setPayments(response.payments || []);
        }
      } catch (error) {
        if (isMounted) {
          setStatus({ loading: false, error: error.message });
        }
        return;
      }
      if (isMounted) {
        setStatus({ loading: false, error: "" });
      }
    };

    loadPayments();
    return () => {
      isMounted = false;
    };
  }, [session.merchantId]);

  const handleSearch = async (event) => {
    event.preventDefault();
    if (!searchRef.trim()) {
      setSearchResult({ type: "error", text: "Enter a transaction reference." });
      return;
    }
    try {
      const result = await searchPayment(searchRef.trim());
      if (!result.success) {
        setSearchResult({ type: "error", text: result.message || "Transaction not found." });
        return;
      }
      setSearchResult({ type: "success", text: "Transaction found.", payment: result.payment });
    } catch (error) {
      setSearchResult({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="Merchant payments"
        subtitle="Track every incoming payment and verify transaction references."
      />

      {status.loading ? (
        <LoadingSpinner label="Loading payments" />
      ) : status.error ? (
        <Alert type="error" message={status.error} />
      ) : null}

      <section className="grid">
        <Card>
          <h3>Find a transaction</h3>
          <form onSubmit={handleSearch}>
            <InputField
              label="Transaction ID"
              value={searchRef}
              onChange={(event) => setSearchRef(event.target.value)}
              placeholder="UPY-XXXX"
            />
            <Button variant="ghost" type="submit">
              Search
            </Button>
          </form>
          {searchResult && (
            <Alert type={searchResult.type} message={searchResult.text}>
              {searchResult.payment && (
                <div className="result-card">
                  <p>
                    <strong>Reference:</strong> {searchResult.payment.reference}
                  </p>
                  <p>
                    <strong>Status:</strong> {searchResult.payment.status}
                  </p>
                  <p>
                    <strong>Amount:</strong> {searchResult.payment.amount}
                  </p>
                  <p>
                    <strong>Student:</strong> {searchResult.payment.studentName}
                  </p>
                </div>
              )}
            </Alert>
          )}
        </Card>
        <Card>
          <h3>Incoming payments</h3>
          <DataTable
            columns={[
              { key: "id", label: "ID" },
              { key: "studentName", label: "Student" },
              { key: "studentId", label: "Student ID" },
              { key: "amount", label: "Amount" },
              { key: "status", label: "Status" },
              { key: "paymentMethod", label: "Method" },
              { key: "purpose", label: "Purpose" },
              { key: "reference", label: "Reference" },
              { key: "createdAt", label: "Created" },
            ]}
            rows={payments}
          />
        </Card>
      </section>
    </div>
  );
}
