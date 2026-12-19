import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaClipboardList, FaClock, FaCheckCircle, FaRupeeSign, FaStore } from 'react-icons/fa';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import EmptyState from '../../components/EmptyState';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { useWebSocket } from '../../hooks/useWebSocket';

const RestaurantDashboard = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadRestaurants = async () => {
    try {
      setLoading(true);
      const list = await restaurantService.getMyRestaurants();
      setRestaurants(list || []);
      if (list?.length > 0) {
        setSelectedId(list[0].id);
      }
    } finally {
      setLoading(false);
    }
  };

  const loadDashboard = async (id) => {
    if (!id) return;
    const data = await restaurantService.getDashboard(id);
    setDashboard(data);
  };

  useEffect(() => {
    loadRestaurants();
  }, []);

  useEffect(() => {
    if (selectedId) loadDashboard(selectedId);
  }, [selectedId]);

  useWebSocket(
    selectedId ? `/topic/restaurants/${selectedId}/orders` : null,
    (order) => {
      toast.info(`Order update: ${order.orderNumber} (${order.status})`);
      loadDashboard(selectedId);
    },
    Boolean(selectedId)
  );

  const currentRestaurant = restaurants.find((r) => r.id === selectedId);

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Restaurant Dashboard" navItems={RESTAURANT_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : restaurants.length === 0 ? (
        <EmptyState
          icon={FaStore}
          title="No Restaurant Registered Yet"
          message="Create your restaurant profile to start receiving orders."
          action={<Link to="/restaurant/profile" className="btn btn-orange">Setup Restaurant</Link>}
        />
      ) : (
        <>
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <div className="d-flex align-items-center gap-3">
              <select
                className="form-select fw-bold"
                style={{ maxWidth: 280 }}
                value={selectedId || ''}
                onChange={(e) => setSelectedId(Number(e.target.value))}
              >
                {restaurants.map((r) => (
                  <option key={r.id} value={r.id}>{r.name}</option>
                ))}
              </select>
              {currentRestaurant && (
                <span className={`badge ${currentRestaurant.approvalStatus === 'APPROVED' ? 'bg-success' : 'bg-warning text-dark'}`}>
                  {currentRestaurant.approvalStatus}
                </span>
              )}
            </div>
            <Link to="/restaurant/orders/incoming" className="btn btn-orange btn-sm">
              Manage Incoming Orders
            </Link>
          </div>

          {dashboard && (
            <>
              <div className="row g-3 mb-4">
                <div className="col-sm-6 col-xl-3">
                  <div className="if-card p-3">
                    <div className="small text-muted">Total Orders</div>
                    <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                      {dashboard.totalOrders} <FaClipboardList className="text-orange" />
                    </div>
                  </div>
                </div>
                <div className="col-sm-6 col-xl-3">
                  <div className="if-card p-3">
                    <div className="small text-muted">Pending / Active</div>
                    <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                      {dashboard.pendingOrders} / {dashboard.acceptedOrders} <FaClock className="text-warning" />
                    </div>
                  </div>
                </div>
                <div className="col-sm-6 col-xl-3">
                  <div className="if-card p-3">
                    <div className="small text-muted">Completed Orders</div>
                    <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                      {dashboard.completedOrders} <FaCheckCircle className="text-success" />
                    </div>
                  </div>
                </div>
                <div className="col-sm-6 col-xl-3">
                  <div className="if-card p-3">
                    <div className="small text-muted">Today / Monthly Revenue</div>
                    <div className="fs-5 fw-bold d-flex justify-content-between align-items-center">
                      <span>₹{Number(dashboard.todayRevenue).toFixed(0)} / ₹{Number(dashboard.monthlyRevenue).toFixed(0)}</span>
                      <FaRupeeSign className="text-orange" />
                    </div>
                  </div>
                </div>
              </div>

              <div className="row g-4">
                <div className="col-lg-7">
                  <div className="if-card p-4">
                    <h6 className="fw-bold mb-3">Recent Orders</h6>
                    {dashboard.recentOrders?.length === 0 ? (
                      <p className="text-muted small mb-0">No orders received yet.</p>
                    ) : (
                      <div className="table-responsive">
                        <table className="table table-sm align-middle mb-0">
                          <thead>
                            <tr><th>Order</th><th>Customer</th><th>Total</th><th>Status</th></tr>
                          </thead>
                          <tbody>
                            {dashboard.recentOrders.map((o) => (
                              <tr key={o.id}>
                                <td className="fw-semibold">{o.orderNumber}</td>
                                <td>{o.customerName}</td>
                                <td>₹{Number(o.totalAmount).toFixed(2)}</td>
                                <td><span className="badge bg-orange">{o.status.replaceAll('_', ' ')}</span></td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>
                </div>

                <div className="col-lg-5">
                  <div className="if-card p-4">
                    <h6 className="fw-bold mb-3">Popular Food Items</h6>
                    {dashboard.popularFoodItems?.length === 0 ? (
                      <p className="text-muted small mb-0">No item sales yet.</p>
                    ) : (
                      dashboard.popularFoodItems.map((item) => (
                        <div className="d-flex justify-content-between align-items-center py-2 border-bottom small" key={item.foodItemId}>
                          <span className="fw-semibold">{item.foodName}</span>
                          <span className="text-muted">{item.totalOrdered} sold &middot; ₹{Number(item.totalRevenue).toFixed(0)}</span>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              </div>
            </>
          )}
        </>
      )}
    </DashboardLayout>
  );
};

export default RestaurantDashboard;
