import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaMotorcycle, FaStar, FaBan } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import OrderStatusTracker from '../../components/OrderStatusTracker';
import LoadingSpinner from '../../components/LoadingSpinner';
import { orderService } from '../../services/orderService';
import { useWebSocket } from '../../hooks/useWebSocket';
import { extractErrorMessage } from '../../services/api';

const OrderTracking = () => {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [cancelling, setCancelling] = useState(false);

  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);

  useEffect(() => {
    const loadOrder = async () => {
      try {
        setLoading(true);
        const data = await orderService.getOrderById(id);
        setOrder(data);
      } catch (err) {
        toast.error(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    loadOrder();
  }, [id]);

  // Real-time WebSocket updates for this order
  useWebSocket(
    `/topic/orders/${id}`,
    (updatedOrder) => {
      setOrder((prev) => ({ ...prev, ...updatedOrder }));
      toast.info(`Live Update: Order is now ${updatedOrder.status.replaceAll('_', ' ')}`);
    },
    Boolean(id)
  );

  const handleCancel = async () => {
    setCancelling(true);
    try {
      const updated = await orderService.cancelOrder(id, 'Cancelled by customer');
      setOrder(updated);
      toast.info('Order cancelled');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setCancelling(false);
    }
  };

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    setSubmittingReview(true);
    try {
      await orderService.submitReview({ orderId: Number(id), rating, comment });
      setOrder((prev) => ({ ...prev, reviewed: true }));
      toast.success('Thank you for your verified review!');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSubmittingReview(false);
    }
  };

  const canCancel = order && (order.status === 'ORDER_PLACED' || order.status === 'ORDER_CONFIRMED');

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        {loading ? (
          <LoadingSpinner message="Loading order tracking..." />
        ) : !order ? (
          <div className="alert alert-danger">Order not found.</div>
        ) : (
          <div className="row g-4">
            <div className="col-lg-8">
              <div className="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
                <div>
                  <h3 className="fw-bold mb-0">{order.orderNumber}</h3>
                  <span className="text-muted small">Placed on {new Date(order.createdAt).toLocaleString()}</span>
                </div>
                {canCancel && (
                  <button className="btn btn-outline-danger btn-sm d-flex align-items-center gap-1" onClick={handleCancel} disabled={cancelling}>
                    <FaBan /> {cancelling ? 'Cancelling...' : 'Cancel Order'}
                  </button>
                )}
              </div>

              <div className="mb-4">
                <OrderStatusTracker
                  status={order.status}
                  rejectionReason={order.rejectionReason}
                  cancellationReason={order.cancellationReason}
                />
              </div>

              {order.deliveryPartnerName && (
                <div className="if-card p-4 mb-4 d-flex align-items-center justify-content-between">
                  <div className="d-flex align-items-center gap-3">
                    <span className="bg-orange-soft text-orange rounded-circle p-3">
                      <FaMotorcycle size={22} />
                    </span>
                    <div>
                      <div className="small text-muted">Delivery Partner</div>
                      <h6 className="fw-bold mb-0">{order.deliveryPartnerName}</h6>
                      <small className="text-muted">{order.deliveryPartnerPhone}</small>
                    </div>
                  </div>
                  <span className="badge bg-orange">{order.deliveryStatus?.replaceAll('_', ' ')}</span>
                </div>
              )}

              <div className="if-card p-4">
                <h6 className="fw-bold mb-3">Order Items ({order.restaurantName})</h6>
                {order.items?.map((item) => (
                  <div className="d-flex justify-content-between py-2 border-bottom small" key={item.id}>
                    <span>{item.quantity} x {item.foodNameSnapshot}</span>
                    <span className="fw-semibold">₹{Number(item.totalPrice).toFixed(2)}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="col-lg-4">
              <div className="if-card p-4 mb-4">
                <h6 className="fw-bold mb-3">Payment &amp; Delivery</h6>
                <div className="small mb-2"><strong>Delivery Address:</strong><br />{order.deliveryAddressSnapshot}</div>
                <div className="small mb-3"><strong>Payment:</strong> {order.paymentMethod} ({order.paymentStatus})</div>
                <hr />
                <div className="d-flex justify-content-between small mb-1"><span>Subtotal</span><span>₹{Number(order.subtotal).toFixed(2)}</span></div>
                <div className="d-flex justify-content-between small mb-1"><span>Delivery Fee</span><span>₹{Number(order.deliveryFee).toFixed(2)}</span></div>
                <div className="d-flex justify-content-between small mb-1"><span>Tax</span><span>₹{Number(order.taxAmount).toFixed(2)}</span></div>
                {Number(order.discountAmount) > 0 && (
                  <div className="d-flex justify-content-between small mb-1 text-success"><span>Discount</span><span>-₹{Number(order.discountAmount).toFixed(2)}</span></div>
                )}
                <hr />
                <div className="d-flex justify-content-between fw-bold fs-5">
                  <span>Total</span><span className="text-orange">₹{Number(order.totalAmount).toFixed(2)}</span>
                </div>
              </div>

              {order.status === 'DELIVERED' && !order.reviewed && (
                <div className="if-card p-4">
                  <h6 className="fw-bold mb-3"><FaStar className="text-warning me-1" /> Rate Your Order</h6>
                  <form onSubmit={handleReviewSubmit}>
                    <div className="mb-3">
                      <label className="form-label small fw-semibold">Rating (1 - 5)</label>
                      <select className="form-select" value={rating} onChange={(e) => setRating(Number(e.target.value))}>
                        <option value={5}>5 - Excellent</option>
                        <option value={4}>4 - Good</option>
                        <option value={3}>3 - Average</option>
                        <option value={2}>2 - Poor</option>
                        <option value={1}>1 - Very Poor</option>
                      </select>
                    </div>
                    <div className="mb-3">
                      <label className="form-label small fw-semibold">Review Comment</label>
                      <textarea
                        className="form-control"
                        rows="3"
                        value={comment}
                        onChange={(e) => setComment(e.target.value)}
                        placeholder="How was the food and delivery?"
                        required
                      />
                    </div>
                    <button type="submit" className="btn btn-orange w-100" disabled={submittingReview}>
                      {submittingReview ? 'Submitting...' : 'Submit Review'}
                    </button>
                  </form>
                </div>
              )}
            </div>
          </div>
        )}
      </main>
      <Footer />
    </div>
  );
};

export default OrderTracking;
