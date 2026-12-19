import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const UserManagement = () => {
  const [roleFilter, setRoleFilter] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [partners, setPartners] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [usersRes, partnersRes] = await Promise.all([
        adminService.getUsers({ role: roleFilter || undefined, search: search || undefined, page, size: 15 }),
        adminService.getDeliveryPartners({ page: 0, size: 20 })
      ]);
      setData(usersRes || { content: [], totalPages: 0 });
      setPartners(partnersRes?.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [roleFilter, page]);

  const handleToggleActive = async (user) => {
    try {
      await adminService.updateUserStatus(user.id, !user.active);
      toast.success(`User ${!user.active ? 'activated' : 'deactivated'}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleVerifyPartner = async (partner) => {
    try {
      await adminService.verifyDeliveryPartner(partner.id, !partner.verified);
      toast.success('Delivery partner verification updated');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="User & Partner Management" navItems={ADMIN_NAV_ITEMS}>
      <div className="d-flex flex-wrap gap-2 mb-3">
        <select className="form-select" style={{ maxWidth: 220 }} value={roleFilter} onChange={(e) => { setPage(0); setRoleFilter(e.target.value); }}>
          <option value="">All Roles</option>
          <option value="CUSTOMER">Customers</option>
          <option value="RESTAURANT_OWNER">Restaurant Owners</option>
          <option value="DELIVERY_PARTNER">Delivery Partners</option>
        </select>
        <input
          type="text"
          className="form-control"
          style={{ maxWidth: 260 }}
          placeholder="Search name or email..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <button className="btn btn-orange btn-sm px-3" onClick={() => { setPage(0); load(); }}>Search</button>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <>
          <div className="if-card p-3 mb-4">
            <h6 className="fw-bold mb-3">Platform Users</h6>
            <div className="table-responsive">
              <table className="table align-middle mb-0">
                <thead>
                  <tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Status</th><th>Action</th></tr>
                </thead>
                <tbody>
                  {data.content.map((u) => (
                    <tr key={u.id}>
                      <td className="fw-semibold">{u.fullName}</td>
                      <td className="small">{u.email}</td>
                      <td className="small">{u.phone}</td>
                      <td><span className="badge bg-dark">{u.role}</span></td>
                      <td><span className={`badge ${u.active ? 'bg-success' : 'bg-danger'}`}>{u.active ? 'Active' : 'Inactive'}</span></td>
                      <td>
                        {u.role !== 'ADMIN' && (
                          <button className={`btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}`} onClick={() => handleToggleActive(u)}>
                            {u.active ? 'Deactivate' : 'Activate'}
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
          </div>

          <div className="if-card p-3">
            <h6 className="fw-bold mb-3">Delivery Partners Verification</h6>
            <div className="table-responsive">
              <table className="table align-middle mb-0">
                <thead>
                  <tr><th>Name</th><th>Vehicle</th><th>License</th><th>Deliveries</th><th>Verified</th><th>Action</th></tr>
                </thead>
                <tbody>
                  {partners.map((p) => (
                    <tr key={p.id}>
                      <td className="fw-semibold">{p.fullName}</td>
                      <td className="small">{p.vehicleType} ({p.vehicleNumber})</td>
                      <td className="small">{p.licenseNumber}</td>
                      <td>{p.completedDeliveries}</td>
                      <td><span className={`badge ${p.verified ? 'bg-success' : 'bg-warning text-dark'}`}>{p.verified ? 'Verified' : 'Unverified'}</span></td>
                      <td>
                        <button className="btn btn-sm btn-outline-orange" onClick={() => handleVerifyPartner(p)}>
                          {p.verified ? 'Revoke' : 'Verify'}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
};

export default UserManagement;
