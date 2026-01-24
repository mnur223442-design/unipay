import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import LoadingSpinner from "../components/LoadingSpinner";
import PageHeader from "../components/PageHeader";
import QrCode from "../components/QrCode";
import QRCode from "qrcode";
import { openCsv } from "../services/api";
import { addFunds, getWallet, getWalletQr, getWalletTransactions } from "../services/walletService";
import { formatCurrency } from "../utils/format";
import { validatePositive } from "../utils/validation";
import bkash from "../assets/bkash.svg";
import nagad from "../assets/nagad.svg";
import rocket from "../assets/rocket.svg";
import upay from "../assets/upay.svg";

const PROVIDERS = [
  { id: "BKASH", label: "bKash", icon: bkash },
  { id: "NAGAD", label: "Nagad", icon: nagad },
  { id: "ROCKET", label: "Rocket", icon: rocket },
  { id: "UPAY", label: "Upay", icon: upay },
];

export default function StudentWalletPage() {
  const [wallet, setWallet] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [walletQr, setWalletQr] = useState("");
  const [walletQrDownloadUrl, setWalletQrDownloadUrl] = useState("");
  const [provider, setProvider] = useState(PROVIDERS[0].id);
  const [amount, setAmount] = useState("");
  const [status, setStatus] = useState({ loading: true, message: null });

  const loadWallet = async (showLoading = true) => {
    if (showLoading) {
      setStatus({ loading: true, message: null });
    }
    try {
      const walletData = await getWallet();
      const txData = await getWalletTransactions(10);
      const qrData = await getWalletQr();
      if (!walletData.success) {
        throw new Error(walletData.message || "Unable to load wallet.");
      }
      setWallet({
        ...walletData.wallet,
        outstandingPayLater: walletData.outstandingPayLater,
        limits: walletData.limits,
      });
      setTransactions(txData?.transactions || []);
      const qrText = qrData?.success ? qrData.qrData : "";
      setWalletQr(qrText);
      if (qrText) {
        const url = await QRCode.toDataURL(qrText, { width: 180, margin: 1, color: { dark: "#0b1f2a", light: "#ffffff" } });
        setWalletQrDownloadUrl(url);
      } else {
        setWalletQrDownloadUrl("");
      }
      setStatus((prev) => ({ loading: false, message: prev?.message || null }));
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: error.message } });
    }
  };

  useEffect(() => {
    loadWallet();
  }, []);

  const handleSubmit = async (event) => {
    event.preventDefault();
    const error = validatePositive("Amount", amount);
    if (error) {
      setStatus({ loading: false, message: { type: "error", text: error } });
      return;
    }
    try {
      const result = await addFunds({ provider, amount });
      if (!result.success) {
        setStatus({ loading: false, message: { type: "error", text: result.message || "Top-up failed." } });
        return;
      }
      setStatus({ loading: false, message: { type: "success", text: `Wallet funded. Ref: ${result.reference}` } });
      setAmount("");
      await loadWallet(false);
      setStatus({ loading: false, message: { type: "success", text: `Wallet funded. Ref: ${result.reference}` } });
    } catch (error) {
      setStatus({ loading: false, message: { type: "error", text: "Backend not reachable. Start the server." } });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="Wallet management"
        subtitle="Fund your UniPay wallet and review wallet activity."
        actions={
          <Button variant="ghost" onClick={() => openCsv("/api/wallet/transactions", { limit: 50 })}>
            Export CSV
          </Button>
        }
      />

      {status.loading ? (
        <LoadingSpinner label="Loading wallet" />
      ) : (
        status.message && <Alert type={status.message.type} message={status.message.text} />
      )}

      <section className="grid">
        <Card>
          <h3>Wallet summary</h3>
          <div className="grid">
            <div>
              <p className="muted">Balance</p>
              <h2>{formatCurrency(wallet?.balance)}</h2>
            </div>
            <div>
              <p className="muted">Outstanding pay later</p>
              <h2>{formatCurrency(wallet?.outstandingPayLater)}</h2>
            </div>
            <div>
              <p className="muted">Daily limit</p>
              <h2>{formatCurrency(wallet?.limits?.dailyLimit)}</h2>
            </div>
            <div>
              <p className="muted">Monthly limit</p>
              <h2>{formatCurrency(wallet?.limits?.monthlyLimit)}</h2>
            </div>
          </div>
        </Card>
        <Card>
          <h3>Student QR</h3>
          <p className="muted">Use this for quick merchant payments when needed.</p>
          <QrCode text={walletQr} />
          <Button
            variant="ghost"
            type="button"
            onClick={() => {
              if (!walletQrDownloadUrl) {
                return;
              }
              const link = document.createElement("a");
              link.href = walletQrDownloadUrl;
              link.download = "student-wallet-qr.png";
              document.body.appendChild(link);
              link.click();
              link.remove();
            }}
            disabled={!walletQrDownloadUrl}
          >
            Download QR
          </Button>
        </Card>
        <Card>
          <h3>Add money</h3>
          <p className="muted">Select a provider and enter the amount.</p>
          <div className="provider-grid">
            {PROVIDERS.map((item) => (
              <button
                key={item.id}
                type="button"
                className={`provider-card ${provider === item.id ? "active" : ""}`}
                onClick={() => setProvider(item.id)}
              >
                <img src={item.icon} alt={item.label} />
                <span>{item.label}</span>
              </button>
            ))}
          </div>
          <form onSubmit={handleSubmit}>
            <InputField
              label="Amount (BDT)"
              type="number"
              min="1"
              step="0.01"
              value={amount}
              onChange={(event) => setAmount(event.target.value)}
            />
            <Button variant="primary" type="submit">
              Add money
            </Button>
          </form>
        </Card>
      </section>

      <Card>
        <div className="section-title">
          <h3>Wallet transactions</h3>
          <span className="tag">Latest activity</span>
        </div>
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "provider", label: "Provider" },
            { key: "amount", label: "Amount" },
            { key: "status", label: "Status" },
            { key: "reference", label: "Reference" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={transactions}
        />
      </Card>
    </div>
  );
}
