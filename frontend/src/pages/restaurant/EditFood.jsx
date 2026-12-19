import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { foodService } from '../../services/foodService';
import { extractErrorMessage } from '../../services/api';

const EditFood = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    const load = async () => {
      const [food, cats] = await Promise.all([
        foodService.getFoodById(id),
        foodService.getCategories()
      ]);
      setCategories(cats || []);
      setForm({
        restaurantId: food.restaurantId,
        categoryId: food.categoryId,
        name: food.name,
        description: food.description || '',
        price: food.price,
        imageUrl: food.imageUrl || '',
        vegetarian: food.vegetarian,
        available: food.available,
        stockQuantity: food.stockQuantity,
        preparationTimeMinutes: food.preparationTimeMinutes,
        recommended: food.recommended
      });
    };
    load();
  }, [id]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await foodService.updateFood(id, {
        ...form,
        categoryId: Number(form.categoryId),
        price: Number(form.price)
      });
      toast.success('Food item updated!');
      navigate('/restaurant/foods');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Edit Food Item" navItems={RESTAURANT_NAV_ITEMS}>
      {!form ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-4" style={{ maxWidth: 780 }}>
          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Category *</label>
                <select className="form-select" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })} required>
                  {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="col-md-6">
                <label className="form-label small fw-semibold">Price (₹) *</label>
                <input type="number" step="0.01" className="form-control" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required />
              </div>
              <div className="col-12">
                <label className="form-label small fw-semibold">Dish Name *</label>
                <input type="text" className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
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
                <label className="form-label small fw-semibold">Image URL</label>
                <input type="text" className="form-control" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} />
              </div>
              <div className="col-12 d-flex gap-4">
                <div className="form-check">
                  <input type="checkbox" className="form-check-input" id="editVeg" checked={form.vegetarian} onChange={(e) => setForm({ ...form, vegetarian: e.target.checked })} />
                  <label className="form-check-label small" htmlFor="editVeg">Vegetarian</label>
                </div>
                <div className="form-check">
                  <input type="checkbox" className="form-check-input" id="editAvail" checked={form.available} onChange={(e) => setForm({ ...form, available: e.target.checked })} />
                  <label className="form-check-label small" htmlFor="editAvail">Available</label>
                </div>
                <div className="form-check">
                  <input type="checkbox" className="form-check-input" id="editRec" checked={form.recommended} onChange={(e) => setForm({ ...form, recommended: e.target.checked })} />
                  <label className="form-check-label small" htmlFor="editRec">Recommended</label>
                </div>
              </div>
            </div>
            <button type="submit" className="btn btn-orange mt-4 px-4" disabled={saving}>
              {saving ? 'Updating...' : 'Save Changes'}
            </button>
          </form>
        </div>
      )}
    </DashboardLayout>
  );
};

export default EditFood;
