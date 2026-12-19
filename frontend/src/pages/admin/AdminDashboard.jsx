import React, { useEffect, useState } from 'react';
import {
  AreaChart, Area, BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid
} from 'recharts';
import { FaUsers, FaStore, FaMotorcycle, FaShoppingBag, FaRupeeSign, FaCheckCircle } from 'react-icons/fa';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';

const AdminDashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);
        const res = await adminService.getDashboard();
        setData(res);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Admin Analytics Dashboard" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : data && (
        <>
          <div className="row g-3 mb-4">
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Customers</div>
                <div className="fs-4 fw-bold d-flex justify-content-between">{data.totalCustomers}<FaUsers className="text-orange" /></div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Restaurants</div>
                <div className="fs-4 fw-bold d-flex justify-content-between">{data.totalRestaurants}<FaStore className="text-orange" /></div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Delivery Partners</div>
                <div className="fs-4 fw-bold d-flex justify-content-between">{data.totalDeliveryPartners}<FaMotorcycle className="text-orange" /></div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Total Orders</div>
                <div className="fs-4 fw-bold d-flex justify-content-between">{data.totalOrders}<FaShoppingBag className="text-primary" /></div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Completed / Cancelled</div>
                <div className="fs-5 fw-bold d-flex justify-content-between">{data.completedOrders} / {data.cancelledOrders}<FaCheckCircle className="text-success" /></div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-2">
              <div className="if-card p-3">
                <div className="small text-muted">Platform Revenue</div>
                <div className="fs-5 fw-bold d-flex justify-content-between text-orange">₹{Number(data.totalPlatformRevenue).toFixed(0)}<FaRupeeSign /></div>
              </div>
            </div>
          </div>

          <div className="row g-4 mb-4">
            <div className="col-lg-6">
              <div className="if-card p-4">
                <h6 className="fw-bold mb-3">Daily Orders (Last 7 Days)</h6>
                <div style={{ width: '100%', height: 280 }}>
                  <ResponsiveContainer>
                    <BarChart data={data.dailyOrderStats || []}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="date" />
                      <YAxis allowDecimals={false} />
                      <Tooltip />
                      <Bar dataKey="orders" fill="#ff5722" radius={[6, 6, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              </div>
            </div>

            <div className="col-lg-6">
              <div className="if-card p-4">
                <h6 className="fw-bold mb-3">Monthly Revenue (₹)</h6>
                <div style={{ width: '100%', height: 280 }}>
                  <ResponsiveContainer>
                    <AreaChart data={data.monthlyRevenueStats || []}>
                      <CartesianGrid strokeDasharray="3 3" />
                      <XAxis dataKey="month" />
                      <YAxis />
                      <Tooltip />
                      <Area type="monotone" dataKey="revenue" stroke="#ff5722" fill="#ffe5dc" />
                    </AreaChart>
                  </ResponsiveContainer>
                </div>
              </div>
            </div>
          </div>

          <div className="row g-4">
            <div className="col-lg-6">
              <div className="if-card p-4">
                <h6 className="fw-bold mb-3">Popular Restaurants</h6>
                {data.popularRestaurants?.length === 0 ? (
                  <p className="text-muted small mb-0">No delivered orders yet.</p>
                ) : (
                  data.popularRestaurants.map((r) => (
                    <div className="d-flex justify-content-between py-2 border-bottom small" key={r.restaurantId}>
                      <span className="fw-bold">{r.restaurantName}</span>
                      <span className="text-muted">{r.orderCount} orders &middot; ₹{Number(r.revenue).toFixed(0)}</span>
                    </div>
                  ))
                )}
              </div>
            </div>

            <div className="col-lg-6">
              <div className="if-card p-4">
                <h6 className="fw-bold mb-3">Popular Food Items</h6>
                {data.popularFoodItems?.length === 0 ? (
                  <p className="text-muted small mb-0">No item orders yet.</p>
                ) : (
                  data.popularFoodItems.map((f) => (
                    <div className="d-flex justify-content-between py-2 border-bottom small" key={f.foodItemId}>
                      <span className="fw-bold">{f.foodName}</span>
                      <span className="text-muted">{f.totalOrdered} sold &middot; ₹{Number(f.totalRevenue).toFixed(0)}</span>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
};

export default AdminDashboard;
