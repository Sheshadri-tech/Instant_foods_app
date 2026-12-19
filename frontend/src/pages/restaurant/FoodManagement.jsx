import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaPlus, FaEdit, FaTrash } from 'react-icons/fa';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { extractErrorMessage, resolveImageUrl } from '../../services/api';

const FoodManagement = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedRestId, setSelectedRestId] = useState(null);
  const [foods, setFoods] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const init = async () => {
      try {
        setLoading(true);
        const list = await restaurantService.getMyRestaurants();
        setRestaurants(list || []);
        if (list?.length > 0) setSelectedRestId(list[0].id);
      } finally {
        setLoading(false);
      }
    };
    init();
  }, []);

  const loadFoods = async (restId) => {
    if (!restId) return;
    const res = await foodService.searchFoods({ restaurantId: restId, includeUnapproved: true, page: 0, size: 100 });
    setFoods(res?.content || []);
  };

  useEffect(() => {
    if (selectedRestId) loadFoods(selectedRestId);
  }, [selectedRestId]);

  const handleToggleAvailability = async (food) => {
    try {
      await foodService.toggleAvailability(food.id, !food.available);
      toast.success(`Updated availability for ${food.name}`);
      await loadFoods(selectedRestId);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleDelete = async (id) => {
    try {
      await foodService.deleteFood(id);
      toast.info('Food item removed');
      await loadFoods(selectedRestId);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Food Menu Management" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <select
          className="form-select"
          style={{ maxWidth: 280 }}
          value={selectedRestId || ''}
          onChange={(e) => setSelectedRestId(Number(e.target.value))}
        >
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>

        <Link to="/restaurant/foods/add" className="btn btn-orange d-flex align-items-center gap-2">
          <FaPlus /> Add Food Item
        </Link>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <div className="if-card p-3">
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr>
                  <th>Item</th>
                  <th>Category</th>
                  <th>Price</th>
                  <th>Stock</th>
                  <th>Available</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {foods.map((f) => (
                  <tr key={f.id}>
                    <td>
                      <div className="d-flex align-items-center gap-2">
                        <img src={resolveImageUrl(f.imageUrl)} alt={f.name} className="rounded" style={{ width: 44, height: 44, objectFit: 'cover' }} />
                        <div>
                          <div className="fw-bold small">{f.name}</div>
                          <span className={`if-badge-veg ${f.vegetarian ? 'veg' : 'non-veg'}`}>{f.vegetarian ? 'VEG' : 'NON-VEG'}</span>
                        </div>
                      </div>
                    </td>
                    <td className="small">{f.categoryName}</td>
                    <td className="fw-semibold">₹{Number(f.price).toFixed(2)}</td>
                    <td className="small">{f.stockQuantity}</td>
                    <td>
                      <button
                        className={`btn btn-sm ${f.available ? 'btn-success' : 'btn-secondary'}`}
                        onClick={() => handleToggleAvailability(f)}
                      >
                        {f.available ? 'In Stock' : 'Unavailable'}
                      </button>
                    </td>
                    <td>
                      <div className="d-flex gap-2">
                        <Link to={`/restaurant/foods/edit/${f.id}`} className="btn btn-sm btn-outline-secondary">
                          <FaEdit />
                        </Link>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(f.id)}>
                          <FaTrash />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
                {foods.length === 0 && (
                  <tr><td colSpan="6" className="text-center text-muted py-4">No food items yet.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default FoodManagement;
