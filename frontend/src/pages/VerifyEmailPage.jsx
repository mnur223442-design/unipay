import React, { useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import InputField from "../components/InputField";
import { resendVerification, verifyCode } from "../services/authService";

export default function VerifyEmailPage() {
  const [form, setForm] = useState({ email: "", code: "" });
  const [status, setStatus] = useState(null);
  const [resendStatus, setResendStatus] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleVerify = async (event) => {
    event.preventDefault();
    if (!form.email.trim() || !form.code.trim()) {
      setStatus({ type: "error", text: "Enter both email and 6-digit code." });
      return;
    }
    setLoading(true);
    setStatus(null);
    try {
      const result = await verifyCode({ email: form.email.trim(), code: form.code.trim() });
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Verification complete." });
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    } finally {
      setLoading(false);
    }
  };

  const handleResend = async (event) => {
    event.preventDefault();
    if (!form.email.trim()) {
      setResendStatus({ type: "error", text: "Enter the email used for registration." });
      return;
    }
    setResendStatus({ type: "info", text: "Sending verification code..." });
    try {
      const result = await resendVerification({ email: form.email.trim() });
      setResendStatus({ type: result.success ? "success" : "error", text: result.message || "Code sent." });
    } catch (error) {
      setResendStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="grid">
      <Card>
        <span className="badge">Email verification</span>
        <h2>Enter your 6-digit code</h2>
        <p className="muted">Check your inbox for the UniPay verification code.</p>
        <form onSubmit={handleVerify} style={{ marginTop: "12px" }}>
          <InputField label="Email" name="email" type="email" value={form.email} onChange={handleChange} placeholder="you@campus.edu" />
          <InputField label="Verification code" name="code" value={form.code} onChange={handleChange} placeholder="6-digit code" maxLength={6} />
          <Button variant="primary" type="submit" disabled={loading}>
            {loading ? "Verifying..." : "Verify"}
          </Button>
        </form>
        {status && <Alert type={status.type} message={status.text} />}

        <div className="notice" style={{ marginTop: "16px" }}>
          Didn't get the email? Send a new code below.
        </div>
        <form onSubmit={handleResend} style={{ marginTop: "12px" }}>
          <InputField label="Email" type="email" value={form.email} onChange={handleChange} placeholder="you@campus.edu" />
          <Button variant="ghost" type="submit">Resend code</Button>
        </form>
        {resendStatus && <Alert type={resendStatus.type} message={resendStatus.text} />}
      </Card>
    </div>
  );
}
