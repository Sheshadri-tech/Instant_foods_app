import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FaPlus, FaClock, FaLeaf, FaDrumstickBite } from 'react-icons/fa';
import { resolveImageUrl } from '../services/api';
import { useCart } from '../contexts/CartContext';
import { useAuth } from '../contexts/AuthContext';
import ConfirmDialog from './ConfirmDialog';

const FoodCard = ({ food }) => {
  const { addToCart } = useCart();
  const { isAuthenticated, user } = useAuth();
  const navigate = useNavigate();
  const [switchPrompt, setSwitchPrompt] = useState(null);
  const [adding, setAdding] = useState(false);

  const handleAdd = async (clearExisting = false) => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    if (user?.role !== 'CUSTOMER') {
      return;
    }
    setAdding(true);
    const res = await addToCart(food.id, 1, clearExisting);
    setAdding(false);
    if (res?.needsSwitchConfirm) {
      setSwitchPrompt(res.message);
    } else {
      setSwitchPrompt(null);
    }
  };

  return (
    <>
      <div className="if-card if-card-hover h-100 d-flex flex-column">
        <div className="position-relative">
          <Link to={`/foods/${food.id}`}>
            <img
              src={resolveImageUrl(food.imageUrl)}
              alt={food.name}
              className="if-food-img"
            />
          </Link>
          <span className={`position-absolute top-0 start-0 m-2 if-badge-veg ${food.vegetarian ? 'veg' : 'non-veg'}`}>
            {food.vegetarian ? <FaLeaf size={11} /> : <FaDrumstickBite size={11} />}
            {food.vegetarian ? 'VEG' : 'NON-VEG'}
          </span>
          {food.recommended && (
            <span className="position-absolute top-0 end-0 m-2 badge bg-orange rounded-pill">
              Recommended
            </span>
          )}
        </div>

        <div className="p-3 d-flex flex-column flex-grow-1">
          <div className="small text-muted mb-1">{food.restaurantName} &middot; {food.categoryName}</div>
          <Link to={`/foods/${food.id}`} className="text-dark fw-bold fs-6 mb-1">
            {food.name}
          </Link>
          <p className="text-muted small mb-3 flex-grow-1" style={{ display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
            {food.description}
          </p>

          <div className="d-flex align-items-center justify-content-between pt-2 border-top">
            <div>
              <div className="fw-bold fs-5 text-dark">₹{Number(food.price).toFixed(2)}</div>
              <div className="small text-muted d-flex align-items-center gap-1">
                <FaClock size={11} /> {food.preparationTimeMinutes} min
              </div>
            </div>

            {food.available && food.restaurantOpen ? (
              <button
                className="btn btn-orange btn-sm px-3 py-2 d-flex align-items-center gap-1"
                disabled={adding || (isAuthenticated && user?.role !== 'CUSTOMER')}
                onClick={() => handleAdd(false)}
              >
                <FaPlus size={12} /> {adding ? 'Adding...' : 'Add'}
              </button>
            ) : (
              <span className="badge bg-secondary">Unavailable</span>
            )}
          </div>
        </div>
      </div>

      <ConfirmDialog
        show={Boolean(switchPrompt)}
        title="Replace Cart Items?"
        message={`${switchPrompt} Do you want to clear your current cart and add "${food.name}"?`}
        confirmText="Replace Cart"
        onCancel={() => setSwitchPrompt(null)}
        onConfirm={() => handleAdd(true)}
      />
    </>
  );
};

export default FoodCard;
