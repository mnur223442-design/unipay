import React from "react";
import Card from "../components/Card";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";

export default function StudentProfilePage() {
  const { session } = useAuth();

  return (
    <div className="stack">
      <PageHeader title="Profile" subtitle="Manage your student profile and contact details." />

      <section className="grid">
        <Card>
          <h3>Account details</h3>
          <p className="muted">Keep your information consistent for payment alerts.</p>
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
            <p>
              <strong>Student ID:</strong> {session.studentId || "-"}
            </p>
          </div>
        </Card>
        <Card>
          <h3>Quick reminders</h3>
          <ul className="muted">
            <li>Always keep your wallet funded for faster checkout.</li>
            <li>Use pay later sparingly to avoid limit overrides.</li>
            <li>Export wallet transactions for reimbursements.</li>
          </ul>
        </Card>
      </section>
    </div>
  );
}
