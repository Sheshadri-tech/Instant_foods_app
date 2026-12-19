import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { FaStar, FaClock, FaMotorcycle, FaMapMarkerAlt, FaPhoneAlt, FaUtensils } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import FoodCard from '../../components/FoodCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import EmptyState from '../../components/EmptyState';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { resolveImageUrl } from '../../services/api';

const RestaurantDetails = () => {
  const { id } = useParams();
  const [restaurant, setRestaurant] = useState(null);
  const [foods, setFoods] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [vegOnly, setVegOnly] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadDetails = async () => {
      try {
        setLoading(true);
        const [restRes, foodRes, revRes] = await Promise.all([
          restaurantService.getById(id),
          foodService.searchFoods({ restaurantId: id, page: 0, size: 50 }),
          restaurantService.getReviews(id, { page: 0, size: 10 })
        ]);
        setRestaurant(restRes);
        setFoods(foodRes?.content || []);
        setReviews(revRes?.content || []);
      } finally {
        setLoading(false);
      }
    };
    loadDetails();
  }, [id]);

  const displayedFoods = vegOnly ? foods.filter((f) => f.vegetarian) : foods;

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        {loading ? (
          <LoadingSpinner message="Loading restaurant menu..." />
        ) : !restaurant ? (
          <EmptyState title="Restaurant not found" />
        ) : (
          <>
            <div className="if-card overflow-hidden mb-4">
              <div className="row g-0">
                <div className="col-md-5">
                  <img
                    src={resolveImageUrl(restaurant.imageUrl)}
                    alt={restaurant.name}
                    className="w-100 h-100"
                    style={{ minHeight: 260, objectFit: 'cover' }}
                  />
                </div>
                <div className="col-md-7 p-4 d-flex flex-column justify-content-between">
                  <div>
                    <div className="d-flex justify-content-between align-items-start">
                      <div>
                        <span className={`badge mb-2 ${restaurant.open ? 'bg-success' : 'bg-secondary'}`}>
                          {restaurant.open ? 'Open Now' : 'Currently Closed'}
                        </span>
                        <h2 className="fw-bold mb-1">{restaurant.name}</h2>
                        <p className="text-orange fw-semibold small mb-2">{restaurant.cuisineType}</p>
                      </div>
                      <span className="badge bg-dark px-3 py-2 fs-6 d-flex align-items-center gap-1">
                        <FaStar className="text-warning" /> {Number(restaurant.averageRating || 0).toFixed(1)}
                      </span>
                    </div>
                    <p className="text-muted small mb-3">{restaurant.description}</p>
                  </div>

                  <div className="row g-2 small text-muted border-top pt-3">
                    <div className="col-sm-6"><FaMapMarkerAlt className="text-orange me-1" /> {restaurant.address}, {restaurant.city}</div>
                    <div className="col-sm-6"><FaPhoneAlt className="text-orange me-1" /> {restaurant.phone}</div>
                    <div className="col-sm-4"><FaClock className="text-orange me-1" /> {restaurant.avgPrepTimeMinutes} mins prep</div>
                    <div className="col-sm-4"><FaMotorcycle className="text-orange me-1" /> ₹{Number(restaurant.deliveryFee).toFixed(0)} delivery fee</div>
                    <div className="col-sm-4">Min order: ₹{Number(restaurant.minOrderAmount).toFixed(0)}</div>
                  </div>
                </div>
              </div>
            </div>

            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="fw-bold mb-0"><FaUtensils className="text-orange me-2" />Menu ({displayedFoods.length})</h4>
              <div className="form-check form-switch">
                <input
                  className="form-check-input"
                  type="checkbox"
                  id="vegToggle"
                  checked={vegOnly}
                  onChange={(e) => setVegOnly(e.target.checked)}
                />
                <label className="form-check-label fw-semibold small" htmlFor="vegToggle">
                  Pure Veg Only
                </label>
              </div>
            </div>

            {displayedFoods.length === 0 ? (
              <EmptyState title="No dishes available" message="Try disabling the vegetarian filter." />
            ) : (
              <div className="row g-4 mb-5">
                {displayedFoods.map((food) => (
                  <div className="col-sm-6 col-lg-3" key={food.id}>
                    <FoodCard food={food} />
                  </div>
                ))}
              </div>
            )}

            <section className="mt-4">
              <h4 className="fw-bold mb-3">Customer Reviews ({restaurant.totalReviews || reviews.length})</h4>
              {reviews.length === 0 ? (
                <div className="if-card p-4 text-muted small">No reviews yet. Order and share your feedback!</div>
              ) : (
                <div className="row g-3">
                  {reviews.map((rev) => (
                    <div className="col-md-6" key={rev.id}>
                      <div className="if-card p-3 h-100">
                        <div className="d-flex justify-content-between mb-1">
                          <span className="fw-bold">{rev.customerName}</span>
                          <span className="badge bg-success"><FaStar className="me-1" />{rev.rating}</span>
                        </div>
                        <p className="small text-muted mb-1">{rev.comment}</p>
                        {rev.adminReply && (
                          <div className="small bg-light p-2 rounded mt-2">
                            <strong>Response:</strong> {rev.adminReply}
                          </div>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </section>
          </>
        )}
      </main>
      <Footer />
    </div>
  );
};

export default RestaurantDetails;
