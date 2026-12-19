import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaMotorcycle, FaCheckCircle, FaRupeeSign, FaStar } from 'react-icons/fa';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';
import { useWebSocket } from '../../hooks/useWebSocket';
import { extractErrorMessage } from '../../services/api';

const DeliveryDashboard = () => {
  const [profile, setProfile] = useState(null);
  const [assigned, setAssigned] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    try {
      setLoading(true);
      const [prof, list] = await Promise.all([
        deliveryService.getProfile(),
        deliveryService.getAssigned()
      ]);
      setProfile(prof);
      setAssigned(list || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  useWebSocket(
    profile ? `/topic/delivery/${profile.id}/updates` : null,
    (delivery) => {
      toast.info(`Delivery assignment update: ${delivery.orderNumber}`);
      loadData();
    },
    Boolean(profile?.id)
  );

  const handleToggleAvailability = async () => {
    try {
      const updated = await deliveryService.toggleAvailability(!profile.available);
      setProfile(updated);
      toast.success(`You are now ${updated.available ? 'Online & Available' : 'Offline'}`);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="Delivery Dashboard" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : profile && (
        <>
          <div className="if-card p-4 mb-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
              <h5 className="fw-bold mb-1">Welcome, {profile.fullName}</h5>
              <div className="small text-muted">
                {profile.vehicleType} ({profile.vehicleNumber}) &middot; {profile.verified ? 'Verified Partner' : 'Pending Verification'}
              </div>
            </div>
            <button
              className={`btn ${profile.available ? 'btn-success' : 'btn-secondary'} px-4`}
              onClick={handleToggleAvailability}
            >
              {profile.available ? 'Online (Available for Orders)' : 'Offline (Click to Go Online)'}
            </button>
          </div>

          <div className="row g-3 mb-4">
            <div className="col-sm-6 col-lg-3">
              <div className="if-card p-3">
                <div className="small text-muted">Active Assignments</div>
                <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                  {assigned.length} <FaMotorcycle className="text-orange" />
                </div>
              </div>
            </div>
            <div className="col-sm-6 col-lg-3">
              <div className="if-card p-3">
                <div className="small text-muted">Completed Deliveries</div>
                <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                  {profile.completedDeliveries} <FaCheckCircle className="text-success" />
                </div>
              </div>
            </div>
            <div className="col-sm-6 col-lg-3">
              <div className="if-card p-3">
                <div className="small text-muted">Total Earnings</div>
                <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                  ₹{Number(profile.totalEarnings).toFixed(2)} <FaRupeeSign className="text-orange" />
                </div>
              </div>
            </div>
            <div className="col-sm-6 col-lg-3">
              <div className="if-card p-3">
                <div className="small text-muted">Partner Rating</div>
                <div className="fs-3 fw-bold d-flex justify-content-between align-items-center">
                  {Number(profile.rating).toFixed(1)} <FaStar className="text-warning" />
                </div>
              </div>
            </div>
          </div>

          <div className="if-card p-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h6 className="fw-bold mb-0">Current Assigned Deliveries</h6>
              <Link to="/delivery/assigned" className="btn btn-orange btn-sm">Manage Deliveries</Link>
            </div>
            {assigned.length === 0 ? (
              <p className="text-muted small mb-0">No active deliveries assigned right now.</p>
            ) : (
              assigned.map((d) => (
                <div className="border rounded-3 p-3 mb-2 d-flex justify-content-between align-items-center" key={d.id}>
                  <div>
                    <div className="fw-bold">{d.orderNumber} — {d.restaurantName}</div>
                    <div className="small text-muted">Dropoff: {d.deliveryAddressSnapshot}</div>
                  </div>
                  <Link to={`/delivery/details/${d.id}`} className="btn btn-outline-orange btn-sm">
                    Open
                  </Link>
                </div>
              ))
            )}
          </div>
        </>
      )}
    </DashboardLayout>
  );
};

export default DeliveryDashboard;
