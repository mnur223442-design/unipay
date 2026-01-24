import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { useAuth } from "../components/AuthProvider";
import { createLimitRequest, getStudentLimitRequests } from "../services/limitRequestService";
import { createPayment, getStudentPayments, searchPayment } from "../services/paymentService";
import { getMerchants } from "../services/merchantService";
import { downloadReceiptPdf, getStudentReceipts } from "../services/receiptService";
import { validatePositive, validateRequired } from "../utils/validation";

function parseMerchantQr(text) {
  const parts = text.split("|");
  if (parts.length < 3 || parts[0] !== "UNIPAY" || parts[1] !== "MERCHANT") {
    return null;
  }
  const merchantId = Number(parts[2]);
  const merchantName = parts.length > 3 ? parts.slice(3).join("|") : "Merchant";
  if (!Number.isFinite(merchantId)) {
    return null;
  }
  return { merchantId, merchantName };
}

export default function StudentPaymentsPage() {
  const { session } = useAuth();
  const [merchants, setMerchants] = useState([]);
  const [payments, setPayments] = useState([]);
  const [receipts, setReceipts] = useState([]);
  const [limitRequests, setLimitRequests] = useState([]);
  const [status, setStatus] = useState({ loading: true, message: null });
  const [searchResult, setSearchResult] = useState(null);
  const [limitModal, setLimitModal] = useState({ open: false, detail: null, payment: null });
  const [requestReason, setRequestReason] = useState("");
  const [requestStatus, setRequestStatus] = useState(null);
  const [increaseRequest, setIncreaseRequest] = useState({ limitType: "DAILY", requestedValue: "", reason: "" });
  const [paymentForm, setPaymentForm] = useState({
    merchantId: "",
    amount: "",
    paymentMethod: "WALLET",
  });
  const [qrForm, setQrForm] = useState({
    qrData: "",
    amount: "",
    paymentMethod: "WALLET",
  });
  const [searchRef, setSearchRef] = useState("");

  const loadData = async () => {
    setStatus({ loading: true, message: null });
    try {
      const merchantsData = await getMerchants();
      const paymentsData = session.studentId ? await getStudentPayments(session.studentId) : null;
      const receiptsData = session.studentId ? await getStudentReceipts(session.studentId) : null;
      const requestsData = session.studentId ? await getStudentLimitRequests(session.studentId) : null;
      if (!merchantsData?.success) {
        throw new Error(merchantsData?.message || "Unable to load merchants.");
      }
      setMerchants(merchantsData.merchants || []);
      setPayments(paymentsData?.payments || []);
      setReceipts(receiptsData?.receipts || []);
      setLimitRequests(requestsData?.requests || []);
      setStatus({ loading: false, message: null });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: error.message } });
    }
  };

  useEffect(() => {
    let isMounted = true;
    if (isMounted) {
      loadData();
    }
    return () => {
      isMounted = false;
    };
  }, [session.studentId]);

  const openLimitModal = (detail, payment) => {
    setLimitModal({ open: true, detail, payment });
    setRequestReason("");
    setRequestStatus(null);
  };

  const handleLimitRequest = async () => {
    if (!requestReason.trim()) {
      setRequestStatus({ type: "error", text: "Please provide a reason for the request." });
      return;
    }
    if (!limitModal.payment) {
      setRequestStatus({ type: "error", text: "Missing payment details." });
      return;
    }
    setRequestStatus({ type: "info", text: "Submitting request..." });
    try {
      const result = await createLimitRequest(session.studentId, {
        requestType: "OVERPAY",
        limitType: limitModal.detail?.limitType,
        reason: requestReason.trim(),
        paymentAmount: limitModal.payment.amount,
        paymentMethod: limitModal.payment.paymentMethod,
        merchantId: limitModal.payment.merchantId,
      });
      if (!result.success) {
        setRequestStatus({ type: "error", text: result.message || "Request failed." });
        return;
      }
      setRequestStatus({ type: "success", text: result.message || "Request submitted." });
      await loadData();
      setLimitModal({ open: false, detail: null, payment: null });
    } catch (error) {
      setRequestStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handleIncreaseRequest = async (event) => {
    event.preventDefault();
    const valueError = validatePositive("Requested value", increaseRequest.requestedValue);
    const reasonError = validateRequired("Reason", increaseRequest.reason);
    if (valueError || reasonError) {
      setStatus({ loading: false, message: { type: "error", text: valueError || reasonError } });
      return;
    }
    try {
      const result = await createLimitRequest(session.studentId, {
        requestType: "INCREASE",
        limitType: increaseRequest.limitType,
        requestedValue: increaseRequest.requestedValue,
        reason: increaseRequest.reason,
      });
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Request failed." } });
        return;
      }
      setStatus({ loading: false, message: { type: "success", text: result.message || "Request submitted." } });
      setIncreaseRequest({ limitType: "DAILY", requestedValue: "", reason: "" });
      await loadData();
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const handleConfirmOverpay = async () => {
    if (!limitModal.payment) {
      setRequestStatus({ type: "error", text: "Missing payment details." });
      return;
    }
    setRequestStatus({ type: "info", text: "Submitting payment..." });
    try {
      const result = await createPayment({
        ...limitModal.payment,
        studentId: session.studentId,
        confirmOverride: true,
      });
      if (!result.success) {
        setRequestStatus({ type: "error", text: result.message || "Payment failed." });
        return;
      }
      setStatus({
        loading: false,
        message: {
          type: result.warning ? "info" : "success",
          text: result.warning
            ? `Payment created. Ref: ${result.reference}. ${result.warning}`
            : `Payment created. Ref: ${result.reference}`,
        },
      });
      const paymentsData = await getStudentPayments(session.studentId);
      setPayments(paymentsData?.payments || []);
      const receiptsData = await getStudentReceipts(session.studentId);
      setReceipts(receiptsData?.receipts || []);
      setPaymentForm({ ...paymentForm, amount: "" });
      setQrForm({ ...qrForm, qrData: "", amount: "" });
      setLimitModal({ open: false, detail: null, payment: null });
    } catch (error) {
      setRequestStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  const handlePaymentSubmit = async (event) => {
    event.preventDefault();
    const amountError = validatePositive("Amount", paymentForm.amount);
    if (amountError || !paymentForm.merchantId) {
      setStatus({ loading: false, message: { type: "error", text: amountError || "Select a merchant." } });
      return;
    }
    try {
      const result = await createPayment({ ...paymentForm, studentId: session.studentId });
      if (!result.success) {
        if (result.code === "LIMIT_EXCEEDED") {
          openLimitModal(result, {
            ...paymentForm,
            studentId: session.studentId,
            amount: paymentForm.amount,
          });
          return;
        }
        setStatus({ loading: false, message: { type: "error", text: result.message || "Payment failed." } });
        return;
      }
      setStatus({
        loading: false,
        message: {
          type: result.warning ? "info" : "success",
          text: result.warning
            ? `Payment created. Ref: ${result.reference}. ${result.warning}`
            : `Payment created. Ref: ${result.reference}`,
        },
      });
      const paymentsData = await getStudentPayments(session.studentId);
      setPayments(paymentsData?.payments || []);
      setPaymentForm({ ...paymentForm, amount: "" });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const handleQrSubmit = async (event) => {
    event.preventDefault();
    const parsed = parseMerchantQr(qrForm.qrData);
    if (!parsed) {
      setStatus({ loading: false, message: { type: "error", text: "Invalid merchant QR data." } });
      return;
    }
    const amountError = validatePositive("Amount", qrForm.amount);
    if (amountError) {
      setStatus({ loading: false, message: { type: "error", text: amountError } });
      return;
    }
    try {
      const result = await createPayment({
        studentId: session.studentId,
        merchantId: parsed.merchantId,
        amount: qrForm.amount,
        paymentMethod: qrForm.paymentMethod,
      });
      if (!result.success) {
        if (result.code === "LIMIT_EXCEEDED") {
          openLimitModal(result, {
            ...qrForm,
            merchantId: parsed.merchantId,
            amount: qrForm.amount,
          });
          return;
        }
        setStatus({ loading: false, message: { type: "error", text: result.message || "Payment failed." } });
        return;
      }
      setStatus({
        loading: false,
        message: {
          type: result.warning ? "info" : "success",
          text: result.warning
            ? `Payment created. Ref: ${result.reference}. ${result.warning}`
            : `Payment created. Ref: ${result.reference}`,
        },
      });
      const paymentsData = await getStudentPayments(session.studentId);
      setPayments(paymentsData?.payments || []);
      const receiptsData = await getStudentReceipts(session.studentId);
      setReceipts(receiptsData?.receipts || []);
      setQrForm({ ...qrForm, qrData: "", amount: "" });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  const handleSearch = async (event) => {
    event.preventDefault();
    if (!searchRef.trim()) {
      setStatus({ loading: false, message: { type: "error", text: "Enter a transaction reference." } });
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

  const handleReceiptDownload = async (receiptCode) => {
    try {
      const blob = await downloadReceiptPdf(receiptCode);
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `receipt-${receiptCode}.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Unable to download receipt." } });
    }
  };

  const merchantOptions = merchants.map((merchant) => ({
    value: merchant.id,
    label: `${merchant.merchantName} (${merchant.merchantType})`,
  }));

  return (
    <div className="stack">
      <PageHeader
        title="Payments"
        subtitle="Create merchant payments, scan QR codes, and review your transaction history."
      />
      {status.loading ? (
        <LoadingSpinner label="Loading payments" />
      ) : (
        status.message && <Alert type={status.message.type} message={status.message.text} />
      )}

      <section className="grid">
        <Card>
          <h3>Create a payment</h3>
          <form onSubmit={handlePaymentSubmit}>
            <SelectField
              label="Select merchant"
              value={paymentForm.merchantId}
              onChange={(event) => setPaymentForm((prev) => ({ ...prev, merchantId: event.target.value }))}
              options={[{ value: "", label: "Choose a merchant" }, ...merchantOptions]}
            />
            <InputField
              label="Amount"
              type="number"
              min="1"
              step="0.01"
              value={paymentForm.amount}
              onChange={(event) => setPaymentForm((prev) => ({ ...prev, amount: event.target.value }))}
            />
            <SelectField
              label="Payment method"
              value={paymentForm.paymentMethod}
              onChange={(event) => setPaymentForm((prev) => ({ ...prev, paymentMethod: event.target.value }))}
              options={[
                { value: "WALLET", label: "Wallet" },
                { value: "PAY_LATER", label: "Pay later" },
              ]}
            />
            <Button variant="primary" type="submit">
              Create payment
            </Button>
          </form>
        </Card>

        <Card>
          <h3>Pay a receipt</h3>
          <p className="muted">Enter the receipt code or scan a merchant QR to pay.</p>
          <Link className="button ghost" to="/student/receipts/pay">
            Open receipt payment
          </Link>
        </Card>

        <Card>
          <h3>Pay via merchant QR</h3>
          <form onSubmit={handleQrSubmit}>
            <InputField
              label="Merchant QR data"
              value={qrForm.qrData}
              onChange={(event) => setQrForm((prev) => ({ ...prev, qrData: event.target.value }))}
              placeholder="UNIPAY|MERCHANT|ID|NAME"
            />
            <InputField
              label="Amount"
              type="number"
              min="1"
              step="0.01"
              value={qrForm.amount}
              onChange={(event) => setQrForm((prev) => ({ ...prev, amount: event.target.value }))}
            />
            <SelectField
              label="Payment method"
              value={qrForm.paymentMethod}
              onChange={(event) => setQrForm((prev) => ({ ...prev, paymentMethod: event.target.value }))}
              options={[
                { value: "WALLET", label: "Wallet" },
                { value: "PAY_LATER", label: "Pay later" },
              ]}
            />
            <Button variant="secondary" type="submit">
              Create QR payment
            </Button>
          </form>
        </Card>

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
                    <strong>Merchant:</strong> {searchResult.payment.merchantName}
                  </p>
                </div>
              )}
            </Alert>
          )}
        </Card>
      </section>

      <section className="grid">
        <Card>
          <h3>Request a limit increase</h3>
          <p className="muted">Ask the admin to adjust your spending limits.</p>
          <form onSubmit={handleIncreaseRequest}>
            <SelectField
              label="Limit type"
              value={increaseRequest.limitType}
              onChange={(event) => setIncreaseRequest((prev) => ({ ...prev, limitType: event.target.value }))}
              options={[
                { value: "DAILY", label: "Daily limit" },
                { value: "MONTHLY", label: "Monthly limit" },
                { value: "CREDIT", label: "Pay later credit" },
              ]}
            />
            <InputField
              label="Requested value"
              type="number"
              min="1"
              step="0.01"
              value={increaseRequest.requestedValue}
              onChange={(event) => setIncreaseRequest((prev) => ({ ...prev, requestedValue: event.target.value }))}
            />
            <InputField
              label="Reason"
              value={increaseRequest.reason}
              onChange={(event) => setIncreaseRequest((prev) => ({ ...prev, reason: event.target.value }))}
            />
            <Button variant="primary" type="submit">
              Submit request
            </Button>
          </form>
        </Card>
        <Card>
          <h3>Limit requests</h3>
          <DataTable
            columns={[
              { key: "id", label: "ID" },
              { key: "requestType", label: "Type" },
              { key: "limitType", label: "Limit" },
              { key: "requestedValue", label: "Requested" },
              { key: "paymentAmount", label: "Overpay" },
              { key: "status", label: "Status" },
              { key: "adminNote", label: "Admin note" },
              { key: "createdAt", label: "Created" },
            ]}
            rows={limitRequests}
          />
        </Card>
      </section>

      <Card>
        <div className="section-title">
          <h3>Payment history</h3>
          <span className="tag">All transactions</span>
        </div>
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "merchantName", label: "Merchant" },
            { key: "amount", label: "Amount" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "limitOverride", label: "Override" },
            { key: "overrideReason", label: "Reason" },
            { key: "reference", label: "Reference" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={payments}
        />
      </Card>

      <Card>
        <div className="section-title">
          <h3>Receipts</h3>
          <span className="tag">Merchant receipts</span>
        </div>
        <DataTable
          columns={[
            { key: "receiptCode", label: "Receipt" },
            { key: "merchantName", label: "Merchant" },
            { key: "totalAmount", label: "Total" },
            { key: "status", label: "Status" },
            { key: "paymentMethod", label: "Method" },
            { key: "paymentReference", label: "Reference" },
            { key: "createdAt", label: "Created" },
            {
              key: "download",
              label: "Download",
              render: (value, row) => (
                <Button
                  variant="ghost"
                  type="button"
                  disabled={row.status !== "PAID"}
                  onClick={() => handleReceiptDownload(row.receiptCode)}
                >
                  PDF
                </Button>
              ),
            },
          ]}
          rows={receipts}
        />
      </Card>

      <Modal
        title="Limit exceeded"
        isOpen={limitModal.open}
        onClose={() => setLimitModal({ open: false, detail: null, payment: null })}
        footer={
          limitModal.detail?.reasonCode === "CONFIRM_REQUIRED" ? (
            <Button variant="primary" type="button" onClick={handleConfirmOverpay}>
              Confirm overpay
            </Button>
          ) : limitModal.detail?.limitType === "DAILY" || limitModal.detail?.limitType === "MONTHLY" ? (
            <Button variant="primary" type="button" onClick={handleLimitRequest}>
              Send request
            </Button>
          ) : null
        }
      >
        <p className="muted">
          {limitModal.detail?.message ||
            "This payment exceeds your current limits. Submit a request so the admin can review it."}
        </p>
        {limitModal.detail?.reasonCode === "CONFIRM_REQUIRED" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            You already have admin approval to overpay. Confirming this payment will lock future overpays until the
            admin approves again.
          </div>
        )}
        {limitModal.detail?.limitType === "PER_TXN" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Per-transaction limits cannot be exceeded. Reduce the amount or ask the admin to update the global limit.
          </div>
        )}
        {limitModal.detail?.limitType === "CREDIT" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Pay later limit reached. Submit a limit increase request to continue.
          </div>
        )}
        {limitModal.detail?.reasonCode === "OVERRIDE_LOCKED" && (
          <div className="notice" style={{ marginTop: "12px" }}>
            Your previous overpay was used. Admin approval is required before another overpay is allowed.
          </div>
        )}
        {(limitModal.detail?.limitType === "DAILY" || limitModal.detail?.limitType === "MONTHLY") &&
          limitModal.detail?.reasonCode !== "CONFIRM_REQUIRED" && (
            <>
              <div className="notice" style={{ marginTop: "12px" }}>
                Overpay requests require admin approval. You can continue normal payments within your limits.
              </div>
              <InputField
                label="Reason for overpay"
                value={requestReason}
                onChange={(event) => setRequestReason(event.target.value)}
                placeholder="Explain why you need to exceed the limit"
              />
            </>
          )}
        {requestStatus && <Alert type={requestStatus.type} message={requestStatus.text} />}
      </Modal>
    </div>
  );
}
