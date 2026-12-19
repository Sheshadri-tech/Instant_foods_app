import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const ComplaintManagement = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [responses, setResponses] = useState({});
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const res = await adminService.getComplaints({ page, size: 15 });
      setData(res || { content: [], totalPages: 0 });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleResolve = async (id, status) => {
    try {
      await adminService.updateComplaint(id, {
        status,
        adminResponse: responses[id] || 'Reviewed by platform support.'
      });
      toast.success('Complaint updated');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Complaint Management" navItems={ADMIN_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : data.content.length === 0 ? (
        <div className="if-card p-5 text-center text-muted">No support complaints filed.</div>
      ) : (
        <div className="row g-3">
          {data.content.map((c) => (
            <div className="col-lg-6" key={c.id}>
              <div className="if-card p-4">
                <div className="d-flex justify-content-between align-items-center mb-2">
                  <span className="fw-bold">{c.subject}</span>
                  <span className="badge bg-orange">{c.status}</span>
                </div>
                <div className="small text-muted mb-2">
                  By: {c.userName} ({c.userEmail}) {c.orderNumber ? `· Order ${c.orderNumber}` : ''}
                </div>
                <p className="small mb-3">{c.description}</p>
                <input
                  type="text"
                  className="form-control form-control-sm mb-2"
                  placeholder="Admin response..."
                  value={responses[c.id] ?? c.adminResponse ?? ''}
                  onChange={(e) => setResponses({ ...responses, [c.id]: e.target.value })}
                />
                <div className="d-flex gap-2">
                  <button className="btn btn-sm btn-primary" onClick={() => handleResolve(c.id, 'IN_PROGRESS')}>In Progress</button>
                  <button className="btn btn-sm btn-success" onClick={() => handleResolve(c.id, 'RESOLVED')}>Mark Resolved</button>
                </div>
              </div>
            </div>
          ))}
          <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
        </div>
      )}
    </DashboardLayout>
  );
};

export default ComplaintManagement;
