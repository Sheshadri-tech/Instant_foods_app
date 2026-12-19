import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { paymentService } from '../../services/paymentService';
import { extractErrorMessage } from '../../services/api';

const PaymentManagement = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await adminService.getPayments({ page, size: 15 });
      setData(res || { content: [], totalPages: 0 });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleRefund = async (payment) => {
    try {
      await paymentService.refundPayment(payment.id, { amount: payment.amount, reason: 'Admin initiated refund' });
      toast.success('Refund processed');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Payment Monitoring" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Order #</th><th>Customer</th><th>Method</th><th>Amount</th><th>Status</th><th>Gateway ID</th><th>Action</th></tr>
              </thead>
              <tbody>
                {data.content.map((p) => (
                  <tr key={p.id}>
                    <td className="fw-bold">{p.orderNumber}</td>
                    <td className="small">{p.customerName}</td>
                    <td>{p.paymentMethod}</td>
                    <td className="fw-semibold">₹{Number(p.amount).toFixed(2)}</td>
                    <td><span className={`badge ${p.paymentStatus === 'COMPLETED' ? 'bg-success' : p.paymentStatus === 'REFUNDED' ? 'bg-info' : p.paymentStatus === 'FAILED' ? 'bg-danger' : 'bg-warning text-dark'}`}>{p.paymentStatus}</span></td>
                    <td className="small text-muted">{p.razorpayPaymentId || '-'}</td>
                    <td>
                      {p.paymentStatus === 'COMPLETED' && (
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleRefund(p)}>Refund</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
        </div>
      )}
    </DashboardLayout>
  );
};

export default PaymentManagement;
