import React, { useEffect, useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { FaDownload } from 'react-icons/fa';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';

const Reports = () => {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const res = await adminService.getReports();
        setReport(res);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  const exportCsv = () => {
    if (!report) return;
    const rows = [
      ['Metric', 'Value'],
      ['Total Customers', report.totalCustomers],
      ['Total Restaurants', report.totalRestaurants],
      ['Total Delivery Partners', report.totalDeliveryPartners],
      ['Total Orders', report.totalOrders],
      ['Completed Orders', report.completedOrders],
      ['Cancelled Orders', report.cancelledOrders],
      ['Total Revenue INR', report.totalPlatformRevenue]
    ];
    const csv = rows.map((r) => r.join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `instant_foods_report_${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Platform Reports" navItems={ADMIN_NAV_ITEMS}>
      <div className="d-flex justify-content-end mb-3">
        <button className="btn btn-orange btn-sm d-flex align-items-center gap-2" onClick={exportCsv} disabled={!report}>
          <FaDownload /> Export Summary CSV
        </button>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : report && (
        <div className="if-card p-4">
          <h6 className="fw-bold mb-3">Monthly Revenue Performance (₹)</h6>
          <div style={{ width: '100%', height: 340 }}>
            <ResponsiveContainer>
              <BarChart data={report.monthlyRevenueStats || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="revenue" fill="#ff5722" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default Reports;
