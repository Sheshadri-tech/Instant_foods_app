import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { FaLeaf, FaDrumstickBite, FaClock, FaShoppingCart, FaStore } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import LoadingSpinner from '../../components/LoadingSpinner';
import ConfirmDialog from '../../components/ConfirmDialog';
import { foodService } from '../../services/foodService';
import { useCart } from '../../contexts/CartContext';
import { useAuth } from '../../contexts/AuthContext';
import { resolveImageUrl } from '../../services/api';

const FoodDetails = () => {
  const { id } = useParams();
  const [food, setFood] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [switchMsg, setSwitchMsg] = useState(null);
  const { addToCart } = useCart();
  const { isAuthenticated, user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    const loadFood = async () => {
      try {
        setLoading(true);
        const res = await foodService.getFoodById(id);
        setFood(res);
      } finally {
        setLoading(false);
      }
    };
    loadFood();
  }, [id]);

  const handleAdd = async (clearExisting = false) => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    const res = await addToCart(food.id, quantity, clearExisting);
    if (res?.needsSwitchConfirm) {
      setSwitchMsg(res.message);
    } else {
      setSwitchMsg(null);
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-5 flex-grow-1">
        {loading ? (
          <LoadingSpinner />
        ) : !food ? (
          <div className="alert alert-warning">Food item not found.</div>
        ) : (
          <div className="if-card overflow-hidden">
            <div className="row g-0">
              <div className="col-md-6">
                <img
                  src={resolveImageUrl(food.imageUrl)}
                  alt={food.name}
                  className="w-100 h-100"
                  style={{ minHeight: 360, objectFit: 'cover' }}
                />
              </div>
              <div className="col-md-6 p-4 p-md-5 d-flex flex-column justify-content-between">
                <div>
                  <div className="d-flex align-items-center gap-2 mb-2">
                    <span className={`if-badge-veg ${food.vegetarian ? 'veg' : 'non-veg'}`}>
                      {food.vegetarian ? <FaLeaf size={11} /> : <FaDrumstickBite size={11} />}
                      {food.vegetarian ? 'VEGETARIAN' : 'NON-VEGETARIAN'}
                    </span>
                    <span className="badge bg-light text-dark border">{food.categoryName}</span>
                  </div>

                  <h2 className="fw-bold mb-2">{food.name}</h2>
                  <Link to={`/restaurants/${food.restaurantId}`} className="text-orange fw-semibold small d-inline-flex align-items-center gap-1 mb-3">
                    <FaStore /> {food.restaurantName}
                  </Link>

                  <p className="text-muted mb-4">{food.description}</p>

                  <div className="d-flex align-items-center gap-4 mb-4">
                    <div className="fs-3 fw-bolder text-dark">₹{Number(food.price).toFixed(2)}</div>
                    <div className="text-muted small"><FaClock className="text-orange me-1" /> {food.preparationTimeMinutes} mins</div>
                  </div>
                </div>

                {food.available && food.restaurantOpen ? (
                  <div className="d-flex align-items-center gap-3">
                    <input
                      type="number"
                      min="1"
                      max={food.stockQuantity || 20}
                      className="form-control"
                      style={{ width: 90 }}
                      value={quantity}
                      onChange={(e) => setQuantity(Math.max(1, Number(e.target.value)))}
                    />
                    <button
                      className="btn btn-orange btn-lg flex-grow-1 d-flex align-items-center justify-content-center gap-2"
                      disabled={isAuthenticated && user?.role !== 'CUSTOMER'}
                      onClick={() => handleAdd(false)}
                    >
                      <FaShoppingCart /> Add to Cart
                    </button>
                  </div>
                ) : (
                  <div className="alert alert-secondary mb-0">Currently unavailable for ordering.</div>
                )}
              </div>
            </div>
          </div>
        )}
      </main>
      <Footer />

      <ConfirmDialog
        show={Boolean(switchMsg)}
        title="Replace Cart?"
        message={switchMsg}
        confirmText="Replace & Add"
        onCancel={() => setSwitchMsg(null)}
        onConfirm={() => handleAdd(true)}
      />
    </div>
  );
};

export default FoodDetails;
