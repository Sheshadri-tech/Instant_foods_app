import api from './api';

export const foodService = {
  getCategories: async (restaurantId) => {
    const { data } = await api.get('/categories', { params: restaurantId ? { restaurantId } : {} });
    return data.data;
  },
  createCategory: async (payload) => {
    const { data } = await api.post('/categories', payload);
    return data.data;
  },
  updateCategory: async (id, payload) => {
    const { data } = await api.put(`/categories/${id}`, payload);
    return data.data;
  },
  deleteCategory: async (id) => {
    await api.delete(`/categories/${id}`);
  },
  searchFoods: async (params = {}) => {
    const { data } = await api.get('/foods', { params });
    return data.data;
  },
  getFoodById: async (id) => {
    const { data } = await api.get(`/foods/${id}`);
    return data.data;
  },
  createFood: async (payload) => {
    const { data } = await api.post('/foods', payload);
    return data.data;
  },
  updateFood: async (id, payload) => {
    const { data } = await api.put(`/foods/${id}`, payload);
    return data.data;
  },
  toggleAvailability: async (id, available) => {
    const { data } = await api.patch(`/foods/${id}/availability`, { available });
    return data.data;
  },
  deleteFood: async (id) => {
    await api.delete(`/foods/${id}`);
  },
  uploadImage: async (file, folder = 'general') => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('folder', folder);
    const { data } = await api.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    return data.data.url;
  }
};
