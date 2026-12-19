import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import Pagination from '../../components/Pagination';
import { ADMIN_NAV_ITEMS } from './AdminNav';
import { adminService } from '../../services/adminService';
import { foodService } from '../../services/foodService';
import { extractErrorMessage } from '../../services/api';

const AdminFoodManagement = () => {
  const [page, setPage] = useState(0);
  const [foods, setFoods] = useState({ content: [], totalPages: 0 });
  const [categories, setCategories] = useState([]);
  const [catForm, setCatForm] = useState({ name: '', description: '', imageUrl: '' });
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [foodRes, catRes] = await Promise.all([
        adminService.getFoods({ page, size: 15 }),
        foodService.getCategories()
      ]);
      setFoods(foodRes || { content: [], totalPages: 0 });
      setCategories(catRes || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleCreateCategory = async (e) => {
    e.preventDefault();
    try {
      await foodService.createCategory({ ...catForm, active: true });
      setCatForm({ name: '', description: '', imageUrl: '' });
      toast.success('Global category added');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleDeleteFood = async (id) => {
    try {
      await foodService.deleteFood(id);
      toast.info('Food item removed');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Platform Admin" pageTitle="Foods & Categories" navItems={ADMIN_NAV_ITEMS}>
      <div className="row g-4 mb-4">
        <div className="col-lg-5">
          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Add Global Category</h6>
            <form onSubmit={handleCreateCategory}>
              <input type="text" className="form-control mb-2" placeholder="Category Name" value={catForm.name} onChange={(e) => setCatForm({ ...catForm, name: e.target.value })} required />
              <input type="text" className="form-control mb-2" placeholder="Description" value={catForm.description} onChange={(e) => setCatForm({ ...catForm, description: e.target.value })} />
              <input type="text" className="form-control mb-3" placeholder="Image URL" value={catForm.imageUrl} onChange={(e) => setCatForm({ ...catForm, imageUrl: e.target.value })} />
              <button type="submit" className="btn btn-orange btn-sm">Add Category</button>
            </form>
          </div>
        </div>
        <div className="col-lg-7">
          <div className="if-card p-4">
            <h6 className="fw-bold mb-3">Active Categories ({categories.length})</h6>
            <div className="d-flex flex-wrap gap-2">
              {categories.map((c) => (
                <span className="badge bg-light text-dark border px-3 py-2" key={c.id}>{c.name}</span>
              ))}
            </div>
          </div>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <h6 className="fw-bold mb-3">All Platform Food Items</h6>
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr><th>Food Item</th><th>Restaurant</th><th>Category</th><th>Price</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                {foods.content.map((f) => (
                  <tr key={f.id}>
                    <td className="fw-semibold">{f.name}</td>
                    <td className="small">{f.restaurantName}</td>
                    <td className="small">{f.categoryName}</td>
                    <td>₹{Number(f.price).toFixed(2)}</td>
                    <td><span className={`badge ${f.available ? 'bg-success' : 'bg-secondary'}`}>{f.available ? 'Available' : 'Unavailable'}</span></td>
                    <td><button className="btn btn-sm btn-outline-danger" onClick={() => handleDeleteFood(f.id)}>Remove</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={foods.totalPages} onPageChange={setPage} />
        </div>
      )}
    </DashboardLayout>
  );
};

export default AdminFoodManagement;
