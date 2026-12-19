import api from './api';

export const cartService = {
  getCart: async () => {
    const { data } = await api.get('/cart');
    return data.data;
  },
  addItem: async (foodItemId, quantity = 1, clearExistingCart = false) => {
    const { data } = await api.post('/cart/items', { foodItemId, quantity, clearExistingCart });
    return data.data;
  },
  updateItem: async (cartItemId, quantity) => {
    const { data } = await api.put(`/cart/items/${cartItemId}`, { quantity });
    return data.data;
  },
  removeItem: async (cartItemId) => {
    const { data } = await api.delete(`/cart/items/${cartItemId}`);
    return data.data;
  },
  applyCoupon: async (code) => {
    const { data } = await api.post('/cart/coupon', { code });
    return data.data;
  },
  removeCoupon: async () => {
    const { data } = await api.delete('/cart/coupon');
    return data.data;
  },
  clearCart: async () => {
    await api.delete('/cart');
  }
};
