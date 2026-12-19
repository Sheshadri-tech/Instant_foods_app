import React from 'react';
import { Link } from 'react-router-dom';
import { FaReceipt, FaArrowRight } from 'react-icons/fa';

const STATUS_BADGE = {
  ORDER_PLACED: 'bg-warning text-dark',
  ORDER_CONFIRMED: 'bg-info text-dark',
  PREPARING: 'bg-primary',
  READY_FOR_PICKUP: 'bg-indigo text-white bg-primary',
  OUT_FOR_DELIVERY: 'bg-orange text-white',
  DELIVERED: 'bg-success',
  CANCELLED: 'bg-secondary',
  REJECTED: 'bg-danger'
};

const OrderCard = ({ order }) => {
  return (
    <div className="if-card p-4 mb-3">
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3">
        <div>
          <div className="d-flex align-items-center gap-2">
            <FaReceipt className="text-orange" />
            <span className="fw-bold">{order.orderNumber}</span>
            <span className={`badge rounded-pill ${STATUS_BADGE[order.status] || 'bg-secondary'}`}>
              {order.status.replaceAll('_', ' ')}
            </span>
          </div>
          <div className="text-muted small mt-1">
            {order.restaurantName} &middot; {new Date(order.createdAt).toLocaleString()}
          </div>
        </div>
        <div className="text-end">
          <div className="fw-bold fs-5">₹{Number(order.totalAmount).toFixed(2)}</div>
          <div className="small text-muted">
            {order.paymentMethod} &middot; <span className="fw-semibold">{order.paymentStatus}</span>
          </div>
        </div>
      </div>

      <div className="small text-muted mb-3">
        {order.items?.map((i) => `${i.quantity}x ${i.foodNameSnapshot}`).join(', ')}
      </div>

      <div className="d-flex justify-content-between align-items-center pt-2 border-top">
        <span className="small text-muted text-truncate" style={{ maxWidth: '65%' }}>
          Deliver to: {order.deliveryAddressSnapshot}
        </span>
        <Link to={`/orders/${order.id}`} className="btn btn-outline-orange btn-sm px-3 d-inline-flex align-items-center gap-2">
          Track / Details <FaArrowRight size={12} />
        </Link>
      </div>
    </div>
  );
};

export default OrderCard;
