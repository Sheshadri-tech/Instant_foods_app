import api from './api';

export const userService = {
  getProfile: async () => {
    const { data } = await api.get('/users/profile');
    return data.data;
  },
  updateProfile: async (payload) => {
    const { data } = await api.put('/users/profile', payload);
    return data.data;
  },
  changePassword: async (payload) => {
    const { data } = await api.put('/users/change-password', payload);
    return data;
  },
  getAddresses: async () => {
    const { data } = await api.get('/addresses');
    return data.data;
  },
  addAddress: async (payload) => {
    const { data } = await api.post('/addresses', payload);
    return data.data;
  },
  updateAddress: async (id, payload) => {
    const { data } = await api.put(`/addresses/${id}`, payload);
    return data.data;
  },
  deleteAddress: async (id) => {
    await api.delete(`/addresses/${id}`);
  },
  getNotifications: async (params = {}) => {
    const { data } = await api.get('/notifications', { params });
    return data.data;
  },
  getUnreadCount: async () => {
    const { data } = await api.get('/notifications/unread-count');
    return data.data.unreadCount;
  },
  markNotificationRead: async (id) => {
    const { data } = await api.patch(`/notifications/${id}/read`);
    return data.data;
  },
  markAllNotificationsRead: async () => {
    await api.patch('/notifications/read-all');
  },
  createComplaint: async (payload) => {
    const { data } = await api.post('/complaints', payload);
    return data.data;
  },
  getMyComplaints: async (params = {}) => {
    const { data } = await api.get('/complaints/my', { params });
    return data.data;
  }
};
