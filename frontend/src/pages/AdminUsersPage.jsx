import React, { useEffect, useState } from "react";
import Alert from "../components/Alert";
import Button from "../components/Button";
import Card from "../components/Card";
import DataTable from "../components/DataTable";
import InputField from "../components/InputField";
import Modal from "../components/Modal";
import PageHeader from "../components/PageHeader";
import SelectField from "../components/SelectField";
import { openCsv } from "../services/api";
import { getUsers, updateUserStatus } from "../services/adminService";

const defaultFilters = {
  q: "",
  role: "",
  active: "",
  verified: "",
  page: "1",
  size: "20",
};

export default function AdminUsersPage() {
  const [filters, setFilters] = useState(defaultFilters);
  const [users, setUsers] = useState([]);
  const [summary, setSummary] = useState("");
  const [status, setStatus] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [statusForm, setStatusForm] = useState({ userId: "", isActive: "1" });

  const loadUsers = async (currentFilters) => {
    setStatus(null);
    try {
      const data = await getUsers(currentFilters);
      if (!data.success) {
        throw new Error(data.message || "Unable to load users.");
      }
      setUsers(data.users || []);
      setSummary(`Total users: ${data.total}`);
    } catch (error) {
      setStatus({ type: "error", text: error.message });
    }
  };

  useEffect(() => {
    loadUsers(filters);
  }, []);

  const handleFilterSubmit = (event) => {
    event.preventDefault();
    loadUsers(filters);
  };

  const handleFilterReset = () => {
    setFilters(defaultFilters);
    loadUsers(defaultFilters);
  };

  const handleExport = () => {
    openCsv("/api/admin/users", filters);
  };

  const handleStatusSubmit = async (event) => {
    event.preventDefault();
    try {
      const result = await updateUserStatus(statusForm);
      setStatus({ type: result.success ? "success" : "error", text: result.message || "User updated." });
      if (result.success) {
        setModalOpen(false);
        setStatusForm({ userId: "", isActive: "1" });
        await loadUsers(filters);
      }
    } catch (error) {
      setStatus({ type: "error", text: "Backend not reachable. Start the server." });
    }
  };

  return (
    <div className="stack">
      <PageHeader
        title="User management"
        subtitle="Search users, export lists, and activate or deactivate accounts."
        actions={
          <Button variant="primary" onClick={() => setModalOpen(true)}>
            Change user status
          </Button>
        }
      />

      {status && <Alert type={status.type} message={status.text} />}

      <Card>
        <form className="filters" onSubmit={handleFilterSubmit} onReset={handleFilterReset}>
          <InputField
            label="Search"
            value={filters.q}
            onChange={(event) => setFilters((prev) => ({ ...prev, q: event.target.value }))}
            placeholder="Name, email, phone"
          />
          <SelectField
            label="Role"
            value={filters.role}
            onChange={(event) => setFilters((prev) => ({ ...prev, role: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "ADMIN", label: "Admin" },
              { value: "STUDENT", label: "Student" },
              { value: "MERCHANT", label: "Merchant" },
            ]}
          />
          <SelectField
            label="Active"
            value={filters.active}
            onChange={(event) => setFilters((prev) => ({ ...prev, active: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "1", label: "Active" },
              { value: "0", label: "Inactive" },
            ]}
          />
          <SelectField
            label="Verified"
            value={filters.verified}
            onChange={(event) => setFilters((prev) => ({ ...prev, verified: event.target.value }))}
            options={[
              { value: "", label: "All" },
              { value: "1", label: "Verified" },
              { value: "0", label: "Unverified" },
            ]}
          />
          <InputField
            label="Page"
            type="number"
            min="1"
            value={filters.page}
            onChange={(event) => setFilters((prev) => ({ ...prev, page: event.target.value }))}
          />
          <InputField
            label="Size"
            type="number"
            min="1"
            max="100"
            value={filters.size}
            onChange={(event) => setFilters((prev) => ({ ...prev, size: event.target.value }))}
          />
          <div className="page-actions">
            <Button variant="primary" type="submit">
              Apply
            </Button>
            <Button variant="ghost" type="reset">
              Reset
            </Button>
            <Button variant="ghost" type="button" onClick={handleExport}>
              Export CSV
            </Button>
          </div>
        </form>
        {summary && <p className="notice">{summary}</p>}
        <DataTable
          columns={[
            { key: "id", label: "ID" },
            { key: "fullName", label: "Name" },
            { key: "email", label: "Email" },
            { key: "role", label: "Role" },
            { key: "isActive", label: "Active" },
            { key: "emailVerified", label: "Verified" },
            { key: "phone", label: "Phone" },
            { key: "address", label: "Address" },
            { key: "createdAt", label: "Created" },
          ]}
          rows={users}
        />
      </Card>

      <Modal
        title="Update user status"
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        footer={
          <Button variant="primary" type="submit" form="statusForm">
            Update user
          </Button>
        }
      >
        <form id="statusForm" onSubmit={handleStatusSubmit}>
          <InputField
            label="User ID"
            type="number"
            value={statusForm.userId}
            onChange={(event) => setStatusForm((prev) => ({ ...prev, userId: event.target.value }))}
          />
          <SelectField
            label="Active?"
            value={statusForm.isActive}
            onChange={(event) => setStatusForm((prev) => ({ ...prev, isActive: event.target.value }))}
            options={[
              { value: "1", label: "Active" },
              { value: "0", label: "Inactive" },
            ]}
          />
        </form>
      </Modal>
    </div>
  );
}
