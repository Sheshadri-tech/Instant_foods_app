import React, { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';

const OrderHistory = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const init = async () => {
      const list = await restaurantService.getMyRestaurants();
      setRestaurants(list || []);
      if (list?.length > 0) setSelectedId(list[0].id);
      else setLoading(false);
    };
    init();
  }, []);

  useEffect(() => {
    if (!selectedId) return;
    const load = async () => {
      setLoading(true);
      try {
        const res = await restaurantService.getOrders(selectedId, { page, size: 15 });
        setData(res || { content: [], totalPages: 0 });
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [selectedId, page]);

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Order History" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="mb-3">
        <select className="form-select" style={{ maxWidth: 280 }} value={selectedId || ''} onChange={(e) => { setPage(0); setSelectedId(Number(e.target.value)); }}>
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Order #</th><th>Customer</th><th>Items</th><th>Total</th><th>Status</th><th>Date</th></tr>
              </thead>
              <tbody>
                {data.content.map((o) => (
                  <tr key={o.id}>
                    <td className="fw-bold">{o.orderNumber}</td>
                    <td>{o.customerName}</td>
                    <td className="small">{o.items?.map((i) => `${i.quantity}x ${i.foodNameSnapshot}`).join(', ')}</td>
                    <td className="fw-semibold">₹{Number(o.totalAmount).toFixed(2)}</td>
                    <td><span className="badge bg-secondary">{o.status.replaceAll('_', ' ')}</span></td>
                    <td className="small text-muted">{new Date(o.createdAt).toLocaleString()}</td>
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

export default OrderHistory;
