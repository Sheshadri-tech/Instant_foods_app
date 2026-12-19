import api from './api';

export const paymentService = {
  createPaymentOrder: async (orderId) => {
    const { data } = await api.post('/payments/create', { orderId });
    return data.data;
  },
  verifyPayment: async (payload) => {
    const { data } = await api.post('/payments/verify', payload);
    return data.data;
  },
  recordFailure: async (payload) => {
    const { data } = await api.post('/payments/failure', payload);
    return data.data;
  },
  refundPayment: async (paymentId, payload) => {
    const { data } = await api.post(`/payments/${paymentId}/refund`, payload);
    return data.data;
  }
};
