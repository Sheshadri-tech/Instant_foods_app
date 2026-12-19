import React, { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';

const Earnings = () => {
  const [profile, setProfile] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);
        const [prof, hist] = await Promise.all([
          deliveryService.getProfile(),
          deliveryService.getHistory({ page: 0, size: 20 })
        ]);
        setProfile(prof);
        setHistory(hist?.content || []);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="My Earnings" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : profile && (
        <>
          <div className="row g-3 mb-4">
            <div className="col-md-4">
              <div className="if-card p-4">
                <div className="small text-muted">Total Cumulative Earnings</div>
                <div className="fs-2 fw-bold text-orange">₹{Number(profile.totalEarnings).toFixed(2)}</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="if-card p-4">
                <div className="small text-muted">Completed Deliveries</div>
                <div className="fs-2 fw-bold">{profile.completedDeliveries}</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="if-card p-4">
                <div className="small text-muted">Average Per Delivery</div>
                <div className="fs-2 fw-bold">
                  ₹{profile.completedDeliveries > 0 ? (Number(profile.totalEarnings) / profile.completedDeliveries).toFixed(2) : '0.00'}
                </div>
              </div>
            </div>
          </div>

          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Recent Payouts by Delivery</h6>
            {history.length === 0 ? (
              <p className="text-muted small mb-0">Complete deliveries to start earning.</p>
            ) : (
              history.map((d) => (
                <div className="d-flex justify-content-between py-2 border-bottom small" key={d.id}>
                  <span>{d.orderNumber} ({d.restaurantName})</span>
                  <span className="fw-bold text-success">+₹{Number(d.deliveryFeeEarning).toFixed(2)}</span>
                </div>
              ))
            )}
          </div>
        </>
      )}
    </DashboardLayout>
  );
};

export default Earnings;
