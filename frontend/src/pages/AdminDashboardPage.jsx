import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import StatCard from "../components/StatCard";
import { getAuditLogs, getDailyReport, getPayments, getUsers } from "../services/adminService";

export default function AdminDashboardPage() {
  const [summary, setSummary] = useState({ users: 0, payments: 0, audits: 0 });
  const [report, setReport] = useState([]);
  const [status, setStatus] = useState({ loading: true, error: "" });

  useEffect(() => {
    let isMounted = true;
    const loadData = async () => {
      setStatus({ loading: true, error: "" });
      try {
        const [usersData, paymentsData, auditData, reportData] = await Promise.all([
          getUsers({ page: 1, size: 1 }),
          getPayments({ page: 1, size: 1 }),
          getAuditLogs({ page: 1, size: 1 }),
          getDailyReport({}),
        ]);
        if (isMounted) {
          setSummary({
            users: usersData?.total || 0,
            payments: paymentsData?.total || 0,
            audits: auditData?.total || 0,
          });
          setReport(reportData?.report || []);
        }
      } catch (error) {
        if (isMounted) {
          setStatus({ loading: false, error: "Unable to load admin data." });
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
  }, []);

  return (
    <div className="stack">
      <PageHeader title="Admin overview" subtitle="Monitor users, payments, and compliance across UniPay." />

      {status.loading ? (
        <LoadingSpinner label="Loading admin summary" />
      ) : status.error ? (
        <Alert type="error" message={status.error} />
      ) : (
        <>
          <section className="grid">
            <StatCard label="Total users" value={summary.users} helper="Active and inactive users" to="/admin/users" />
            <StatCard label="Total payments" value={summary.payments} helper="All transactions" to="/admin/payments" />
            <StatCard label="Audit logs" value={summary.audits} helper="System activity" to="/admin/audit" />
          </section>

          <section className="grid">
            <Card>
              <h3>Quick actions</h3>
              <p className="muted">Jump straight to core admin tasks.</p>
              <div className="page-actions">
                <Link to="/admin/users">
                  <Button variant="primary">Manage users</Button>
                </Link>
                <Link to="/admin/registrations">
                  <Button variant="ghost">Approve registrations</Button>
                </Link>
                <Link to="/admin/requests">
                  <Button variant="ghost">Review requests</Button>
                </Link>
                <Link to="/admin/students">
                  <Button variant="ghost">Student lookup</Button>
                </Link>
                <Link to="/admin/payments">
                  <Button variant="ghost">Review payments</Button>
                </Link>
              </div>
            </Card>
            <Card>
              <h3>Daily report snapshot</h3>
              <DataTable
                columns={[
                  { key: "day", label: "Date" },
                  { key: "paymentCount", label: "Count" },
                  { key: "totalAmount", label: "Total" },
                  { key: "paidAmount", label: "Paid" },
                ]}
                rows={report.slice(0, 5)}
              />
            </Card>
          </section>
        </>
      )}
    </div>
  );
}
