import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const RestaurantApprovals = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await adminService.getRestaurants({ status: 'PENDING', page: 0, size: 50 });
      setRestaurants(res?.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleDecision = async (id, status) => {
    try {
      await adminService.updateRestaurantApproval(id, status);
      toast.success(`Restaurant ${status.toLowerCase()}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Pending Restaurant Approvals" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : restaurants.length === 0 ? (
        <div className="if-card p-5 text-center text-muted">No pending restaurant approvals right now.</div>
      ) : (
        <div className="row g-3">
          {restaurants.map((r) => (
            <div className="col-md-6" key={r.id}>
              <div className="if-card p-4">
                <h5 className="fw-bold mb-1">{r.name}</h5>
                <div className="small text-orange fw-semibold mb-2">{r.cuisineType}</div>
                <div className="small text-muted mb-3">
                  Owner: {r.ownerName} &middot; Phone: {r.phone}<br />
                  {r.address}, {r.city}, {r.state} - {r.postalCode}
                </div>
                <div className="d-flex gap-2">
                  <button className="btn btn-success btn-sm" onClick={() => handleDecision(r.id, 'APPROVED')}>Approve Restaurant</button>
                  <button className="btn btn-danger btn-sm" onClick={() => handleDecision(r.id, 'REJECTED')}>Reject</button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
};

export default RestaurantApprovals;
