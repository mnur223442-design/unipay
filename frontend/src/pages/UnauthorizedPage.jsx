import React from "react";
import { Link } from "react-router-dom";
import Button from "../components/Button";
import Card from "../components/Card";

export default function UnauthorizedPage() {
  return (
    <div className="public-main" style={{ padding: "60px" }}>
      <Card>
        <h2>Access restricted</h2>
        <p className="muted">Your account does not have permission for this area.</p>
        <Link to="/login">
          <Button variant="primary">Return to login</Button>
        </Link>
      </Card>
    </div>
  );
}
