import React from "react";
import { Link } from "react-router-dom";
import Button from "../components/Button";
import Card from "../components/Card";

export default function RegisterPage() {
  return (
    <div className="grid">
      <Card>
        <span className="badge">Student onboarding</span>
        <h2>Open a student wallet</h2>
        <p className="muted">Pay campus merchants, track limits, and manage top-ups.</p>
        <Link to="/register/student">
          <Button variant="primary">Register student</Button>
        </Link>
      </Card>
      <Card>
        <span className="badge">Merchant onboarding</span>
        <h2>Create a merchant profile</h2>
        <p className="muted">Accept wallet payments and confirm transactions instantly.</p>
        <Link to="/register/merchant">
          <Button variant="primary">Register merchant</Button>
        </Link>
      </Card>
      <Card>
        <span className="badge">Already registered</span>
        <h2>Sign in to continue</h2>
        <p className="muted">Use your UniPay email to access the dashboard.</p>
        <Link to="/login">
          <Button variant="ghost">Go to login</Button>
        </Link>
      </Card>
    </div>
  );
}
