import React, { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';

const DeliveryHistory = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const res = await deliveryService.getHistory({ page, size: 15 });
        setData(res || { content: [], totalPages: 0 });
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [page]);

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="Delivery History" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Order #</th><th>Restaurant</th><th>Customer</th><th>Earning</th><th>Delivered At</th></tr>
              </thead>
              <tbody>
                {data.content.map((d) => (
                  <tr key={d.id}>
                    <td className="fw-bold">{d.orderNumber}</td>
                    <td>{d.restaurantName}</td>
                    <td>{d.customerName}</td>
                    <td className="text-success fw-bold">₹{Number(d.deliveryFeeEarning).toFixed(2)}</td>
                    <td className="small text-muted">{d.deliveredAt ? new Date(d.deliveredAt).toLocaleString() : '-'}</td>
                  </tr>
                ))}
                {data.content.length === 0 && (
                  <tr><td colSpan="5" className="text-center text-muted py-4">No completed deliveries yet.</td></tr>
                )}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
        </div>
      )}
    </DashboardLayout>
  );
};

export default DeliveryHistory;
