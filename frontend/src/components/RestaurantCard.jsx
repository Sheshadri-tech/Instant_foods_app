import React from 'react';
import { Link } from 'react-router-dom';
import { FaStar, FaClock, FaMotorcycle, FaMapMarkerAlt } from 'react-icons/fa';
import { resolveImageUrl } from '../services/api';

const RestaurantCard = ({ restaurant }) => {
  return (
    <Link to={`/restaurants/${restaurant.id}`} className="text-decoration-none text-dark d-block h-100">
      <div className="if-card if-card-hover h-100 d-flex flex-column">
        <div className="position-relative">
          <img
            src={resolveImageUrl(restaurant.imageUrl, 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800')}
            alt={restaurant.name}
            className="if-restaurant-img"
          />
          <span className={`position-absolute top-0 end-0 m-2 badge rounded-pill ${restaurant.open ? 'bg-success' : 'bg-secondary'}`}>
            {restaurant.open ? 'Open Now' : 'Closed'}
          </span>
          <span className="position-absolute bottom-0 start-0 m-2 badge bg-dark bg-opacity-75 rounded-pill px-3 py-2 d-flex align-items-center gap-1">
            <FaStar className="text-warning" /> {Number(restaurant.averageRating || 0).toFixed(1)} ({restaurant.totalReviews || 0})
          </span>
        </div>

        <div className="p-3 d-flex flex-column flex-grow-1">
          <h5 className="fw-bold mb-1">{restaurant.name}</h5>
          <p className="text-orange small fw-semibold mb-2">{restaurant.cuisineType}</p>
          <p className="text-muted small mb-3 flex-grow-1">
            <FaMapMarkerAlt className="me-1" /> {restaurant.address}, {restaurant.city}
          </p>

          <div className="d-flex justify-content-between align-items-center pt-2 border-top small text-muted">
            <span><FaClock className="me-1 text-orange" /> {restaurant.avgPrepTimeMinutes} mins</span>
            <span><FaMotorcycle className="me-1 text-orange" /> ₹{Number(restaurant.deliveryFee).toFixed(0)} fee</span>
          </div>
        </div>
      </div>
    </Link>
  );
};

export default RestaurantCard;
