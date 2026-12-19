import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

export const ProtectedRoute = ({ allowedRoles, children }) => {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user?.role)) {
    const redirectMap = {
      CUSTOMER: '/',
      RESTAURANT_OWNER: '/restaurant/dashboard',
      DELIVERY_PARTNER: '/delivery/dashboard',
      ADMIN: '/admin/dashboard'
    };
    return <Navigate to={redirectMap[user?.role] || '/'} replace />;
  }

  return children;
};
