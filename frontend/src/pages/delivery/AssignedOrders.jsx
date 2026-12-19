import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';
import { useWebSocket } from '../../hooks/useWebSocket';
import { extractErrorMessage } from '../../services/api';

const AssignedOrders = () => {
  const [profile, setProfile] = useState(null);
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    try {
      setLoading(true);
      const [prof, list] = await Promise.all([
        deliveryService.getProfile(),
        deliveryService.getAssigned()
      ]);
      setProfile(prof);
      setDeliveries(list || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  useWebSocket(
    profile ? `/topic/delivery/${profile.id}/updates` : null,
    () => load(),
    Boolean(profile?.id)
  );

  const handleAccept = async (id) => {
    try {
      await deliveryService.accept(id);
      toast.success('Delivery accepted!');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleStatus = async (id, status) => {
    try {
      await deliveryService.updateStatus(id, status);
      toast.success(`Delivery updated to ${status.replaceAll('_', ' ')}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="Assigned Deliveries" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : deliveries.length === 0 ? (
        <div className="if-card p-5 text-center text-muted">No deliveries assigned yet. Stay online to receive assignments.</div>
      ) : (
        <div className="row g-3">
          {deliveries.map((d) => (
            <div className="col-lg-6" key={d.id}>
              <div className="if-card p-4 h-100 d-flex flex-column justify-content-between">
                <div>
                  <div className="d-flex justify-content-between align-items-center mb-2">
                    <span className="fw-bold">{d.orderNumber}</span>
                    <span className="badge bg-orange">{d.status.replaceAll('_', ' ')}</span>
                  </div>
                  <div className="small mb-2">
                    <strong>Pickup:</strong> {d.restaurantName} — {d.restaurantAddress} ({d.restaurantPhone})
                  </div>
                  <div className="small mb-2">
                    <strong>Deliver to:</strong> {d.customerName} ({d.customerPhone})<br />
                    {d.deliveryAddressSnapshot}
                  </div>
                  <div className="small text-muted mb-3">
                    Payment: {d.paymentMethod} ({d.paymentStatus}) &middot; Order Total: ₹{Number(d.orderTotalAmount).toFixed(2)} &middot; Earning: <strong className="text-success">₹{Number(d.deliveryFeeEarning).toFixed(2)}</strong>
                  </div>
                </div>

                <div className="d-flex flex-wrap gap-2 pt-2 border-top">
                  {d.status === 'ASSIGNED' && (
                    <button className="btn btn-success btn-sm" onClick={() => handleAccept(d.id)}>Accept Assignment</button>
                  )}
                  {(d.status === 'ASSIGNED' || d.status === 'ACCEPTED') && (
                    <button className="btn btn-primary btn-sm" onClick={() => handleStatus(d.id, 'OUT_FOR_DELIVERY')}>Confirm Pickup &amp; Start</button>
                  )}
                  {(d.status === 'OUT_FOR_DELIVERY' || d.status === 'PICKED_UP') && (
                    <button className="btn btn-orange btn-sm" onClick={() => handleStatus(d.id, 'DELIVERED')}>Mark Delivered</button>
                  )}
                  <Link to={`/delivery/details/${d.id}`} className="btn btn-outline-secondary btn-sm ms-auto">Details</Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
};

export default AssignedOrders;
