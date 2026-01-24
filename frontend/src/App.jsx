import React from "react";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./components/AuthProvider";
import DashboardLayout from "./components/DashboardLayout";
import ProtectedRoute from "./components/ProtectedRoute";
import PublicLayout from "./components/PublicLayout";
import { adminNav, merchantNav, studentNav } from "./utils/navConfig";
import LandingPage from "./pages/LandingPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import RegisterStudentPage from "./pages/RegisterStudentPage";
import RegisterMerchantPage from "./pages/RegisterMerchantPage";
import VerifyEmailPage from "./pages/VerifyEmailPage";
import StudentDashboardPage from "./pages/StudentDashboardPage";
import StudentPaymentsPage from "./pages/StudentPaymentsPage";
import StudentReceiptPayPage from "./pages/StudentReceiptPayPage";
import StudentWalletPage from "./pages/StudentWalletPage";
import StudentTuitionPage from "./pages/StudentTuitionPage";
import StudentProfilePage from "./pages/StudentProfilePage";
import MerchantDashboardPage from "./pages/MerchantDashboardPage";
import MerchantPosPage from "./pages/MerchantPosPage";
import MerchantItemsPage from "./pages/MerchantItemsPage";
import MerchantReceiptsPage from "./pages/MerchantReceiptsPage";
import MerchantPaymentsPage from "./pages/MerchantPaymentsPage";
import MerchantProfilePage from "./pages/MerchantProfilePage";
import AdminDashboardPage from "./pages/AdminDashboardPage";
import AdminRequestsPage from "./pages/AdminRequestsPage";
import AdminRegistrationsPage from "./pages/AdminRegistrationsPage";
import AdminStudentLookupPage from "./pages/AdminStudentLookupPage";
import AdminStudentLogsPage from "./pages/AdminStudentLogsPage";
import AdminMerchantLookupPage from "./pages/AdminMerchantLookupPage";
import AdminUsersPage from "./pages/AdminUsersPage";
import AdminPaymentsPage from "./pages/AdminPaymentsPage";
import AdminReportsPage from "./pages/AdminReportsPage";
import AdminAuditPage from "./pages/AdminAuditPage";
import AdminProfilePage from "./pages/AdminProfilePage";
import UnauthorizedPage from "./pages/UnauthorizedPage";
import NotFoundPage from "./pages/NotFoundPage";

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route
            path="/"
            element={
              <PublicLayout showFooter={false}>
                <LandingPage />
              </PublicLayout>
            }
          />
          <Route
            path="/login"
            element={
              <PublicLayout>
                <LoginPage />
              </PublicLayout>
            }
          />
          <Route
            path="/register"
            element={
              <PublicLayout>
                <RegisterPage />
              </PublicLayout>
            }
          />
          <Route
            path="/register/student"
            element={
              <PublicLayout>
                <RegisterStudentPage />
              </PublicLayout>
            }
          />
          <Route
            path="/register/merchant"
            element={
              <PublicLayout>
                <RegisterMerchantPage />
              </PublicLayout>
            }
          />
          <Route
            path="/verify"
            element={
              <PublicLayout>
                <VerifyEmailPage />
              </PublicLayout>
            }
          />

          <Route
            path="/student"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentDashboardPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/payments"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentPaymentsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/receipts/pay"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentReceiptPayPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/wallet"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentWalletPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/tuition"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentTuitionPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/profile"
            element={
              <ProtectedRoute role="STUDENT">
                <DashboardLayout navItems={studentNav}>
                  <StudentProfilePage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />

          <Route
            path="/merchant"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantDashboardPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/merchant/pos"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantPosPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/merchant/items"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantItemsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/merchant/receipts"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantReceiptsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/merchant/payments"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantPaymentsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/merchant/profile"
            element={
              <ProtectedRoute role="MERCHANT">
                <DashboardLayout navItems={merchantNav}>
                  <MerchantProfilePage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />

          <Route
            path="/admin"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminDashboardPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/requests"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminRequestsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/registrations"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminRegistrationsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/students"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminStudentLookupPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/students/:studentId/logs"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminStudentLogsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/merchants"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminMerchantLookupPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/users"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminUsersPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/payments"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminPaymentsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/reports"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminReportsPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/audit"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminAuditPage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/profile"
            element={
              <ProtectedRoute role="ADMIN">
                <DashboardLayout navItems={adminNav}>
                  <AdminProfilePage />
                </DashboardLayout>
              </ProtectedRoute>
            }
          />

          <Route path="/unauthorized" element={<UnauthorizedPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
