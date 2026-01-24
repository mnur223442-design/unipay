import React, { useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { getStudentSummary, updateStudentLimits } from "../services/adminService";

const limitFormDefaults = {
  studentId: "",
  dailyLimit: "",
  maxPerTransaction: "",
  monthlyLimit: "",
  creditLimit: "",
  allowEmergencyOverride: "0",
};

export default function AdminStudentLookupPage() {
  const [studentId, setStudentId] = useState("");
  const [summary, setSummary] = useState(null);
  const [status, setStatus] = useState(null);
  const [limitForm, setLimitForm] = useState(limitFormDefaults);
  const [activeModal, setActiveModal] = useState("");

  const handleSearch = async (event) => {
    event.preventDefault();
    if (!studentId.trim()) {
      setStatus({ type: "error", text: "Enter a student ID." });
      return;
    }
    setStatus({ type: "info", text: "Loading student summary..." });
    try {
      const result = await getStudentSummary(studentId.trim());
      if (!result.success) {
        setStatus({ type: "error", text: result.message || "Student not found." });
        setSummary(null);
        return;
      }
      setSummary(result);
      setLimitForm({
        studentId: String(result.student.id),
        dailyLimit: result.limits?.dailyLimit ?? "",
        maxPerTransaction: result.limits?.maxPerTransaction ?? "",
        monthlyLimit: result.limits?.monthlyLimit ?? "",
        creditLimit: result.limits?.creditLimit ?? "",
        allowEmergencyOverride: result.limits?.allowEmergencyOverride ? "1" : "0",
      });
      setStatus(null);
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleLimitUpdate = async (event) => {
    event.preventDefault();
    setStatus(null);
    try {
      const result = await updateStudentLimits(limitForm);
      setStatus({ type: result.success ? "success" : "error", text: result.message || "Limits updated." });
      if (result.success && summary?.student?.studentId) {
        const refreshed = await getStudentSummary(summary.student.studentId);
        if (refreshed.success) {
          setSummary(refreshed);
          setLimitForm({
            studentId: String(refreshed.student.id),
            dailyLimit: refreshed.limits?.dailyLimit ?? "",
            maxPerTransaction: refreshed.limits?.maxPerTransaction ?? "",
            monthlyLimit: refreshed.limits?.monthlyLimit ?? "",
            creditLimit: refreshed.limits?.creditLimit ?? "",
            allowEmergencyOverride: refreshed.limits?.allowEmergencyOverride ? "1" : "0",
          });
        }
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const payments = summary?.payments || [];
  const tuitionPayments = summary?.tuitionPayments || [];
  const limitRequests = summary?.limitRequests || [];

  const latestPayments = payments.slice(0, 5);
  const latestTuitionPayments = tuitionPayments.slice(0, 5);
  const latestRequests = limitRequests.slice(0, 5);

  return (
    <div className="stack">
      <PageHeader
        title="Student lookup"
        subtitle="Search by student ID to review status, limits, balances, and recent activity."
      />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleSearch}>
          <InputField
            label="Student ID"
            value={studentId}
            onChange={(event) => setStudentId(event.target.value)}
            placeholder="STU1001"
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
              <div className="section-title">
                <h3>Student profile</h3>
                <Link className="button ghost" to={`/admin/students/${summary.student.studentId}/logs`}>
                  View logs
                </Link>
              </div>
              <div className="result-card">
                <p>
                  <strong>Name:</strong> {summary.student.fullName}
                </p>
                <p>
                  <strong>Student ID:</strong> {summary.student.studentId}
                </p>
                <p>
                  <strong>Email:</strong> {summary.student.email}
                </p>
                <p>
                  <strong>Department:</strong> {summary.student.department}
                </p>
                <p>
                  <strong>Level:</strong> {summary.student.level}
                </p>
                <p>
                  <strong>Active:</strong> {summary.student.isActive ? "Yes" : "No"}
                </p>
                <p>
                  <strong>Email verified:</strong> {summary.student.emailVerified ? "Yes" : "No"}
                </p>
              </div>
            </Card>
            <Card>
              <h3>Wallet & limits</h3>
              <div className="result-card">
                <p>
                  <strong>Balance:</strong> {summary.wallet?.currency || "BDT"} {summary.wallet?.balance || 0}
                </p>
                <p>
                  <strong>Updated:</strong> {summary.wallet?.updatedAt || "-"}
                </p>
              </div>
              <h3 style={{ marginTop: "16px" }}>Current limits</h3>
              <div className="result-card">
                <p>
                  <strong>Daily:</strong> {summary.limits?.dailyLimit}
                </p>
                <p>
                  <strong>Monthly:</strong> {summary.limits?.monthlyLimit}
                </p>
                <p>
                  <strong>Per transaction:</strong> {summary.limits?.maxPerTransaction}
                </p>
                <p>
                  <strong>Credit:</strong> {summary.limits?.creditLimit}
                </p>
                <p>
                  <strong>Override enabled:</strong> {summary.limits?.allowEmergencyOverride ? "Yes" : "No"}
                </p>
                <p>
                  <strong>Override locked:</strong> {summary.limits?.overrideLocked ? "Yes" : "No"}
                </p>
              </div>
            </Card>
            <Card>
              <h3>Update limits</h3>
              <form onSubmit={handleLimitUpdate}>
                <InputField label="Student record ID" value={limitForm.studentId} readOnly />
                <InputField
                  label="Daily limit (BDT)"
                  type="number"
                  value={limitForm.dailyLimit}
                  onChange={(event) => setLimitForm((prev) => ({ ...prev, dailyLimit: event.target.value }))}
                />
                <InputField
                  label="Max per transaction (BDT)"
                  type="number"
                  value={limitForm.maxPerTransaction}
                  onChange={(event) => setLimitForm((prev) => ({ ...prev, maxPerTransaction: event.target.value }))}
                  hint="Updating this applies to all students."
                />
                <InputField
                  label="Monthly limit (BDT)"
                  type="number"
                  value={limitForm.monthlyLimit}
                  onChange={(event) => setLimitForm((prev) => ({ ...prev, monthlyLimit: event.target.value }))}
                />
                <InputField
                  label="Credit limit (BDT)"
                  type="number"
                  value={limitForm.creditLimit}
                  onChange={(event) => setLimitForm((prev) => ({ ...prev, creditLimit: event.target.value }))}
                />
                <SelectField
                  label="Emergency override allowed?"
                  value={limitForm.allowEmergencyOverride}
                  onChange={(event) => setLimitForm((prev) => ({ ...prev, allowEmergencyOverride: event.target.value }))}
                  options={[
                    { value: "0", label: "No" },
                    { value: "1", label: "Yes" },
                  ]}
                />
                <Button variant="primary" type="submit">
                  Update limits
                </Button>
              </form>
            </Card>
          </section>

          <Card>
            <div className="section-title">
              <h3>Merchant payments</h3>
              <div className="stack-inline">
                <span className="tag">Total: {payments.length}</span>
                <Button variant="ghost" type="button" onClick={() => setActiveModal("payments")}>
                  View all
                </Button>
              </div>
            </div>
            <DataTable
              columns={[
                { key: "merchantName", label: "Merchant" },
                { key: "amount", label: "Amount" },
                { key: "status", label: "Status" },
                { key: "paymentMethod", label: "Method" },
                { key: "createdAt", label: "Created" },
              ]}
              rows={latestPayments}
            />
          </Card>

          <Card>
            <div className="section-title">
              <h3>Tuition payments</h3>
              <div className="stack-inline">
                <span className="tag">Total: {tuitionPayments.length}</span>
                <Button variant="ghost" type="button" onClick={() => setActiveModal("tuition")}>
                  View all
                </Button>
              </div>
            </div>
            <DataTable
              columns={[
                { key: "amount", label: "Amount" },
                { key: "status", label: "Status" },
                { key: "paymentMethod", label: "Method" },
                { key: "createdAt", label: "Created" },
              ]}
              rows={latestTuitionPayments}
            />
          </Card>

          <Card>
            <div className="section-title">
              <h3>Limit requests</h3>
              <div className="stack-inline">
                <span className="tag">Total: {limitRequests.length}</span>
                <Button variant="ghost" type="button" onClick={() => setActiveModal("requests")}>
                  View all
                </Button>
              </div>
            </div>
            <DataTable
              columns={[
                { key: "requestType", label: "Type" },
                { key: "limitType", label: "Limit" },
                { key: "requestedValue", label: "Requested" },
                { key: "paymentAmount", label: "Overpay" },
                { key: "status", label: "Status" },
                { key: "createdAt", label: "Created" },
              ]}
              rows={latestRequests}
            />
          </Card>
        </>
      )}

      <Modal
        title="All merchant payments"
        isOpen={activeModal === "payments"}
        onClose={() => setActiveModal("")}
      >
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "merchantName", label: "Merchant" },
            { key: "amount", label: "Amount" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "reference", label: "Reference" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={payments}
        />
      </Modal>
      <Modal
        title="All tuition payments"
        isOpen={activeModal === "tuition"}
        onClose={() => setActiveModal("")}
      >
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "amount", label: "Amount" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "reference", label: "Reference" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={tuitionPayments}
        />
      </Modal>
      <Modal
        title="All limit requests"
        isOpen={activeModal === "requests"}
        onClose={() => setActiveModal("")}
      >
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "requestType", label: "Type" },
            { key: "limitType", label: "Limit" },
            { key: "requestedValue", label: "Requested" },
            { key: "paymentAmount", label: "Overpay" },
            { key: "reason", label: "Reason" },
            { key: "status", label: "Status" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={limitRequests}
        />
      </Modal>
    </div>
  );
}
