import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { extractErrorMessage, resolveImageUrl } from '../../services/api';

const EMPTY = {
  name: '',
  description: '',
  cuisineType: '',
  phone: '',
  email: '',
  address: '',
  city: '',
  state: '',
  postalCode: '',
  imageUrl: '',
  openingTime: '09:00',
  closingTime: '23:00',
  deliveryFee: 30,
  minOrderAmount: 149,
  avgPrepTimeMinutes: 25,
  isOpen: true
};

const RestaurantProfile = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedId, setSelectedId] = useState('NEW');
  const [form, setForm] = useState(EMPTY);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const load = async () => {
    try {
      setLoading(true);
      const list = await restaurantService.getMyRestaurants();
      setRestaurants(list || []);
      if (list?.length > 0) {
        selectRestaurant(list[0]);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const selectRestaurant = (r) => {
    setSelectedId(r.id);
    setForm({
      name: r.name || '',
      description: r.description || '',
      cuisineType: r.cuisineType || '',
      phone: r.phone || '',
      email: r.email || '',
      address: r.address || '',
      city: r.city || '',
      state: r.state || '',
      postalCode: r.postalCode || '',
      imageUrl: r.imageUrl || '',
      openingTime: (r.openingTime || '09:00:00').slice(0, 5),
      closingTime: (r.closingTime || '23:00:00').slice(0, 5),
      deliveryFee: r.deliveryFee ?? 30,
      minOrderAmount: r.minOrderAmount ?? 149,
      avgPrepTimeMinutes: r.avgPrepTimeMinutes ?? 25,
      isOpen: r.open
    });
  };

  const handleImageUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const url = await foodService.uploadImage(file, 'restaurants');
      setForm((prev) => ({ ...prev, imageUrl: url }));
      toast.success('Image uploaded');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleToggleOpen = async () => {
    if (selectedId === 'NEW') return;
    try {
      const updated = await restaurantService.toggleAvailability(selectedId, !form.isOpen);
      setForm((prev) => ({ ...prev, isOpen: updated.open }));
      toast.success(`Restaurant is now ${updated.open ? 'Open' : 'Closed'}`);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        openingTime: form.openingTime.length === 5 ? `${form.openingTime}:00` : form.openingTime,
        closingTime: form.closingTime.length === 5 ? `${form.closingTime}:00` : form.closingTime
      };
      if (selectedId === 'NEW') {
        await restaurantService.create(payload);
        toast.success('Restaurant created and submitted for admin approval!');
      } else {
        await restaurantService.update(selectedId, payload);
        toast.success('Restaurant profile updated!');
      }
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const current = restaurants.find((r) => r.id === selectedId);

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Restaurant Profile" navItems={RESTAURANT_NAV_ITEMS}>
      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-4">
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
            <div className="d-flex align-items-center gap-2">
              <select
                className="form-select"
                style={{ maxWidth: 260 }}
                value={selectedId}
                onChange={(e) => {
                  const val = e.target.value;
                  if (val === 'NEW') {
                    setSelectedId('NEW');
                    setForm(EMPTY);
                  } else {
                    const found = restaurants.find((r) => r.id === Number(val));
                    if (found) selectRestaurant(found);
                  }
                }}
              >
                {restaurants.map((r) => (
                  <option key={r.id} value={r.id}>{r.name}</option>
                ))}
                <option value="NEW">+ Add New Restaurant</option>
              </select>
              {current && (
                <span className={`badge ${current.approvalStatus === 'APPROVED' ? 'bg-success' : 'bg-warning text-dark'}`}>
                  Approval: {current.approvalStatus}
                </span>
              )}
            </div>

            {selectedId !== 'NEW' && (
              <button
                type="button"
                className={`btn btn-sm ${form.isOpen ? 'btn-success' : 'btn-secondary'}`}
                onClick={handleToggleOpen}
              >
                Status: {form.isOpen ? 'Open (Click to Close)' : 'Closed (Click to Open)'}
              </button>
            )}
          </div>

          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Restaurant Name *</label>
                <input type="text" className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Cuisine Type *</label>
                <input type="text" className="form-control" value={form.cuisineType} onChange={(e) => setForm({ ...form, cuisineType: e.target.value })} placeholder="Indian, Chinese, Pizza" required />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Description</label>
                <textarea className="form-control" rows="2" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Phone *</label>
                <input type="text" className="form-control" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} required />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Email</label>
                <input type="email" className="form-control" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">Avg Prep Time (mins)</label>
                <input type="number" className="form-control" value={form.avgPrepTimeMinutes} onChange={(e) => setForm({ ...form, avgPrepTimeMinutes: Number(e.target.value) })} />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Street Address *</label>
                <input type="text" className="form-control" value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} required />
              </div>
              <div className="col-md-2">
                <label className="form-label small fw-semibold">City *</label>
                <input type="text" className="form-control" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} required />
              </div>
              <div className="col-md-2">
                <label className="form-label small fw-semibold">State *</label>
                <input type="text" className="form-control" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} required />
              </div>
              <div className="col-md-2">
                <label className="form-label small fw-semibold">Postal Code *</label>
                <input type="text" className="form-control" value={form.postalCode} onChange={(e) => setForm({ ...form, postalCode: e.target.value })} required />
              </div>
              <div className="col-md-3">
                <label className="form-label small fw-semibold">Opening Time *</label>
                <input type="time" className="form-control" value={form.openingTime} onChange={(e) => setForm({ ...form, openingTime: e.target.value })} required />
              </div>
              <div className="col-md-3">
                <label className="form-label small fw-semibold">Closing Time *</label>
                <input type="time" className="form-control" value={form.closingTime} onChange={(e) => setForm({ ...form, closingTime: e.target.value })} required />
              </div>
              <div className="col-md-3">
                <label className="form-label small fw-semibold">Delivery Fee (₹) *</label>
                <input type="number" step="0.01" className="form-control" value={form.deliveryFee} onChange={(e) => setForm({ ...form, deliveryFee: Number(e.target.value) })} required />
              </div>
              <div className="col-md-3">
                <label className="form-label small fw-semibold">Min Order (₹) *</label>
                <input type="number" step="0.01" className="form-control" value={form.minOrderAmount} onChange={(e) => setForm({ ...form, minOrderAmount: Number(e.target.value) })} required />
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Image URL or Upload</label>
                <input type="text" className="form-control mb-2" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} placeholder="https://... or upload below" />
                <input type="file" className="form-control form-control-sm" accept="image/*" onChange={handleImageUpload} />
              </div>
              {form.imageUrl && (
                <div className="col-md-6">
                  <img src={resolveImageUrl(form.imageUrl)} alt="Preview" className="rounded-3" style={{ height: 100, objectFit: 'cover' }} />
                </div>
              )}
            </div>

            <button type="submit" className="btn btn-orange mt-4 px-4" disabled={saving}>
              {saving ? 'Saving...' : selectedId === 'NEW' ? 'Create Restaurant' : 'Update Restaurant'}
            </button>
          </form>
        </div>
      )}
    </DashboardLayout>
  );
};

export default RestaurantProfile;
