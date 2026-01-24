import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import { apiGet } from "../services/api";

export default function LandingPage() {
  const [status, setStatus] = useState({ loading: true, ok: false, message: "" });

  useEffect(() => {
    let isMounted = true;
    apiGet("/api/health")
      .then((result) => {
        if (!isMounted) {
          return;
        }
        setStatus({
          loading: false,
          ok: Boolean(result?.success),
          message: result?.message || "Backend reachable",
        });
      })
      .catch(() => {
        if (!isMounted) {
          return;
        }
        setStatus({ loading: false, ok: false, message: "Backend not reachable" });
      });
    return () => {
      isMounted = false;
    };
  }, []);

  return (
    <div className="public-grid" id="top">
      <section className="hero">
        <div>
          <span className="badge">Campus payments made seamless</span>
          <h1>UniPay powers tuition, wallet, and merchant payments in one place.</h1>
          <p className="muted">
            Secure digital wallet for students, merchant QR payments, and admin controls with real-time tracking.
          </p>
          <div className="page-actions">
            <Link to="/login">
              <Button variant="primary">Log in</Button>
            </Link>
            <Link to="/register">
              <Button variant="ghost">Sign up</Button>
            </Link>
          </div>
        </div>
        <Card>
          <h3>Live system status</h3>
          <p className="muted">Connects to the Java REST backend.</p>
          {status.loading ? (
            <Alert type="info" title="Checking" message="Contacting the server..." />
          ) : status.ok ? (
            <Alert type="success" title="Online" message={status.message} />
          ) : (
            <Alert type="error" title="Offline" message={status.message} />
          )}
        </Card>
      </section>

      <section id="features" className="grid section">
        <Card>
          <span className="tag">Students</span>
          <h3>Wallet + Pay later</h3>
          <p className="muted">Top up, pay merchants instantly, or split expenses with pay-later credit.</p>
          <Link to="/register/student">
            <Button variant="secondary">Register as student</Button>
          </Link>
        </Card>
        <Card>
          <span className="tag">Merchants</span>
          <h3>QR-powered checkout</h3>
          <p className="muted">Generate merchant QR codes and track campus transactions in real time.</p>
          <Link to="/register/merchant">
            <Button variant="secondary">Register as merchant</Button>
          </Link>
        </Card>
        <Card>
          <span className="tag">Admins</span>
          <h3>Risk & compliance</h3>
          <p className="muted">Audit activity, enforce limits, and manage payment status centrally.</p>
          <Link to="/login">
            <Button variant="ghost">Admin login</Button>
          </Link>
        </Card>
      </section>

      <section id="security" className="grid section">
        <Card>
          <h3>Security assurance</h3>
          <p className="muted">
            Multi-layer protection ensures wallets, payments, and admin workflows stay compliant and safe.
          </p>
          <ul className="muted">
            <li>Verified email onboarding with expiring tokens.</li>
            <li>Session-based authentication with role separation.</li>
            <li>Daily, monthly, and per-transaction controls.</li>
            <li>Audit trails for every critical action.</li>
          </ul>
        </Card>
        <Card>
          <h3>Built for campus scale</h3>
          <p className="muted">
            Professional OOP backend with MySQL and JDBC keeps performance predictable as usage grows.
          </p>
          <ul className="muted">
            <li>Fast API responses with structured services.</li>
            <li>Clean separation of controller/service/DAO.</li>
            <li>Automated schema initialization and seed data.</li>
          </ul>
        </Card>
        <Card>
          <h3>Support that stays ahead</h3>
          <p className="muted">Guided workflows and clear feedback reduce user frustration.</p>
          <ul className="muted">
            <li>Responsive layouts across mobile and desktop.</li>
            <li>Consistent form validation and error handling.</li>
            <li>Friendly retry messaging for network issues.</li>
          </ul>
        </Card>
      </section>

      <section id="about" className="split section">
        <Card>
          <span className="badge">About UniPay</span>
          <h2>Designed for modern campus finance.</h2>
          <p className="muted">
            UniPay streamlines student payments, merchant collections, and administration reporting with a unified
            digital wallet. Built by a campus-focused engineering team that values clarity, compliance, and speed.
          </p>
        </Card>
        <Card>
          <h3>What you get</h3>
          <ul className="muted">
            <li>Centralized dashboards for students, merchants, and admins.</li>
            <li>QR-enabled checkout for fast campus transactions.</li>
            <li>Transparent reporting with daily summaries and audit trails.</li>
          </ul>
        </Card>
      </section>

      <section id="guide" className="grid section">
        <Card>
          <h3>User guide</h3>
          <ol className="muted" style={{ paddingLeft: "18px", margin: 0 }}>
            <li>Register and verify your email address.</li>
            <li>Log in to access your dashboard and wallet.</li>
            <li>Fund your wallet or pay merchants via QR.</li>
            <li>Track payments, receipts, and limits in real time.</li>
          </ol>
        </Card>
        <Card>
          <h3>Need help?</h3>
          <p className="muted">
            Use the verification resend flow or contact support if you cannot access your account.
          </p>
          <div className="page-actions">
            <Link to="/verify">
              <Button variant="ghost">Resend verification</Button>
            </Link>
            <Link to="/login">
              <Button variant="secondary">Go to login</Button>
            </Link>
          </div>
        </Card>
      </section>

      <section id="contact" className="grid section">
        <Card>
          <h3>Contact us</h3>
          <p className="muted">We respond within one business day for support and onboarding requests.</p>
          <div className="result-card">
            <p>
              <strong>Email:</strong> support@unipay.local
            </p>
            <p>
              <strong>Phone:</strong> +880 800 000 000
            </p>
            <p>
              <strong>Office:</strong> UniPay Operations, Campus Tech Center
            </p>
          </div>
          <a className="button primary" href="mailto:support@unipay.local">
            Email support
          </a>
        </Card>
        <Card>
          <h3>Community & updates</h3>
          <p className="muted">Follow product updates, release notes, and security announcements.</p>
          <div className="social-links">
            <a href="https://facebook.com" target="_blank" rel="noreferrer">
              Facebook
            </a>
            <a href="https://instagram.com" target="_blank" rel="noreferrer">
              Instagram
            </a>
            <a href="https://github.com" target="_blank" rel="noreferrer">
              GitHub
            </a>
            <a href="https://linkedin.com" target="_blank" rel="noreferrer">
              LinkedIn
            </a>
          </div>
        </Card>
      </section>

      <footer className="landing-footer">
        <div className="footer-grid">
          <div className="footer-brand">
            <div className="brand-mark">UP</div>
            <div>
              <h4>UniPay</h4>
              <p className="muted">Owned and maintained by UniPay Labs.</p>
              <p className="muted">Web owner: UniPay University Payments Lab.</p>
            </div>
          </div>
          <div className="footer-column">
            <h4>Product</h4>
            <a href="#features">Features</a>
            <a href="#security">Security assurance</a>
            <a href="#guide">User guide</a>
          </div>
          <div className="footer-column">
            <h4>Company</h4>
            <a href="#about">About us</a>
            <a href="#contact">Contact us</a>
            <Link to="/login">Log in</Link>
            <Link to="/register">Sign up</Link>
          </div>
          <div className="footer-column">
            <h4>Social</h4>
            <a href="https://facebook.com" target="_blank" rel="noreferrer">
              Facebook
            </a>
            <a href="https://instagram.com" target="_blank" rel="noreferrer">
              Instagram
            </a>
            <a href="https://github.com" target="_blank" rel="noreferrer">
              GitHub
            </a>
            <a href="https://linkedin.com" target="_blank" rel="noreferrer">
              LinkedIn
            </a>
          </div>
        </div>
        <div className="footer-bottom">
          <p className="muted">Copyright 2026 UniPay. All rights reserved.</p>
          <a href="#top">Back to top</a>
        </div>
      </footer>
    </div>
  );
}
