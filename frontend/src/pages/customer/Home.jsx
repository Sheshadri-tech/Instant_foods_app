import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FaTag, FaFire, FaStar, FaArrowRight } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import SearchBar from '../../components/SearchBar';
import CategoryCard from '../../components/CategoryCard';
import RestaurantCard from '../../components/RestaurantCard';
import FoodCard from '../../components/FoodCard';
import SkeletonLoader from '../../components/SkeletonLoader';
import { restaurantService } from '../../services/restaurantService';
import { foodService } from '../../services/foodService';
import { orderService } from '../../services/orderService';

const Home = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [categories, setCategories] = useState([]);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);
  const [restaurants, setRestaurants] = useState([]);
  const [recommendedFoods, setRecommendedFoods] = useState([]);
  const [coupons, setCoupons] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const loadHome = async () => {
      try {
        setLoading(true);
        const [catsRes, restRes, foodsRes, couponRes] = await Promise.all([
          foodService.getCategories(),
          restaurantService.search({ page: 0, size: 6, sortBy: 'averageRating', sortDir: 'desc' }),
          foodService.searchFoods({ recommendedOnly: true, availableOnly: true, page: 0, size: 8 }),
          orderService.getAvailableCoupons()
        ]);
        setCategories(catsRes || []);
        setRestaurants(restRes?.content || []);
        setRecommendedFoods(foodsRes?.content || []);
        setCoupons(couponRes || []);
      } finally {
        setLoading(false);
      }
    };
    loadHome();
  }, []);

  const handleCategoryClick = async (category) => {
    const nextId = selectedCategoryId === category.id ? null : category.id;
    setSelectedCategoryId(nextId);
    const foodsRes = await foodService.searchFoods({
      categoryId: nextId || undefined,
      availableOnly: true,
      page: 0,
      size: 8
    });
    setRecommendedFoods(foodsRes?.content || []);
  };

  const handleHeroSearch = (query) => {
    navigate(`/restaurants?search=${encodeURIComponent(query || '')}`);
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />

      <main className="container my-4 flex-grow-1">
        {/* Hero */}
        <section className="if-hero p-4 p-md-5 mb-5 shadow-sm">
          <div className="row align-items-center g-4">
            <div className="col-lg-7">
              <span className="badge bg-orange rounded-pill px-3 py-2 mb-3">
                <FaFire className="me-1" /> Real-Time Live Tracking
              </span>
              <h1 className="display-5 fw-bolder mb-3">
                Craving Something Delicious? Delivered <span className="text-orange">Instantly</span>.
              </h1>
              <p className="lead text-light opacity-75 mb-4">
                Discover top-rated restaurants near you, customize your meal, pay securely, and watch every kitchen &amp; delivery step live.
              </p>
              <div style={{ maxWidth: 560 }}>
                <SearchBar
                  value={searchTerm}
                  onChange={setSearchTerm}
                  onSubmit={handleHeroSearch}
                  placeholder="Search restaurants, biryani, pizza, burgers..."
                />
              </div>
            </div>
            <div className="col-lg-5 d-none d-lg-block text-end">
              <img
                src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=700"
                alt="Fresh gourmet meal"
                className="img-fluid rounded-4 shadow"
                style={{ maxHeight: 320, objectFit: 'cover', width: '100%' }}
              />
            </div>
          </div>
        </section>

        {/* Special Offers */}
        {coupons.length > 0 && (
          <section className="mb-5">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="fw-bold mb-0"><FaTag className="text-orange me-2" />Special Offers</h4>
            </div>
            <div className="row g-3">
              {coupons.map((coupon) => (
                <div className="col-md-6 col-lg-4" key={coupon.id}>
                  <div className="if-card p-3 bg-orange-soft border-0 d-flex justify-content-between align-items-center">
                    <div>
                      <span className="badge bg-orange mb-1">{coupon.code}</span>
                      <div className="fw-bold small">{coupon.description}</div>
                      <div className="text-muted" style={{ fontSize: '0.75rem' }}>
                        Min order ₹{Number(coupon.minOrderAmount).toFixed(0)}
                      </div>
                    </div>
                    <Link to="/restaurants" className="btn btn-sm btn-outline-orange">
                      Order Now
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          </section>
        )}

        {/* Food Categories */}
        <section className="mb-5">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4 className="fw-bold mb-0">Browse by Category</h4>
            {selectedCategoryId && (
              <button className="btn btn-link btn-sm text-orange" onClick={() => handleCategoryClick({ id: selectedCategoryId })}>
                Clear filter
              </button>
            )}
          </div>
          <div className="row g-3">
            {categories.slice(0, 6).map((cat) => (
              <div className="col-6 col-md-4 col-lg-2" key={cat.id}>
                <CategoryCard
                  category={cat}
                  active={selectedCategoryId === cat.id}
                  onClick={handleCategoryClick}
                />
              </div>
            ))}
          </div>
        </section>

        {/* Recommended / Filtered Foods */}
        <section className="mb-5">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4 className="fw-bold mb-0">
              {selectedCategoryId ? 'Filtered Dishes' : 'Recommended Food Items'}
            </h4>
            <Link to="/restaurants" className="text-orange fw-semibold small d-flex align-items-center gap-1">
              Explore all menus <FaArrowRight size={12} />
            </Link>
          </div>
          {loading ? (
            <SkeletonLoader count={4} />
          ) : (
            <div className="row g-4">
              {recommendedFoods.map((food) => (
                <div className="col-sm-6 col-lg-3" key={food.id}>
                  <FoodCard food={food} />
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Featured & Popular Restaurants */}
        <section className="mb-4">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h4 className="fw-bold mb-0">
              <FaStar className="text-orange me-2" />Popular &amp; Featured Restaurants
            </h4>
            <Link to="/restaurants" className="text-orange fw-semibold small d-flex align-items-center gap-1">
              View All <FaArrowRight size={12} />
            </Link>
          </div>
          {loading ? (
            <SkeletonLoader count={3} colClass="col-md-6 col-lg-4" />
          ) : (
            <div className="row g-4">
              {restaurants.map((rest) => (
                <div className="col-md-6 col-lg-4" key={rest.id}>
                  <RestaurantCard restaurant={rest} />
                </div>
              ))}
            </div>
          )}
        </section>
      </main>

      <Footer />
    </div>
  );
};

export default Home;
