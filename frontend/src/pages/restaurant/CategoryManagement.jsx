import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { extractErrorMessage } from '../../services/api';

const CategoryManagement = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedRestId, setSelectedRestId] = useState('');
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ name: '', description: '', displayOrder: 0 });

  const load = async (restId) => {
    const cats = await foodService.getCategories(restId || undefined);
    setCategories(cats || []);
  };

  useEffect(() => {
    const init = async () => {
      const list = await restaurantService.getMyRestaurants();
      setRestaurants(list || []);
      const firstId = list?.[0]?.id || '';
      setSelectedRestId(firstId);
      await load(firstId);
    };
    init();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!selectedRestId) {
      toast.error('Create a restaurant first');
      return;
    }
    try {
      await foodService.createCategory({ ...form, restaurantId: Number(selectedRestId), active: true });
      setForm({ name: '', description: '', displayOrder: 0 });
      toast.success('Category added!');
      await load(selectedRestId);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleDelete = async (id) => {
    try {
      await foodService.deleteCategory(id);
      toast.info('Category removed');
      await load(selectedRestId);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Category Management" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="row g-4">
        <div className="col-lg-5">
          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Create Restaurant Category</h6>
            <form onSubmit={handleCreate}>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Restaurant</label>
                <select className="form-select" value={selectedRestId} onChange={(e) => { setSelectedRestId(e.target.value); load(e.target.value); }}>
                  {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Category Name *</label>
                <input type="text" className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Description</label>
                <input type="text" className="form-control" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              </div>
              <button type="submit" className="btn btn-orange w-100">Add Category</button>
            </form>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Available Categories</h6>
            <ul className="list-group list-group-flush">
              {categories.map((c) => (
                <li className="list-group-item d-flex justify-content-between align-items-center px-0" key={c.id}>
                  <div>
                    <div className="fw-semibold">{c.name}</div>
                    <small className="text-muted">{c.restaurantName} &middot; {c.description}</small>
                  </div>
                  {c.restaurantId && (
                    <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(c.id)}>Delete</button>
                  )}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default CategoryManagement;
