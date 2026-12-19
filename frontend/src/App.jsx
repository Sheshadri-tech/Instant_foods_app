import React from 'react';
import { BrowserRouter } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import { CartProvider } from './contexts/CartContext';
import AppRoutes from './routes/AppRoutes';
import NotificationToast from './components/NotificationToast';

const App = () => (
  <BrowserRouter>
    <AuthProvider>
      <CartProvider>
        <AppRoutes />
        <NotificationToast />
      </CartProvider>
    </AuthProvider>
  </BrowserRouter>
);

export default App;
