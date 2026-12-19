import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { cartService } from '../services/cartService';
import { useAuth } from './AuthContext';
import { toast } from 'react-toastify';
import { extractErrorMessage } from '../services/api';

const CartContext = createContext(null);

const EMPTY_CART = {
  items: [],
  totalItems: 0,
  subtotal: 0,
  deliveryFee: 0,
  taxAmount: 0,
  discountAmount: 0,
  totalAmount: 0
};

export const CartProvider = ({ children }) => {
  const { user, isAuthenticated } = useAuth();
  const [cart, setCart] = useState(EMPTY_CART);
  const [cartLoading, setCartLoading] = useState(false);

  const isCustomer = isAuthenticated && user?.role === 'CUSTOMER';

  const fetchCart = useCallback(async () => {
    if (!isCustomer) {
      setCart(EMPTY_CART);
      return;
    }
    try {
      setCartLoading(true);
      const data = await cartService.getCart();
      setCart(data || EMPTY_CART);
    } catch {
      setCart(EMPTY_CART);
    } finally {
      setCartLoading(false);
    }
  }, [isCustomer]);

  useEffect(() => {
    fetchCart();
  }, [fetchCart]);

  const addToCart = async (foodItemId, quantity = 1, clearExistingCart = false) => {
    try {
      const updated = await cartService.addItem(foodItemId, quantity, clearExistingCart);
      setCart(updated);
      toast.success('Added to cart!');
      return { ok: true, data: updated };
    } catch (err) {
      const msg = extractErrorMessage(err, 'Could not add item to cart');
      if (msg.includes('already contains items from')) {
        return { ok: false, needsSwitchConfirm: true, message: msg };
      }
      toast.error(msg);
      return { ok: false, message: msg };
    }
  };

  const updateQuantity = async (cartItemId, quantity) => {
    try {
      const updated = await cartService.updateItem(cartItemId, quantity);
      setCart(updated);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const removeItem = async (cartItemId) => {
    try {
      const updated = await cartService.removeItem(cartItemId);
      setCart(updated);
      toast.info('Item removed from cart');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const applyCoupon = async (code) => {
    const updated = await cartService.applyCoupon(code);
    setCart(updated);
    return updated;
  };

  const removeCoupon = async () => {
    const updated = await cartService.removeCoupon();
    setCart(updated);
    return updated;
  };

  const clearCart = async () => {
    await cartService.clearCart();
    setCart(EMPTY_CART);
  };

  return (
    <CartContext.Provider
      value={{
        cart,
        cartLoading,
        fetchCart,
        addToCart,
        updateQuantity,
        removeItem,
        applyCoupon,
        removeCoupon,
        clearCart
      }}
    >
      {children}
    </CartContext.Provider>
  );
};

export const useCart = () => {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used inside CartProvider');
  return ctx;
};
