import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { DELIVERY_NAV_ITEMS } from './DeliveryNav';
import { deliveryService } from '../../services/deliveryService';
import { extractErrorMessage } from '../../services/api';

const DeliveryProfile = () => {
  const [form, setForm] = useState({ vehicleType: '', vehicleNumber: '', licenseNumber: '', currentLocation: '' });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);
        const prof = await deliveryService.getProfile();
        setForm({
          vehicleType: prof.vehicleType || '',
          vehicleNumber: prof.vehicleNumber || '',
          licenseNumber: prof.licenseNumber || '',
          currentLocation: prof.currentLocation || ''
        });
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await deliveryService.updateProfile(form);
      toast.success('Vehicle & profile details updated!');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout portalTitle="Delivery Partner" pageTitle="Partner Profile" navItems={DELIVERY_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-4" style={{ maxWidth: 620 }}>
          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label small fw-semibold">Vehicle Type *</label>
              <select className="form-select" value={form.vehicleType} onChange={(e) => setForm({ ...form, vehicleType: e.target.value })} required>
                <option value="Motorcycle">Motorcycle</option>
                <option value="Scooter">Scooter</option>
                <option value="Bicycle">Bicycle</option>
                <option value="Car">Car</option>
              </select>
            </div>
            <div className="mb-3">
              <label className="form-label small fw-semibold">Vehicle Number *</label>
              <input type="text" className="form-control" value={form.vehicleNumber} onChange={(e) => setForm({ ...form, vehicleNumber: e.target.value })} required />
            </div>
            <div className="mb-3">
              <label className="form-label small fw-semibold">License Number *</label>
              <input type="text" className="form-control" value={form.licenseNumber} onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })} required />
            </div>
            <div className="mb-4">
              <label className="form-label small fw-semibold">Current Service Area / Location</label>
              <input type="text" className="form-control" value={form.currentLocation} onChange={(e) => setForm({ ...form, currentLocation: e.target.value })} />
            </div>
            <button type="submit" className="btn btn-orange" disabled={saving}>
              {saving ? 'Saving...' : 'Save Changes'}
            </button>
          </form>
        </div>
      )}
    </DashboardLayout>
  );
};

export default DeliveryProfile;
