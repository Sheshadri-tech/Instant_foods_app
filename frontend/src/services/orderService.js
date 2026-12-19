import api from './api';

export const orderService = {
  placeOrder: async (payload) => {
    const { data } = await api.post('/orders', payload);
    return data.data;
  },
  getMyOrders: async (params = {}) => {
    const { data } = await api.get('/orders/my-orders', { params });
    return data.data;
  },
  getOrderById: async (id) => {
    const { data } = await api.get(`/orders/${id}`);
    return data.data;
  },
  updateStatus: async (id, status, reason = null) => {
    const { data } = await api.patch(`/orders/${id}/status`, { status, reason });
    return data.data;
  },
  cancelOrder: async (id, reason = 'Cancelled by customer') => {
    const { data } = await api.post(`/orders/${id}/cancel`, { reason });
    return data.data;
  },
  submitReview: async (payload) => {
    const { data } = await api.post('/reviews', payload);
    return data.data;
  },
  getAvailableCoupons: async () => {
    const { data } = await api.get('/coupons/available');
    return data.data;
  },
  validateCoupon: async (code, orderSubtotal) => {
    const { data } = await api.post('/coupons/validate', { code, orderSubtotal });
    return data.data;
  }
};
