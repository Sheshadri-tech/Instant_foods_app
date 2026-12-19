import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const RestaurantManagement = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await adminService.getRestaurants({ page, size: 15 });
      setData(res || { content: [], totalPages: 0 });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleApproval = async (id, approvalStatus) => {
    try {
      await adminService.updateRestaurantApproval(id, approvalStatus);
      toast.success(`Restaurant ${approvalStatus}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Restaurant Management" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Restaurant</th><th>Owner</th><th>Cuisine</th><th>City</th><th>Rating</th><th>Approval</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {data.content.map((r) => (
                  <tr key={r.id}>
                    <td className="fw-bold">{r.name}</td>
                    <td className="small">{r.ownerName}</td>
                    <td className="small">{r.cuisineType}</td>
                    <td className="small">{r.city}</td>
                    <td>{Number(r.averageRating || 0).toFixed(1)}</td>
                    <td><span className={`badge ${r.approvalStatus === 'APPROVED' ? 'bg-success' : r.approvalStatus === 'PENDING' ? 'bg-warning text-dark' : 'bg-danger'}`}>{r.approvalStatus}</span></td>
                    <td>
                      <div className="d-flex gap-1">
                        {r.approvalStatus !== 'APPROVED' && (
                          <button className="btn btn-sm btn-success" onClick={() => handleApproval(r.id, 'APPROVED')}>Approve</button>
                        )}
                        {r.approvalStatus !== 'REJECTED' && (
                          <button className="btn btn-sm btn-outline-danger" onClick={() => handleApproval(r.id, 'REJECTED')}>Reject</button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
        </div>
      )}
    </DashboardLayout>
  );
};

export default RestaurantManagement;
