import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { authService } from '../services/authService';
import { userService } from '../services/userService';
import { toast } from 'react-toastify';
import { createStompClient } from '../services/websocketService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('if_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('if_access_token'));
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const [loading, setLoading] = useState(false);

  const clearSession = useCallback(() => {
    localStorage.removeItem('if_access_token');
    localStorage.removeItem('if_refresh_token');
    localStorage.removeItem('if_user');
    setToken(null);
    setUser(null);
    setUnreadNotifications(0);
  }, []);

  const persistSession = useCallback((authResponse) => {
    localStorage.setItem('if_access_token', authResponse.accessToken);
    if (authResponse.refreshToken) {
      localStorage.setItem('if_refresh_token', authResponse.refreshToken);
    }
    localStorage.setItem('if_user', JSON.stringify(authResponse.user));
    setToken(authResponse.accessToken);
    setUser(authResponse.user);
  }, []);

  const refreshUnreadCount = useCallback(async () => {
    if (!localStorage.getItem('if_access_token')) return;
    try {
      const count = await userService.getUnreadCount();
      setUnreadNotifications(count);
    } catch {
      // ignore silent fetch failure
    }
  }, []);

  useEffect(() => {
    const handleExpired = () => clearSession();
    window.addEventListener('if-auth-expired', handleExpired);
    return () => window.removeEventListener('if-auth-expired', handleExpired);
  }, [clearSession]);

  useEffect(() => {
    if (!user || !token) return;
    refreshUnreadCount();

    const client = createStompClient(token, (stompClient) => {
      stompClient.subscribe(`/topic/customers/${user.id}/notifications`, (message) => {
        try {
          const payload = JSON.parse(message.body);
          setUnreadNotifications((prev) => prev + 1);
          toast.info(`${payload.title}: ${payload.message}`, { toastId: `notif-${payload.id}` });
        } catch {
          // ignore malformed payload
        }
      });
    });

    client.activate();
    return () => {
      if (client.active) {
        client.deactivate();
      }
    };
  }, [user?.id, token, refreshUnreadCount]);

  const login = async (credentials) => {
    setLoading(true);
    try {
      const res = await authService.login(credentials);
      persistSession(res);
      return res;
    } finally {
      setLoading(false);
    }
  };

  const register = async (payload) => {
    setLoading(true);
    try {
      const res = await authService.register(payload);
      persistSession(res);
      return res;
    } finally {
      setLoading(false);
    }
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('if_refresh_token');
    try {
      await authService.logout(refreshToken);
    } catch {
      // still clear local session
    } finally {
      clearSession();
    }
  };

  const updateUserState = (updatedUser) => {
    localStorage.setItem('if_user', JSON.stringify(updatedUser));
    setUser(updatedUser);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isAuthenticated: Boolean(user && token),
        unreadNotifications,
        setUnreadNotifications,
        refreshUnreadCount,
        login,
        register,
        logout,
        updateUserState
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};
