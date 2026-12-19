import React from 'react';
import { FaInbox } from 'react-icons/fa';

const EmptyState = ({ icon: Icon = FaInbox, title = 'Nothing here yet', message, action }) => (
  <div className="if-card p-5 text-center my-3">
    <div className="bg-orange-soft text-orange rounded-circle d-inline-flex align-items-center justify-content-center mb-3" style={{ width: 64, height: 64 }}>
      <Icon size={28} />
    </div>
    <h5 className="fw-bold">{title}</h5>
    {message && <p className="text-muted small mb-3">{message}</p>}
    {action}
  </div>
);

export default EmptyState;
