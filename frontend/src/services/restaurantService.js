import api from './api';

export const restaurantService = {
  search: async (params = {}) => {
    const { data } = await api.get('/restaurants', { params });
    return data.data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/restaurants/${id}`);
    return data.data;
  },
  getReviews: async (id, params = {}) => {
    const { data } = await api.get(`/restaurants/${id}/reviews`, { params });
    return data.data;
  },
  getMyRestaurants: async () => {
    const { data } = await api.get('/restaurants/my-restaurants');
    return data.data;
  },
  create: async (payload) => {
    const { data } = await api.post('/restaurants', payload);
    return data.data;
  },
  update: async (id, payload) => {
    const { data } = await api.put(`/restaurants/${id}`, payload);
    return data.data;
  },
  toggleAvailability: async (id, isOpen) => {
    const { data } = await api.patch(`/restaurants/${id}/availability`, { isOpen });
    return data.data;
  },
  remove: async (id) => {
    await api.delete(`/restaurants/${id}`);
  },
  getDashboard: async (id) => {
    const { data } = await api.get(`/restaurants/${id}/dashboard`);
    return data.data;
  },
  getOrders: async (id, params = {}) => {
    const { data } = await api.get(`/restaurants/${id}/orders`, { params });
    return data.data;
  }
};
