import React, { useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import { registerStudent, verifyCode, resendVerification } from "../services/authService";
import { validateEmail, validatePassword, validateRequired } from "../utils/validation";

const initialForm = {
  fullName: "",
  email: "",
  password: "",
  phone: "",
  address: "",
  studentId: "",
  department: "",
  level: "",
  fatherName: "",
  guardianPhone: "",
};

export default function RegisterStudentPage() {
  const [form, setForm] = useState(initialForm);
  const [errors, setErrors] = useState({});
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(false);
  const [showVerifyModal, setShowVerifyModal] = useState(false);
  const [code, setCode] = useState("");
  const [verifyStatus, setVerifyStatus] = useState(null);
  const [pendingEmail, setPendingEmail] = useState("");

  const handleChange = (event) => {
    setForm((prev) => ({ ...prev, [event.target.name]: event.target.value }));
  };

  const validateForm = () => {
    const nextErrors = {
      fullName: validateRequired("Full name", form.fullName),
      email: validateEmail(form.email),
      password: validatePassword(form.password),
      phone: validateRequired("Phone", form.phone),
      address: validateRequired("Address", form.address),
      studentId: validateRequired("Student ID", form.studentId),
      department: validateRequired("Department", form.department),
      level: validateRequired("Level", form.level),
      fatherName: validateRequired("Father name", form.fatherName),
      guardianPhone: validateRequired("Guardian phone", form.guardianPhone),
    };
    setErrors(nextErrors);
    return Object.values(nextErrors).every((value) => !value);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!validateForm()) {
      setStatus({ type: "error", text: "Please fix the highlighted fields." });
      return;
    }
    setLoading(true);
    setStatus(null);
    try {
      const result = await registerStudent(form);
      if (!result.success) {
        setStatus({ type: "error", text: result.message || "Registration failed." });
        return;
      }
      setPendingEmail(form.email);
      setShowVerifyModal(true);
      setStatus({ type: "success", text: result.message || "Registration created. Enter the 6-digit code sent to your email." });
      setForm(initialForm);
      setErrors({});
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyCode = async (event) => {
    event.preventDefault();
    if (!code.trim()) {
      setVerifyStatus({ type: "error", text: "Enter the 6-digit code." });
      return;
    }
    setVerifyStatus({ type: "info", text: "Verifying..." });
    try {
      const result = await verifyCode({ email: pendingEmail, code: code.trim() });
      setVerifyStatus({ type: result.success ? "success" : "error", text: result.message || "Verification complete." });
      if (result.success) {
        setShowVerifyModal(false);
        setCode("");
      }
    } catch (error) {
      setVerifyStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleResend = async () => {
    if (!pendingEmail) return;
    setVerifyStatus({ type: "info", text: "Sending new code..." });
    try {
      const result = await resendVerification({ email: pendingEmail });
      setVerifyStatus({ type: result.success ? "success" : "error", text: result.message || "Code sent." });
    } catch (error) {
      setVerifyStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="split">
      <Card>
        <span className="badge">Student onboarding</span>
        <h2>Create your student wallet</h2>
        <p className="muted">Email verification and admin approval are required before login.</p>
        <div className="notice">We use your email for transaction alerts and security updates.</div>
      </Card>
      <Card>
        <h3>Student registration</h3>
        <form onSubmit={handleSubmit}>
          <div className="form-grid">
            <InputField label="Full name" name="fullName" value={form.fullName} onChange={handleChange} error={errors.fullName} />
            <InputField label="Email" name="email" type="email" value={form.email} onChange={handleChange} error={errors.email} />
            <InputField label="Password" name="password" type="password" value={form.password} onChange={handleChange} error={errors.password} />
            <InputField label="Phone" name="phone" value={form.phone} onChange={handleChange} error={errors.phone} />
            <InputField label="Address" name="address" value={form.address} onChange={handleChange} error={errors.address} />
            <InputField label="Student ID" name="studentId" value={form.studentId} onChange={handleChange} error={errors.studentId} />
            <InputField label="Department" name="department" value={form.department} onChange={handleChange} error={errors.department} />
            <InputField label="Level" name="level" value={form.level} onChange={handleChange} error={errors.level} />
            <InputField label="Father name" name="fatherName" value={form.fatherName} onChange={handleChange} error={errors.fatherName} />
            <InputField label="Guardian phone" name="guardianPhone" value={form.guardianPhone} onChange={handleChange} error={errors.guardianPhone} />
          </div>
          <Button variant="primary" type="submit" disabled={loading}>
            {loading ? "Creating..." : "Create student account"}
          </Button>
          {status && <Alert type={status.type} message={status.text} />}
        </form>
      </Card>
      {showVerifyModal && (
        <Modal isOpen onClose={() => setShowVerifyModal(false)} title="Enter verification code">
          <p className="muted">We sent a 6-digit code to {pendingEmail}. Enter it below.</p>
          <form onSubmit={handleVerifyCode}>
            <InputField label="Verification code" name="code" value={code} onChange={(e) => setCode(e.target.value)} maxLength={6} />
            <div style={{ display: "flex", gap: "8px" }}>
              <Button variant="primary" type="submit">Verify</Button>
              <Button variant="ghost" type="button" onClick={handleResend}>Resend code</Button>
            </div>
          </form>
          {verifyStatus && <Alert type={verifyStatus.type} message={verifyStatus.text} />}
        </Modal>
      )}
    </div>
  );
}
