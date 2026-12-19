import api from './api';

export const deliveryService = {
  getProfile: async () => {
    const { data } = await api.get('/delivery/profile');
    return data.data;
  },
  updateProfile: async (payload) => {
    const { data } = await api.put('/delivery/profile', payload);
    return data.data;
  },
  toggleAvailability: async (available) => {
    const { data } = await api.patch('/delivery/availability', { available });
    return data.data;
  },
  getAssigned: async () => {
    const { data } = await api.get('/delivery/assigned');
    return data.data;
  },
  getById: async (id) => {
    const { data } = await api.get(`/delivery/${id}`);
    return data.data;
  },
  accept: async (id) => {
    const { data } = await api.post(`/delivery/${id}/accept`);
    return data.data;
  },
  updateStatus: async (id, status, notes = null) => {
    const { data } = await api.patch(`/delivery/${id}/status`, { status, notes });
    return data.data;
  },
  getHistory: async (params = {}) => {
    const { data } = await api.get('/delivery/history', { params });
    return data.data;
  }
};
