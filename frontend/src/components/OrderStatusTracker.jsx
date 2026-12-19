import React from 'react';
import { FaCheck, FaUtensils, FaBoxOpen, FaMotorcycle, FaHome, FaTimesCircle } from 'react-icons/fa';

const STEPS = [
  { key: 'ORDER_PLACED', label: 'Order Placed', icon: FaCheck },
  { key: 'ORDER_CONFIRMED', label: 'Confirmed', icon: FaCheck },
  { key: 'PREPARING', label: 'Preparing', icon: FaUtensils },
  { key: 'READY_FOR_PICKUP', label: 'Ready', icon: FaBoxOpen },
  { key: 'OUT_FOR_DELIVERY', label: 'On the Way', icon: FaMotorcycle },
  { key: 'DELIVERED', label: 'Delivered', icon: FaHome }
];

const OrderStatusTracker = ({ status, rejectionReason, cancellationReason }) => {
  if (status === 'CANCELLED' || status === 'REJECTED') {
    return (
      <div className="alert alert-danger d-flex align-items-center gap-3 rounded-4 p-4">
        <FaTimesCircle size={28} />
        <div>
          <h6 className="fw-bold mb-1">Order {status === 'CANCELLED' ? 'Cancelled' : 'Rejected'}</h6>
          <div className="small mb-0">
            {rejectionReason || cancellationReason || 'This order was closed.'}
          </div>
        </div>
      </div>
    );
  }

  const currentIdx = STEPS.findIndex((s) => s.key === status);

  return (
    <div className="if-card p-4">
      <h6 className="fw-bold mb-4">Live Order Progress</h6>
      <div className="d-flex justify-content-between align-items-start flex-wrap gap-2">
        {STEPS.map((step, idx) => {
          const Icon = step.icon;
          const isCompleted = idx < currentIdx;
          const isCurrent = idx === currentIdx;
          return (
            <div
              key={step.key}
              className={`if-tracker-step ${isCompleted ? 'completed' : ''} ${isCurrent ? 'current' : ''}`}
            >
              <div className="if-tracker-dot mb-2">
                <Icon size={14} />
              </div>
              <div className={`small fw-semibold ${isCurrent || isCompleted ? 'text-dark' : 'text-muted'}`}>
                {step.label}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default OrderStatusTracker;
