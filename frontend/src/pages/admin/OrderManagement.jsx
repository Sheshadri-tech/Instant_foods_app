import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const OrderManagement = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [partners, setPartners] = useState([]);
  const [selectedPartners, setSelectedPartners] = useState({});
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [ordersRes, partnersRes] = await Promise.all([
        adminService.getOrders({ page, size: 15 }),
        adminService.getDeliveryPartners({ page: 0, size: 50 })
      ]);
      setData(ordersRes || { content: [], totalPages: 0 });
      setPartners(partnersRes?.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleAssign = async (orderId) => {
    const partnerId = selectedPartners[orderId];
    if (!partnerId) {
      toast.error('Select a delivery partner first');
      return;
    }
    try {
      await adminService.assignDeliveryPartner(orderId, Number(partnerId));
      toast.success('Delivery partner assigned!');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Order Management" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Order #</th><th>Customer</th><th>Restaurant</th><th>Total</th><th>Status</th><th>Delivery Partner</th></tr>
              </thead>
              <tbody>
                {data.content.map((o) => (
                  <tr key={o.id}>
                    <td className="fw-bold">{o.orderNumber}</td>
                    <td className="small">{o.customerName}</td>
                    <td className="small">{o.restaurantName}</td>
                    <td className="fw-semibold">₹{Number(o.totalAmount).toFixed(2)}</td>
                    <td><span className="badge bg-orange">{o.status.replaceAll('_', ' ')}</span></td>
                    <td>
                      {o.deliveryPartnerName ? (
                        <span className="small fw-semibold text-success">{o.deliveryPartnerName}</span>
                      ) : o.status !== 'DELIVERED' && o.status !== 'CANCELLED' && o.status !== 'REJECTED' ? (
                        <div className="d-flex gap-1">
                          <select
                            className="form-select form-select-sm"
                            style={{ minWidth: 140 }}
                            value={selectedPartners[o.id] || ''}
                            onChange={(e) => setSelectedPartners({ ...selectedPartners, [o.id]: e.target.value })}
                          >
                            <option value="">Assign partner...</option>
                            {partners.filter((p) => p.verified).map((p) => (
                              <option key={p.id} value={p.id}>{p.fullName}</option>
                            ))}
                          </select>
                          <button className="btn btn-sm btn-outline-orange" onClick={() => handleAssign(o.id)}>Assign</button>
                        </div>
                      ) : (
                        <span className="text-muted small">-</span>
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

export default OrderManagement;
