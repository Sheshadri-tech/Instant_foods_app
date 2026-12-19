import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const ReviewManagement = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await adminService.getReviews({ page, size: 15 });
      setData(res || { content: [], totalPages: 0 });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleModerate = async (review, approved) => {
    try {
      await adminService.moderateReview(review.id, { approved, adminReply: review.adminReply });
      toast.success(`Review ${approved ? 'approved' : 'hidden'}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Review Moderation" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Restaurant</th><th>Customer</th><th>Rating</th><th>Comment</th><th>Visible</th><th>Action</th></tr>
              </thead>
              <tbody>
                {data.content.map((r) => (
                  <tr key={r.id}>
                    <td className="fw-semibold">{r.restaurantName}</td>
                    <td className="small">{r.customerName}</td>
                    <td><span className="badge bg-success">{r.rating} ★</span></td>
                    <td className="small">{r.comment}</td>
                    <td><span className={`badge ${r.approved ? 'bg-success' : 'bg-secondary'}`}>{r.approved ? 'Visible' : 'Hidden'}</span></td>
                    <td>
                      <button className="btn btn-sm btn-outline-orange" onClick={() => handleModerate(r, !r.approved)}>
                        {r.approved ? 'Hide' : 'Approve'}
                      </button>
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

export default ReviewManagement;
