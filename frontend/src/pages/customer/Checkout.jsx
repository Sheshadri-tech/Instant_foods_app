import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaMapMarkerAlt, FaCreditCard, FaMoneyBillWave, FaPlus, FaCheckCircle } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import LoadingSpinner from '../../components/LoadingSpinner';
import { useCart } from '../../contexts/CartContext';
import { useAuth } from '../../contexts/AuthContext';
import { userService } from '../../services/userService';
import { orderService } from '../../services/orderService';
import { paymentService } from '../../services/paymentService';
import { extractErrorMessage } from '../../services/api';

const Checkout = () => {
  const { cart, fetchCart, applyCoupon } = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState('COD');
  const [specialInstructions, setSpecialInstructions] = useState('');
  const [couponCode, setCouponCode] = useState(cart.couponCode || '');
  const [loading, setLoading] = useState(true);
  const [placingOrder, setPlacingOrder] = useState(false);

  const [showNewAddr, setShowNewAddr] = useState(false);
  const [newAddr, setNewAddr] = useState({
    label: 'Home',
    streetAddress: '',
    apartment: '',
    city: '',
    state: '',
    postalCode: '',
    landmark: '',
    isDefault: true
  });

  useEffect(() => {
    const loadAddresses = async () => {
      try {
        setLoading(true);
        const list = await userService.getAddresses();
        setAddresses(list || []);
        const def = list?.find((a) => a.default) || list?.[0];
        if (def) setSelectedAddressId(def.id);
      } finally {
        setLoading(false);
      }
    };
    loadAddresses();
  }, []);

  const handleSaveAddress = async (e) => {
    e.preventDefault();
    try {
      const created = await userService.addAddress(newAddr);
      setAddresses((prev) => [created, ...prev]);
      setSelectedAddressId(created.id);
      setShowNewAddr(false);
      toast.success('Delivery address saved');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleApplyCoupon = async () => {
    if (!couponCode.trim()) return;
    try {
      await applyCoupon(couponCode.trim());
      toast.success('Coupon applied!');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddressId) {
      toast.error('Please select or add a delivery address');
      return;
    }
    setPlacingOrder(true);
    try {
      const order = await orderService.placeOrder({
        addressId: selectedAddressId,
        paymentMethod,
        couponCode: cart.couponCode || couponCode || null,
        specialInstructions
      });

      if (paymentMethod === 'COD') {
        await fetchCart();
        toast.success(`Order ${order.orderNumber} placed!`);
        navigate(`/orders/${order.id}`);
        return;
      }

      // Razorpay Flow
      const paymentInit = await paymentService.createPaymentOrder(order.id);
      if (!window.Razorpay || paymentInit.razorpayKeyId === 'rzp_test_local_key') {
        await fetchCart();
        toast.warning(
          'Razorpay Test Key (RAZORPAY_KEY_ID / RAZORPAY_KEY_SECRET) is not configured for live checkout. Order created with PENDING payment.'
        );
        navigate(`/orders/${order.id}`);
        return;
      }

      const options = {
        key: paymentInit.razorpayKeyId,
        amount: paymentInit.amountInPaise,
        currency: paymentInit.currency,
        name: 'Instant_Foods',
        description: `Payment for Order ${order.orderNumber}`,
        order_id: paymentInit.razorpayOrderId,
        prefill: {
          name: user?.fullName,
          email: user?.email,
          contact: user?.phone
        },
        theme: { color: '#ff5722' },
        handler: async (response) => {
          try {
            await paymentService.verifyPayment({
              orderId: order.id,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature
            });
            await fetchCart();
            toast.success('Payment verified and order confirmed!');
            navigate(`/orders/${order.id}`);
          } catch (err) {
            toast.error(extractErrorMessage(err, 'Payment verification failed'));
            navigate(`/orders/${order.id}`);
          }
        },
        modal: {
          ondismiss: async () => {
            await paymentService.recordFailure({
              orderId: order.id,
              razorpayOrderId: paymentInit.razorpayOrderId,
              reason: 'Payment cancelled by customer'
            });
            await fetchCart();
            toast.error('Payment was not completed');
            navigate(`/orders/${order.id}`);
          }
        }
      };

      const rzp = new window.Razorpay(options);
      rzp.open();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to place order'));
    } finally {
      setPlacingOrder(false);
    }
  };

  if (loading) {
    return (
      <div className="d-flex flex-column min-vh-100">
        <Navbar />
        <LoadingSpinner message="Preparing checkout..." />
        <Footer />
      </div>
    );
  }

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <h2 className="fw-bold mb-4">Checkout</h2>

        {!cart.items || cart.items.length === 0 ? (
          <div className="alert alert-info">Your cart is empty. Add items before checking out.</div>
        ) : (
          <div className="row g-4">
            <div className="col-lg-8">
              {/* Address Selection */}
              <div className="if-card p-4 mb-4">
                <div className="d-flex justify-content-between align-items-center mb-3">
                  <h5 className="fw-bold mb-0"><FaMapMarkerAlt className="text-orange me-2" />Delivery Address</h5>
                  <button className="btn btn-outline-orange btn-sm" onClick={() => setShowNewAddr(!showNewAddr)}>
                    <FaPlus size={12} className="me-1" /> Add New Address
                  </button>
                </div>

                {showNewAddr && (
                  <form onSubmit={handleSaveAddress} className="border rounded-3 p-3 mb-3 bg-light">
                    <div className="row g-2">
                      <div className="col-md-4">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="Label (Home/Work)"
                          value={newAddr.label}
                          onChange={(e) => setNewAddr({ ...newAddr, label: e.target.value })}
                          required
                        />
                      </div>
                      <div className="col-md-8">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="Street Address"
                          value={newAddr.streetAddress}
                          onChange={(e) => setNewAddr({ ...newAddr, streetAddress: e.target.value })}
                          required
                        />
                      </div>
                      <div className="col-md-4">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="City"
                          value={newAddr.city}
                          onChange={(e) => setNewAddr({ ...newAddr, city: e.target.value })}
                          required
                        />
                      </div>
                      <div className="col-md-4">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="State"
                          value={newAddr.state}
                          onChange={(e) => setNewAddr({ ...newAddr, state: e.target.value })}
                          required
                        />
                      </div>
                      <div className="col-md-4">
                        <input
                          type="text"
                          className="form-control form-control-sm"
                          placeholder="Postal Code"
                          value={newAddr.postalCode}
                          onChange={(e) => setNewAddr({ ...newAddr, postalCode: e.target.value })}
                          required
                        />
                      </div>
                    </div>
                    <div className="mt-2 text-end">
                      <button type="submit" className="btn btn-orange btn-sm">Save Address</button>
                    </div>
                  </form>
                )}

                {addresses.length === 0 ? (
                  <p className="text-muted small">No saved addresses. Please add a delivery address above.</p>
                ) : (
                  <div className="row g-3">
                    {addresses.map((addr) => (
                      <div className="col-md-6" key={addr.id}>
                        <div
                          className={`p-3 border rounded-3 h-100 ${selectedAddressId === addr.id ? 'border-warning bg-orange-soft' : ''}`}
                          style={{ cursor: 'pointer', borderColor: selectedAddressId === addr.id ? 'var(--if-orange)' : undefined }}
                          onClick={() => setSelectedAddressId(addr.id)}
                        >
                          <div className="d-flex justify-content-between">
                            <span className="fw-bold">{addr.label}</span>
                            {selectedAddressId === addr.id && <FaCheckCircle className="text-orange" />}
                          </div>
                          <div className="small text-muted mt-1">
                            {addr.streetAddress}, {addr.city}, {addr.state} - {addr.postalCode}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* Payment Method */}
              <div className="if-card p-4 mb-4">
                <h5 className="fw-bold mb-3">Payment Method</h5>
                <div className="row g-3">
                  <div className="col-md-6">
                    <div
                      className={`p-3 border rounded-3 ${paymentMethod === 'COD' ? 'border-warning bg-orange-soft' : ''}`}
                      style={{ cursor: 'pointer', borderColor: paymentMethod === 'COD' ? 'var(--if-orange)' : undefined }}
                      onClick={() => setPaymentMethod('COD')}
                    >
                      <FaMoneyBillWave className="text-orange me-2" />
                      <strong>Cash on Delivery (COD)</strong>
                      <div className="small text-muted mt-1">Pay cash when your food arrives</div>
                    </div>
                  </div>
                  <div className="col-md-6">
                    <div
                      className={`p-3 border rounded-3 ${paymentMethod === 'RAZORPAY' ? 'border-warning bg-orange-soft' : ''}`}
                      style={{ cursor: 'pointer', borderColor: paymentMethod === 'RAZORPAY' ? 'var(--if-orange)' : undefined }}
                      onClick={() => setPaymentMethod('RAZORPAY')}
                    >
                      <FaCreditCard className="text-orange me-2" />
                      <strong>Razorpay Online (Test Mode)</strong>
                      <div className="small text-muted mt-1">UPI, Cards, Netbanking verified on server</div>
                    </div>
                  </div>
                </div>
              </div>

              {/* Instructions */}
              <div className="if-card p-4">
                <label className="form-label fw-bold">Delivery / Cooking Instructions (Optional)</label>
                <textarea
                  className="form-control"
                  rows="2"
                  placeholder="e.g., Less spicy, ring doorbell twice..."
                  value={specialInstructions}
                  onChange={(e) => setSpecialInstructions(e.target.value)}
                />
              </div>
            </div>

            <div className="col-lg-4">
              <div className="if-card p-4">
                <h5 className="fw-bold mb-3">Order Summary</h5>
                <div className="small fw-semibold text-orange mb-2">{cart.restaurantName}</div>
                {cart.items.map((item) => (
                  <div className="d-flex justify-content-between small mb-1" key={item.id}>
                    <span>{item.quantity}x {item.foodName}</span>
                    <span>₹{Number(item.lineTotal).toFixed(2)}</span>
                  </div>
                ))}
                <hr />
                <div className="input-group input-group-sm mb-3">
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Coupon code"
                    value={couponCode}
                    onChange={(e) => setCouponCode(e.target.value)}
                  />
                  <button type="button" className="btn btn-outline-orange" onClick={handleApplyCoupon}>Apply</button>
                </div>
                <div className="d-flex justify-content-between small mb-1">
                  <span className="text-muted">Subtotal</span><span>₹{Number(cart.subtotal).toFixed(2)}</span>
                </div>
                <div className="d-flex justify-content-between small mb-1">
                  <span className="text-muted">Delivery Fee</span><span>₹{Number(cart.deliveryFee).toFixed(2)}</span>
                </div>
                <div className="d-flex justify-content-between small mb-1">
                  <span className="text-muted">Tax (5%)</span><span>₹{Number(cart.taxAmount).toFixed(2)}</span>
                </div>
                {Number(cart.discountAmount) > 0 && (
                  <div className="d-flex justify-content-between small mb-1 text-success">
                    <span>Discount</span><span>-₹{Number(cart.discountAmount).toFixed(2)}</span>
                  </div>
                )}
                <hr />
                <div className="d-flex justify-content-between fw-bold fs-5 mb-4">
                  <span>Total Payable</span>
                  <span className="text-orange">₹{Number(cart.totalAmount).toFixed(2)}</span>
                </div>
                <button
                  className="btn btn-orange btn-lg w-100"
                  disabled={placingOrder}
                  onClick={handlePlaceOrder}
                >
                  {placingOrder ? 'Placing Order...' : 'Confirm & Place Order'}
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

export default Checkout;
