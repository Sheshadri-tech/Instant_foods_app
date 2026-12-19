import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { extractErrorMessage } from '../../services/api';

const EMPTY = {
  code: '',
  description: '',
  discountType: 'PERCENTAGE',
  discountValue: 15,
  minOrderAmount: 199,
  maxDiscountAmount: 100,
  startDate: new Date().toISOString().slice(0, 16),
  expirationDate: new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 16),
  usageLimit: 500,
  perCustomerLimit: 1,
  active: true
};

const CouponManagement = () => {
  const [coupons, setCoupons] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const list = await adminService.getCoupons();
      setCoupons(list || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await adminService.createCoupon({
        ...form,
        startDate: `${form.startDate}:00`,
        expirationDate: `${form.expirationDate}:00`
      });
      toast.success('Coupon created!');
      setForm(EMPTY);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleDeactivate = async (id) => {
    try {
      await adminService.deleteCoupon(id);
      toast.info('Coupon deactivated');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Coupon & Discount Management" navItems={ADMIN_NAV_ITEMS}>
      <div className="row g-4">
        <div className="col-lg-5">
          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Create Coupon</h6>
            <form onSubmit={handleSubmit}>
              <div className="row g-2">
                <div className="col-6">
                  <label className="form-label small fw-semibold">Code *</label>
                  <input type="text" className="form-control" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} required />
                </div>
                <div className="col-6">
                  <label className="form-label small fw-semibold">Type *</label>
                  <select className="form-select" value={form.discountType} onChange={(e) => setForm({ ...form, discountType: e.target.value })}>
                    <option value="PERCENTAGE">Percentage</option>
                    <option value="FIXED">Fixed Amount</option>
                  </select>
                </div>
                <div className="col-12">
                  <label className="form-label small fw-semibold">Description</label>
                  <input type="text" className="form-control" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
                </div>
                <div className="col-4">
                  <label className="form-label small fw-semibold">Value *</label>
                  <input type="number" className="form-control" value={form.discountValue} onChange={(e) => setForm({ ...form, discountValue: Number(e.target.value) })} required />
                </div>
                <div className="col-4">
                  <label className="form-label small fw-semibold">Min Order</label>
                  <input type="number" className="form-control" value={form.minOrderAmount} onChange={(e) => setForm({ ...form, minOrderAmount: Number(e.target.value) })} />
                </div>
                <div className="col-4">
                  <label className="form-label small fw-semibold">Max Cap</label>
                  <input type="number" className="form-control" value={form.maxDiscountAmount} onChange={(e) => setForm({ ...form, maxDiscountAmount: Number(e.target.value) })} />
                </div>
                <div className="col-6">
                  <label className="form-label small fw-semibold">Start</label>
                  <input type="datetime-local" className="form-control" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} required />
                </div>
                <div className="col-6">
                  <label className="form-label small fw-semibold">Expires</label>
                  <input type="datetime-local" className="form-control" value={form.expirationDate} onChange={(e) => setForm({ ...form, expirationDate: e.target.value })} required />
                </div>
              </div>
              <button type="submit" className="btn btn-orange w-100 mt-3">Create Coupon</button>
            </form>
          </div>
        </div>

        <div className="col-lg-7">
          {loading ? (
            <LoadingSpinner />
          ) : (
            <div className="if-card p-3">
              <div className="table-responsive">
                <table className="table align-middle mb-0">
                  <thead>
                    <tr><th>Code</th><th>Discount</th><th>Min</th><th>Usage</th><th>Status</th><th>Action</th></tr>
                  </thead>
                  <tbody>
                    {coupons.map((c) => (
                      <tr key={c.id}>
                        <td className="fw-bold text-orange">{c.code}</td>
                        <td className="small">{c.discountType === 'PERCENTAGE' ? `${c.discountValue}%` : `₹${c.discountValue}`}</td>
                        <td className="small">₹{c.minOrderAmount}</td>
                        <td className="small">{c.usedCount}/{c.usageLimit}</td>
                        <td><span className={`badge ${c.active ? 'bg-success' : 'bg-secondary'}`}>{c.active ? 'Active' : 'Inactive'}</span></td>
                        <td>
                          {c.active && (
                            <button className="btn btn-sm btn-outline-danger" onClick={() => handleDeactivate(c.id)}>Disable</button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      </div>
    </DashboardLayout>
  );
};

export default CouponManagement;
