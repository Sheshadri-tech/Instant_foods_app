import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { extractErrorMessage } from '../../services/api';

const AddFood = () => {
  const navigate = useNavigate();
  const [restaurants, setRestaurants] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({
    restaurantId: '',
    categoryId: '',
    name: '',
    description: '',
    price: '',
    imageUrl: '',
    vegetarian: true,
    available: true,
    stockQuantity: 50,
    preparationTimeMinutes: 15,
    recommended: false
  });
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const load = async () => {
      const [rests, cats] = await Promise.all([
        restaurantService.getMyRestaurants(),
        foodService.getCategories()
      ]);
      setRestaurants(rests || []);
      setCategories(cats || []);
      setForm((prev) => ({
        ...prev,
        restaurantId: rests?.[0]?.id || '',
        categoryId: cats?.[0]?.id || ''
      }));
    };
    load();
  }, []);

  const handleUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const url = await foodService.uploadImage(file, 'foods');
      setForm((prev) => ({ ...prev, imageUrl: url }));
      toast.success('Image uploaded');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await foodService.createFood({
        ...form,
        restaurantId: Number(form.restaurantId),
        categoryId: Number(form.categoryId),
        price: Number(form.price)
      });
      toast.success('Food item added!');
      navigate('/restaurant/foods');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Add Food Item" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="if-card p-4" style={{ maxWidth: 780 }}>
        <form onSubmit={handleSubmit}>
          <div className="row g-3">
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Restaurant *</label>
              <select className="form-select" value={form.restaurantId} onChange={(e) => setForm({ ...form, restaurantId: e.target.value })} required>
                {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
              </select>
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Category *</label>
              <select className="form-select" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })} required>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div className="col-md-8">
              <label className="form-label small fw-semibold">Dish Name *</label>
              <input type="text" className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Price (₹) *</label>
              <input type="number" step="0.01" className="form-control" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required />
            </div>
            <div className="col-12">
              <label className="form-label small fw-semibold">Description</label>
              <textarea className="form-control" rows="2" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Stock Quantity *</label>
              <input type="number" className="form-control" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: Number(e.target.value) })} required />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Prep Time (mins)</label>
              <input type="number" className="form-control" value={form.preparationTimeMinutes} onChange={(e) => setForm({ ...form, preparationTimeMinutes: Number(e.target.value) })} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Food Image URL / Upload</label>
              <input type="text" className="form-control mb-1" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} placeholder="https://..." />
              <input type="file" className="form-control form-control-sm" accept="image/*" onChange={handleUpload} />
            </div>
            <div className="col-12 d-flex gap-4 mt-2">
              <div className="form-check">
                <input type="checkbox" className="form-check-input" id="isVeg" checked={form.vegetarian} onChange={(e) => setForm({ ...form, vegetarian: e.target.checked })} />
                <label className="form-check-label small" htmlFor="isVeg">Vegetarian</label>
              </div>
              <div className="form-check">
                <input type="checkbox" className="form-check-input" id="isAvail" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
                <label className="form-check-label small" htmlFor="isAvail">Available</label>
              </div>
              <div className="form-check">
                <input type="checkbox" className="form-check-input" id="isRec" checked={form.recommended} onChange={(e) => setForm({ ...form, recommended: e.target.checked })} />
                <label className="form-check-label small" htmlFor="isRec">Recommended</label>
              </div>
            </div>
          </div>

          <button type="submit" className="btn btn-orange mt-4 px-4" disabled={saving}>
            {saving ? 'Saving...' : 'Add Food Item'}
          </button>
        </form>
      </div>
    </DashboardLayout>
  );
};

export default AddFood;
