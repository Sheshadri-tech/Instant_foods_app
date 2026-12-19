import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaShoppingCart, FaTag, FaArrowRight, FaTrash } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import CartItem from '../../components/CartItem';
import EmptyState from '../../components/EmptyState';
import { useCart } from '../../contexts/CartContext';
import { extractErrorMessage } from '../../services/api';

const Cart = () => {
  const { cart, updateQuantity, removeItem, applyCoupon, removeCoupon, clearCart } = useCart();
  const [couponInput, setCouponInput] = useState('');
  const [applying, setApplying] = useState(false);
  const navigate = useNavigate();

  const handleApplyCoupon = async (e) => {
    e.preventDefault();
    if (!couponInput.trim()) return;
    setApplying(true);
    try {
      await applyCoupon(couponInput.trim());
      toast.success('Coupon applied!');
      setCouponInput('');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Invalid coupon'));
    } finally {
      setApplying(false);
    }
  };

  const handleRemoveCoupon = async () => {
    try {
      await removeCoupon();
      toast.info('Coupon removed');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2 className="fw-bold mb-0"><FaShoppingCart className="text-orange me-2" />Your Cart</h2>
          {cart.items?.length > 0 && (
            <button className="btn btn-outline-danger btn-sm d-flex align-items-center gap-1" onClick={clearCart}>
              <FaTrash size={12} /> Clear Cart
            </button>
          )}
        </div>

        {!cart.items || cart.items.length === 0 ? (
          <EmptyState
            icon={FaShoppingCart}
            title="Your cart is empty"
            message="Explore delicious meals from top restaurants and add items to your cart."
            action={<Link to="/restaurants" className="btn btn-orange">Browse Restaurants</Link>}
          />
        ) : (
          <div className="row g-4">
            <div className="col-lg-8">
              <div className="alert bg-orange-soft border-0 rounded-4 mb-3 d-flex justify-content-between align-items-center">
                <div>
                  <span className="small text-muted">Ordering from</span>
                  <h6 className="fw-bold mb-0">{cart.restaurantName}</h6>
                </div>
                <Link to={`/restaurants/${cart.restaurantId}`} className="btn btn-sm btn-outline-orange">
                  Add more items
                </Link>
              </div>

              {cart.items.map((item) => (
                <CartItem
                  key={item.id}
                  item={item}
                  onUpdateQuantity={updateQuantity}
                  onRemove={removeItem}
                />
              ))}
            </div>

            <div className="col-lg-4">
              <div className="if-card p-4">
                <h5 className="fw-bold mb-3">Bill Summary</h5>

                <form onSubmit={handleApplyCoupon} className="mb-3">
                  <label className="form-label small fw-semibold"><FaTag className="text-orange me-1" /> Promo Code</label>
                  <div className="input-group">
                    <input
                      type="text"
                      className="form-control"
                      placeholder="e.g. WELCOME20"
                      value={couponInput}
                      onChange={(e) => setCouponInput(e.target.value)}
                    />
                    <button className="btn btn-outline-orange" type="submit" disabled={applying}>
                      {applying ? '...' : 'Apply'}
                    </button>
                  </div>
                </form>

                {cart.couponCode && (
                  <div className="alert alert-success py-2 px-3 small d-flex justify-content-between align-items-center">
                    <span>Applied: <strong>{cart.couponCode}</strong></span>
                    <button className="btn btn-link btn-sm text-danger p-0" onClick={handleRemoveCoupon}>Remove</button>
                  </div>
                )}

                <div className="d-flex justify-content-between small mb-2">
                  <span className="text-muted">Item Subtotal</span>
                  <span>₹{Number(cart.subtotal).toFixed(2)}</span>
                </div>
                <div className="d-flex justify-content-between small mb-2">
                  <span className="text-muted">Delivery Fee</span>
                  <span>₹{Number(cart.deliveryFee).toFixed(2)}</span>
                </div>
                <div className="d-flex justify-content-between small mb-2">
                  <span className="text-muted">Taxes (5% GST)</span>
                  <span>₹{Number(cart.taxAmount).toFixed(2)}</span>
                </div>
                {Number(cart.discountAmount) > 0 && (
                  <div className="d-flex justify-content-between small mb-2 text-success fw-semibold">
                    <span>Coupon Discount</span>
                    <span>-₹{Number(cart.discountAmount).toFixed(2)}</span>
                  </div>
                )}
                <hr />
                <div className="d-flex justify-content-between fw-bold fs-5 mb-4">
                  <span>To Pay</span>
                  <span className="text-orange">₹{Number(cart.totalAmount).toFixed(2)}</span>
                </div>

                <button
                  className="btn btn-orange btn-lg w-100 d-flex align-items-center justify-content-center gap-2"
                  onClick={() => navigate('/checkout')}
                >
                  Proceed to Checkout <FaArrowRight size={14} />
                </button>
              </div>
            </div>
          </div>
        )}
      </main>
      <Footer />
    </div>
  );
};

export default Cart;
