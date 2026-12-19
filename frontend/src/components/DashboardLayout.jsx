import React from 'react';
import DashboardSidebar from './DashboardSidebar';
import DashboardNavbar from './DashboardNavbar';

const DashboardLayout = ({ portalTitle, pageTitle, navItems, children }) => {
  return (
    <div className="if-dashboard-wrapper">
      <DashboardSidebar title={portalTitle} navItems={navItems} />
      <div className="if-dashboard-main">
        <DashboardNavbar pageTitle={pageTitle} />
        <main className="p-4 flex-grow-1">{children}</main>
      </div>
    </div>
  );
};

export default DashboardLayout;
