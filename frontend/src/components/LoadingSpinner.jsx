import React from 'react';

const LoadingSpinner = ({ message = 'Loading...' }) => (
  <div className="d-flex flex-column align-items-center justify-content-center py-5">
    <div className="spinner-border text-orange mb-2" role="status" />
    <span className="text-muted small">{message}</span>
  </div>
);

export default LoadingSpinner;
