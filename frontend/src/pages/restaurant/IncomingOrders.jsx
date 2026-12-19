import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { orderService } from '../../services/orderService';
import { useWebSocket } from '../../hooks/useWebSocket';
import { extractErrorMessage } from '../../services/api';

const ACTIVE_STATUSES = ['ORDER_PLACED', 'ORDER_CONFIRMED', 'PREPARING', 'READY_FOR_PICKUP'];

const IncomingOrders = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [rejectReason, setRejectReason] = useState('');
  const [rejectOrderId, setRejectOrderId] = useState(null);

  const loadOrders = async (restId) => {
    if (!restId) return;
    const res = await restaurantService.getOrders(restId, { page: 0, size: 50 });
    const filtered = (res?.content || []).filter((o) => ACTIVE_STATUSES.includes(o.status));
    setOrders(filtered);
  };

  useEffect(() => {
    const init = async () => {
      try {
        setLoading(true);
        const list = await restaurantService.getMyRestaurants();
        setRestaurants(list || []);
        if (list?.length > 0) setSelectedId(list[0].id);
      } finally {
        setLoading(false);
      }
    };
    init();
  }, []);

  useEffect(() => {
    if (selectedId) loadOrders(selectedId);
  }, [selectedId]);

  useWebSocket(
    selectedId ? `/topic/restaurants/${selectedId}/orders` : null,
    (incoming) => {
      toast.info(`Real-time order event: ${incoming.orderNumber} -> ${incoming.status}`);
      loadOrders(selectedId);
    },
    Boolean(selectedId)
  );

  const handleStatusUpdate = async (orderId, nextStatus, reason = null) => {
    try {
      await orderService.updateStatus(orderId, nextStatus, reason);
      toast.success(`Order updated to ${nextStatus.replaceAll('_', ' ')}`);
      setRejectOrderId(null);
      setRejectReason('');
      await loadOrders(selectedId);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Incoming & Active Orders" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="mb-4">
        <select
          className="form-select"
          style={{ maxWidth: 280 }}
          value={selectedId || ''}
          onChange={(e) => setSelectedId(Number(e.target.value))}
        >
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : orders.length === 0 ? (
        <div className="if-card p-5 text-center text-muted">No incoming or active orders right now. New orders appear here in real time.</div>
      ) : (
        <div className="row g-3">
          {orders.map((order) => (
            <div className="col-lg-6" key={order.id}>
              <div className="if-card p-4 h-100 d-flex flex-column justify-content-between">
                <div>
                  <div className="d-flex justify-content-between align-items-center mb-2">
                    <span className="fw-bold">{order.orderNumber}</span>
                    <span className="badge bg-orange">{order.status.replaceAll('_', ' ')}</span>
                  </div>
                  <div className="small text-muted mb-2">
                    Customer: <strong>{order.customerName}</strong> ({order.deliveryPhone})<br />
                    Payment: {order.paymentMethod} ({order.paymentStatus}) &middot; <strong>₹{Number(order.totalAmount).toFixed(2)}</strong>
                  </div>
                  <ul className="small ps-3 mb-3">
                    {order.items?.map((item) => (
                      <li key={item.id}>{item.quantity}x {item.foodNameSnapshot}</li>
                    ))}
                  </ul>
                  {order.specialInstructions && (
                    <div className="alert alert-warning py-2 small">Note: {order.specialInstructions}</div>
                  )}
                </div>

                <div className="d-flex flex-wrap gap-2 pt-2 border-top">
                  {order.status === 'ORDER_PLACED' && (
                    <>
                      <button className="btn btn-success btn-sm" onClick={() => handleStatusUpdate(order.id, 'ORDER_CONFIRMED')}>
                        Accept Order
                      </button>
                      <button className="btn btn-outline-danger btn-sm" onClick={() => setRejectOrderId(order.id)}>
                        Reject
                      </button>
                    </>
                  )}
                  {order.status === 'ORDER_CONFIRMED' && (
                    <button className="btn btn-primary btn-sm" onClick={() => handleStatusUpdate(order.id, 'PREPARING')}>
                      Start Preparing
                    </button>
                  )}
                  {order.status === 'PREPARING' && (
                    <button className="btn btn-orange btn-sm" onClick={() => handleStatusUpdate(order.id, 'READY_FOR_PICKUP')}>
                      Mark Ready for Pickup
                    </button>
                  )}
                  {order.status === 'READY_FOR_PICKUP' && (
                    <span className="small text-success fw-semibold">Waiting for delivery pickup...</span>
                  )}
                </div>

                {rejectOrderId === order.id && (
                  <div className="mt-3 p-2 bg-light rounded">
                    <input
                      type="text"
                      className="form-control form-control-sm mb-2"
                      placeholder="Enter rejection reason..."
                      value={rejectReason}
                      onChange={(e) => setRejectReason(e.target.value)}
                    />
                    <div className="d-flex gap-2">
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => handleStatusUpdate(order.id, 'REJECTED', rejectReason)}
                      >
                        Confirm Reject
                      </button>
                      <button className="btn btn-light btn-sm" onClick={() => setRejectOrderId(null)}>Cancel</button>
                    </div>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
};

export default IncomingOrders;
