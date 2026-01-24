import React, { useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import PageHeader from "../components/PageHeader";
import { useAuth } from "../components/AuthProvider";
import { resendVerification } from "../services/authService";

export default function MerchantProfilePage() {
  const { session } = useAuth();
  const [status, setStatus] = useState(null);

  const handleResend = async () => {
    if (!session.email) {
      setStatus({ type: "error", text: "Email not available for verification." });
      return;
    }
    setStatus({ type: "info", text: "Sending verification email..." });
    try {
      const result = await resendVerification({ email: session.email });
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Verification sent." });
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader title="Profile" subtitle="Manage your merchant profile and verification status." />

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
            <p>
              <strong>Merchant ID:</strong> {session.merchantId || "-"}
            </p>
          </div>
          <Button variant="ghost" onClick={handleResend}>
            Resend verification
          </Button>
          {status && <Alert type={status.type} message={status.text} />}
        </Card>
        <Card>
          <h3>Tips for merchants</h3>
          <ul className="muted">
            <li>Keep your QR visible for faster checkout.</li>
            <li>Verify reference IDs for dispute resolution.</li>
            <li>Track daily sales using the payments table.</li>
          </ul>
        </Card>
      </section>
    </div>
  );
}
