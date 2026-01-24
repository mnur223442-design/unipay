import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import InputField from "../components/InputField";
import { useAuth } from "../components/AuthProvider";
import { validateEmail, validatePassword } from "../utils/validation";

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [form, setForm] = useState({ email: "", password: "" });
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleChange = (event) => {
    setForm((prev) => ({ ...prev, [event.target.name]: event.target.value }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    const emailError = validateEmail(form.email);
    const passwordError = validatePassword(form.password);
    if (emailError || passwordError) {
      setMessage({ type: "error", text: emailError || passwordError });
      return;
    }
    setLoading(true);
    setMessage(null);
    try {
      const result = await login(form);
      if (!result?.success) {
        setMessage({ type: "error", text: result?.message || "Login failed." });
        return;
      }
      if (result.role === "STUDENT") {
        navigate("/student");
      } else if (result.role === "MERCHANT") {
        navigate("/merchant");
      } else {
        navigate("/admin");
      }
    } catch (error) {
      setMessage({ type: "error", text: "Backend not reachable. Start the server." });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="split">
      <Card>
        <span className="badge">Secure login</span>
        <h2>Welcome back</h2>
        <p className="muted">Sign in with the email you used during registration.</p>
        <form onSubmit={handleSubmit}>
          <InputField
            label="Email"
            type="email"
            name="email"
            value={form.email}
            onChange={handleChange}
            placeholder="you@campus.edu"
            required
          />
          <InputField
            label="Password"
            type="password"
            name="password"
            value={form.password}
            onChange={handleChange}
            placeholder="Enter your password"
            required
          />
          <Button variant="primary" type="submit" disabled={loading}>
            {loading ? "Signing in..." : "Login"}
          </Button>
          {message && <Alert type={message.type} message={message.text} />}
          <p className="muted" style={{ marginTop: "16px" }}>
            Missing verification email?{" "}
            <Link to="/verify" style={{ textDecoration: "underline" }}>
              Resend it here
            </Link>
            .
          </p>
          <p className="muted" style={{ marginTop: "8px" }}>
            New here?{" "}
            <Link to="/register" style={{ textDecoration: "underline" }}>
              Create an account
            </Link>
            . Forgot password?{" "}
            <a href="/#contact" style={{ textDecoration: "underline" }}>
              Contact support
            </a>
            .
          </p>
        </form>
        <div className="notice" style={{ marginTop: "16px" }}>
          Demo admin: admin@unipay.local / admin123
        </div>
      </Card>
    </div>
  );
}
