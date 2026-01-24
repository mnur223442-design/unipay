import React from "react";
import SideNav from "./SideNav";
import TopNav from "./TopNav";

export default function DashboardLayout({ navItems, children }) {
  return (
    <div className="app-shell">
      <SideNav items={navItems} />
      <div className="app-body">
        <TopNav />
        <main className="app-main">{children}</main>
      </div>
    </div>
  );
}
