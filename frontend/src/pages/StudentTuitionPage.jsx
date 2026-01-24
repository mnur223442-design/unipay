import React, { useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import { verifyTuition, payTuition } from "../services/tuitionService";
import { validatePositive, validateRequired } from "../utils/validation";

export default function StudentTuitionPage() {
  const [form, setForm] = useState({ studentId: "", amount: "" });
  const [status, setStatus] = useState(null);
  const [verifyModal, setVerifyModal] = useState({ open: false, student: null });
  const [password, setPassword] = useState("");
  const [paymentStatus, setPaymentStatus] = useState(null);

  const handleVerify = async (event) => {
    event.preventDefault();
    const idError = validateRequired("Student ID", form.studentId);
    const amountError = validatePositive("Amount", form.amount);
    if (idError || amountError) {
      setStatus({ type: "error", text: idError || amountError });
      return;
    }
    setStatus({ type: "info", text: "Verifying student record..." });
    try {
      const result = await verifyTuition({ studentId: form.studentId });
      if (!result.success) {
        setStatus({ type: "error", text: result.message || "Verification failed." });
        return;
      }
      setVerifyModal({ open: true, student: result.student });
      setPassword("");
      setPaymentStatus(null);
      setStatus(null);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handlePay = async () => {
    if (!password.trim()) {
      setPaymentStatus({ type: "error", text: "Enter your password to confirm payment." });
      return;
    }
    setPaymentStatus({ type: "info", text: "Processing payment..." });
    try {
      const result = await payTuition({
        studentId: form.studentId,
        amount: form.amount,
        password,
      });
      if (!result.success) {
        setPaymentStatus({ type: "error", text: result.message || "Payment failed." });
        return;
      }
      setPaymentStatus({
        type: "success",
        text: `Tuition payment recorded. Ref: ${result.reference}`,
      });
      setForm({ studentId: "", amount: "" });
    } catch (error) {
      setPaymentStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="Tuition payment"
        subtitle="Pay tuition fees without limit checks. Verify your details before confirming payment."
      />

      {status && <Alert type={status.type} message={status.text} />}

      <section className="grid">
        <Card>
          <h3>Tuition payment form</h3>
          <form onSubmit={handleVerify}>
            <InputField
              label="Student ID"
              value={form.studentId}
              onChange={(event) => setForm((prev) => ({ ...prev, studentId: event.target.value }))}
              placeholder="STU1001"
            />
            <InputField
              label="Amount"
              type="number"
              min="1"
              step="0.01"
              value={form.amount}
              onChange={(event) => setForm((prev) => ({ ...prev, amount: event.target.value }))}
            />
            <Button variant="primary" type="submit">
              Verify student
            </Button>
          </form>
        </Card>
        <Card>
          <h3>Notes</h3>
          <ul className="muted">
            <li>Tuition payments skip daily and monthly limit checks.</li>
            <li>Wallet balance must be sufficient to complete payment.</li>
            <li>Your password is required for final confirmation.</li>
          </ul>
        </Card>
      </section>

      <Modal
        title="Confirm tuition payment"
        isOpen={verifyModal.open}
        onClose={() => setVerifyModal({ open: false, student: null })}
        footer={
          <Button variant="primary" type="button" onClick={handlePay}>
            Confirm payment
          </Button>
        }
      >
        <p className="muted">Please confirm your details before paying tuition.</p>
        {verifyModal.student && (
          <div className="result-card">
            <p>
              <strong>Name:</strong> {verifyModal.student.fullName}
            </p>
            <p>
              <strong>Student ID:</strong> {verifyModal.student.studentId}
            </p>
            <p>
              <strong>Father name:</strong> {verifyModal.student.fatherName || "-"}
            </p>
            <p>
              <strong>Department:</strong> {verifyModal.student.department}
            </p>
            <p>
              <strong>Level:</strong> {verifyModal.student.level}
            </p>
            <p>
              <strong>Guardian phone:</strong> {verifyModal.student.guardianPhone || "-"}
            </p>
            <p>
              <strong>Amount:</strong> {form.amount}
            </p>
          </div>
        )}
        <InputField
          label="Password"
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          placeholder="Enter your password"
        />
        {paymentStatus && <Alert type={paymentStatus.type} message={paymentStatus.text} />}
      </Modal>
    </div>
  );
}
