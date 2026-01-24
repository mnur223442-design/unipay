import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import QRCode from "qrcode";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import QrCode from "../components/QrCode";
import { useAuth } from "../components/AuthProvider";
import { getMerchantQr } from "../services/merchantService";
import { getMerchantPayments } from "../services/paymentService";

export default function MerchantDashboardPage() {
  const { session } = useAuth();
  const [qrData, setQrData] = useState("");
  const [qrDownloadUrl, setQrDownloadUrl] = useState("");
  const [payments, setPayments] = useState([]);
  const [status, setStatus] = useState({ loading: true, error: "" });

  useEffect(() => {
    let isMounted = true;
    const loadData = async () => {
      setStatus({ loading: true, error: "" });
      try {
        const qrResponse = await getMerchantQr();
        const paymentResponse = session.merchantId ? await getMerchantPayments(session.merchantId) : null;
        if (!paymentResponse?.success) {
          throw new Error(paymentResponse?.message || "Unable to load payments.");
        }
        if (isMounted) {
          const qrText = qrResponse?.success ? qrResponse.qrData : "";
          setQrData(qrText);
          if (qrText) {
            const url = await QRCode.toDataURL(qrText, { width: 180, margin: 1, color: { dark: "#0b1f2a", light: "#ffffff" } });
            setQrDownloadUrl(url);
          } else {
            setQrDownloadUrl("");
          }
          setPayments(paymentResponse?.payments || []);
        }
      } catch (error) {
        if (isMounted) {
          setStatus({ loading: false, error: error.message });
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
  }, [session.merchantId]);

  return (
    <div className="stack">
      <PageHeader
        title="Merchant overview"
        subtitle="Share your QR to accept payments and review recent transactions."
      />

      {status.loading ? (
        <LoadingSpinner label="Loading merchant data" />
      ) : status.error ? (
        <Alert type="error" message={status.error} />
      ) : (
        <section className="grid">
          <Card>
            <h3>Merchant QR</h3>
            <p className="muted">Let students scan this QR to start a payment.</p>
            <QrCode text={qrData} />
            <p className="muted">QR links to your merchant ID only.</p>
            <Button
              variant="ghost"
              type="button"
              onClick={() => {
                if (!qrDownloadUrl) {
                  return;
                }
                const link = document.createElement("a");
                link.href = qrDownloadUrl;
                link.download = "merchant-qr.png";
                document.body.appendChild(link);
                link.click();
                link.remove();
              }}
              disabled={!qrDownloadUrl}
            >
              Download QR
            </Button>
          </Card>
          <Card>
            <div className="section-title">
              <h3>Recent payments</h3>
              <div className="stack-inline">
                <span className="tag">Latest 5</span>
                <Link className="button ghost" to="/merchant/payments">
                  View all
                </Link>
              </div>
            </div>
            <DataTable
              columns={[
                { key: "id", label: "ID" },
                { key: "studentName", label: "Student" },
                { key: "amount", label: "Amount" },
                { key: "status", label: "Status" },
                { key: "paymentMethod", label: "Method" },
                { key: "reference", label: "Reference" },
              ]}
              rows={payments.slice(0, 5)}
            />
          </Card>
        </section>
      )}
    </div>
  );
}
