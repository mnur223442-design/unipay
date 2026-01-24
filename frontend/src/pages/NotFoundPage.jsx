import React from "react";
import { Link } from "react-router-dom";
import Button from "../components/Button";
import Card from "../components/Card";

export default function NotFoundPage() {
  return (
    <div className="public-main" style={{ padding: "60px" }}>
      <Card>
        <h2>Page not found</h2>
        <p className="muted">The page you are looking for does not exist.</p>
        <Link to="/">
          <Button variant="primary">Back to home</Button>
        </Link>
      </Card>
    </div>
  );
}
