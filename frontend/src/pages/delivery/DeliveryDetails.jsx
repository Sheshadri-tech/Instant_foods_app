import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';
import { extractErrorMessage } from '../../services/api';

const DeliveryDetails = () => {
  const { id } = useParams();
  const [delivery, setDelivery] = useState(null);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    try {
      setLoading(true);
      const data = await deliveryService.getById(id);
      setDelivery(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [id]);

  const handleAction = async (status) => {
    try {
      await deliveryService.updateStatus(id, status);
      toast.success(`Status updated to ${status}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="Delivery Details" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : !delivery ? (
        <div className="alert alert-danger">Delivery not found.</div>
      ) : (
        <div className="if-card p-4" style={{ maxWidth: 700 }}>
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h5 className="fw-bold mb-0">{delivery.orderNumber}</h5>
            <span className="badge bg-orange">{delivery.status.replaceAll('_', ' ')}</span>
          </div>
          <p className="small mb-2"><strong>Pickup Restaurant:</strong> {delivery.restaurantName}, {delivery.restaurantAddress} ({delivery.restaurantPhone})</p>
          <p className="small mb-2"><strong>Customer:</strong> {delivery.customerName} ({delivery.customerPhone})</p>
          <p className="small mb-3"><strong>Dropoff Address:</strong> {delivery.deliveryAddressSnapshot}</p>
          <p className="small mb-3"><strong>Payment:</strong> {delivery.paymentMethod} ({delivery.paymentStatus}) &middot; Amount: ₹{Number(delivery.orderTotalAmount).toFixed(2)}</p>

          <div className="d-flex gap-2">
            {(delivery.status === 'ASSIGNED' || delivery.status === 'ACCEPTED') && (
              <button className="btn btn-primary" onClick={() => handleAction('OUT_FOR_DELIVERY')}>Confirm Pickup</button>
            )}
            {delivery.status === 'OUT_FOR_DELIVERY' && (
              <button className="btn btn-success" onClick={() => handleAction('DELIVERED')}>Mark Delivered</button>
            )}
          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default DeliveryDetails;
