import api from './api';

export const adminService = {
  getDashboard: async () => {
    const { data } = await api.get('/admin/dashboard');
    return data.data;
  },
  getReports: async () => {
    const { data } = await api.get('/admin/reports');
    return data.data;
  },
  getUsers: async (params = {}) => {
    const { data } = await api.get('/admin/users', { params });
    return data.data;
  },
  updateUserStatus: async (id, active) => {
    const { data } = await api.patch(`/admin/users/${id}/status`, { active });
    return data.data;
  },
  getRestaurants: async (params = {}) => {
    const { data } = await api.get('/admin/restaurants', { params });
    return data.data;
  },
  updateRestaurantApproval: async (id, approvalStatus) => {
    const { data } = await api.patch(`/admin/restaurants/${id}/approval`, { approvalStatus });
    return data.data;
  },
  getDeliveryPartners: async (params = {}) => {
    const { data } = await api.get('/admin/delivery-partners', { params });
    return data.data;
  },
  verifyDeliveryPartner: async (id, verified) => {
    const { data } = await api.patch(`/admin/delivery-partners/${id}/verify`, { verified });
    return data.data;
  },
  getFoods: async (params = {}) => {
    const { data } = await api.get('/admin/foods', { params });
    return data.data;
  },
  getOrders: async (params = {}) => {
    const { data } = await api.get('/admin/orders', { params });
    return data.data;
  },
  assignDeliveryPartner: async (orderId, deliveryPartnerId) => {
    const { data } = await api.post(`/admin/orders/${orderId}/assign-delivery`, { deliveryPartnerId });
    return data.data;
  },
  getPayments: async (params = {}) => {
    const { data } = await api.get('/admin/payments', { params });
    return data.data;
  },
  getCoupons: async () => {
    const { data } = await api.get('/coupons');
    return data.data;
  },
  createCoupon: async (payload) => {
    const { data } = await api.post('/coupons', payload);
    return data.data;
  },
  updateCoupon: async (id, payload) => {
    const { data } = await api.put(`/coupons/${id}`, payload);
    return data.data;
  },
  deleteCoupon: async (id) => {
    await api.delete(`/coupons/${id}`);
  },
  getReviews: async (params = {}) => {
    const { data } = await api.get('/admin/reviews', { params });
    return data.data;
  },
  moderateReview: async (id, payload) => {
    const { data } = await api.patch(`/admin/reviews/${id}/moderate`, payload);
    return data.data;
  },
  getComplaints: async (params = {}) => {
    const { data } = await api.get('/complaints', { params });
    return data.data;
  },
  updateComplaint: async (id, payload) => {
    const { data } = await api.patch(`/complaints/${id}`, payload);
    return data.data;
  }
};
