import React from 'react';

const SkeletonLoader = ({ count = 4, colClass = 'col-md-6 col-lg-3' }) => (
  <div className="row g-4">
    {Array.from({ length: count }).map((_, idx) => (
      <div className={colClass} key={idx}>
        <div className="if-card p-3">
          <div className="if-skeleton mb-3" style={{ height: 170 }} />
          <div className="if-skeleton mb-2" style={{ height: 18, width: '75%' }} />
          <div className="if-skeleton mb-3" style={{ height: 14, width: '50%' }} />
          <div className="if-skeleton" style={{ height: 34 }} />
        </div>
      </div>
    ))}
  </div>
);

export default SkeletonLoader;
