import React from "react";
import Card from "../components/Card";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";

export default function AdminProfilePage() {
  const { session } = useAuth();

  return (
    <div className="stack">
      <PageHeader title="Admin profile" subtitle="Quick reference for your administrator account." />

      <section className="grid">
        <Card>
          <h3>Account details</h3>
          <div className="result-card">
            <p>
              <strong>Name:</strong> {session.fullName || "-"}
            </p>
            <p>
              <strong>Email:</strong> {session.email || "-"}
            </p>
            <p>
              <strong>Role:</strong> {session.role || "-"}
            </p>
          </div>
        </Card>
        <Card>
          <h3>Admin checklist</h3>
          <ul className="muted">
            <li>Review daily reports before end-of-day close.</li>
            <li>Audit override payments for compliance.</li>
            <li>Deactivate accounts that violate policy.</li>
          </ul>
        </Card>
      </section>
    </div>
  );
}
