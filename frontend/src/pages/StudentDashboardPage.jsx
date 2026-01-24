import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import StatCard from "../components/StatCard";
import { useAuth } from "../components/AuthProvider";
import { getStudentPayments } from "../services/paymentService";
import { getWallet, getWalletTransactions } from "../services/walletService";
import { formatCurrency } from "../utils/format";

export default function StudentDashboardPage() {
  const { session } = useAuth();
  const [wallet, setWallet] = useState(null);
  const [limits, setLimits] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [payments, setPayments] = useState([]);
  const [status, setStatus] = useState({ loading: true, error: "" });

  useEffect(() => {
    let isMounted = true;
    const loadData = async () => {
      setStatus({ loading: true, error: "" });
      try {
        const walletData = await getWallet();
        const txData = await getWalletTransactions(5);
        const paymentData = session.studentId ? await getStudentPayments(session.studentId) : null;

        if (!walletData?.success) {
          throw new Error(walletData?.message || "Unable to load wallet.");
        }

        if (isMounted) {
          setWallet({
            ...walletData.wallet,
            outstandingPayLater: walletData.outstandingPayLater,
          });
          setLimits(walletData.limits || null);
          setTransactions(txData?.transactions || []);
          setPayments(paymentData?.payments || []);
        }
      } catch (error) {
        if (isMounted) {
          setStatus({ loading: false, error: error.message || "Backend not reachable." });
        }
        return;
      }
      if (isMounted) {
        setStatus({ loading: false, error: "" });
      }
    };

    loadData();
    return () => {
      isMounted = false;
    };
  }, [session.studentId]);

  return (
    <div className="stack">
      <PageHeader
        title="Student overview"
        subtitle="Monitor your wallet balance, limits, and recent activity."
      />
      {status.loading ? (
        <LoadingSpinner label="Loading wallet data" />
      ) : status.error ? (
        <Alert type="error" message={status.error} />
      ) : (
        <>
          <section className="grid">
            <StatCard
              label="Wallet balance"
              value={formatCurrency(wallet?.balance)}
              helper={`Updated: ${wallet?.updatedAt || "-"}`}
              to="/student/wallet"
            />
            <StatCard
              label="Pay later outstanding"
              value={formatCurrency(wallet?.outstandingPayLater)}
              helper={`Credit limit: ${formatCurrency(limits?.creditLimit)}`}
              to="/student/payments"
            />
            <StatCard
              label="Daily limit"
              value={formatCurrency(limits?.dailyLimit)}
              helper={`Monthly: ${formatCurrency(limits?.monthlyLimit)}`}
              to="/student/payments"
            />
            <StatCard
              label="Max per transaction"
              value={formatCurrency(limits?.maxPerTransaction)}
              helper={`Emergency override: ${limits?.allowEmergencyOverride ? "Yes" : "No"} | Locked: ${
                limits?.overrideLocked ? "Yes" : "No"
              }`}
              to="/student/payments"
            />
          </section>

          <section className="grid">
            <Card>
              <div className="section-title">
                <h3>Recent payments</h3>
                <div className="stack-inline">
                  <span className="tag">Latest 5</span>
                  <Link className="button ghost" to="/student/payments">
                    View all
                  </Link>
                </div>
              </div>
              <DataTable
                columns={[
                  { key: "id", label: "ID" },
                  { key: "merchantName", label: "Merchant" },
                  { key: "amount", label: "Amount" },
                  { key: "status", label: "Status" },
                  { key: "paymentMethod", label: "Method" },
                  { key: "reference", label: "Reference" },
                ]}
                rows={payments.slice(0, 5)}
              />
            </Card>
            <Card>
              <div className="section-title">
                <h3>Recent top-ups</h3>
                <div className="stack-inline">
                  <span className="tag">Wallet</span>
                  <Link className="button ghost" to="/student/wallet">
                    View all
                  </Link>
                </div>
              </div>
              <DataTable
                columns={[
                  { key: "id", label: "ID" },
                  { key: "provider", label: "Provider" },
                  { key: "amount", label: "Amount" },
                  { key: "status", label: "Status" },
                  { key: "reference", label: "Reference" },
                ]}
                rows={transactions}
              />
            </Card>
          </section>
        </>
      )}
    </div>
  );
}
