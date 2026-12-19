import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { ProtectedRoute } from './ProtectedRoute';

// Customer & Public Pages
import Home from '../pages/customer/Home';
import Login from '../pages/customer/Login';
import Register from '../pages/customer/Register';
import Restaurants from '../pages/customer/Restaurants';
import RestaurantDetails from '../pages/customer/RestaurantDetails';
import FoodDetails from '../pages/customer/FoodDetails';
import Cart from '../pages/customer/Cart';
import Checkout from '../pages/customer/Checkout';
import OrderTracking from '../pages/customer/OrderTracking';
import MyOrders from '../pages/customer/MyOrders';
import Profile from '../pages/customer/Profile';
import AddressManagement from '../pages/customer/AddressManagement';
import Notifications from '../pages/customer/Notifications';
import About from '../pages/customer/About';
import Contact from '../pages/customer/Contact';

// Restaurant Owner Pages
import RestaurantDashboard from '../pages/restaurant/RestaurantDashboard';
import RestaurantProfile from '../pages/restaurant/RestaurantProfile';
import FoodManagement from '../pages/restaurant/FoodManagement';
import AddFood from '../pages/restaurant/AddFood';
import EditFood from '../pages/restaurant/EditFood';
import CategoryManagement from '../pages/restaurant/CategoryManagement';
import IncomingOrders from '../pages/restaurant/IncomingOrders';
import OrderHistory from '../pages/restaurant/OrderHistory';
import RestaurantReports from '../pages/restaurant/RestaurantReports';

// Delivery Partner Pages
import DeliveryDashboard from '../pages/delivery/DeliveryDashboard';
import AssignedOrders from '../pages/delivery/AssignedOrders';
import DeliveryDetails from '../pages/delivery/DeliveryDetails';
import DeliveryHistory from '../pages/delivery/DeliveryHistory';
import Earnings from '../pages/delivery/Earnings';
import DeliveryProfile from '../pages/delivery/DeliveryProfile';

// Admin Pages
import AdminDashboard from '../pages/admin/AdminDashboard';
import UserManagement from '../pages/admin/UserManagement';
import RestaurantManagement from '../pages/admin/RestaurantManagement';
import RestaurantApprovals from '../pages/admin/RestaurantApprovals';
import AdminFoodManagement from '../pages/admin/AdminFoodManagement';
import OrderManagement from '../pages/admin/OrderManagement';
import PaymentManagement from '../pages/admin/PaymentManagement';
import CouponManagement from '../pages/admin/CouponManagement';
import ReviewManagement from '../pages/admin/ReviewManagement';
import ComplaintManagement from '../pages/admin/ComplaintManagement';
import Reports from '../pages/admin/Reports';

const AppRoutes = () => (
  <Routes>
    {/* Public Storefront */}
    <Route path="/" element={<Home />} />
    <Route path="/login" element={<Login />} />
    <Route path="/register" element={<Register />} />
    <Route path="/restaurants" element={<Restaurants />} />
    <Route path="/restaurants/:id" element={<RestaurantDetails />} />
    <Route path="/foods/:id" element={<FoodDetails />} />
    <Route path="/about" element={<About />} />
    <Route path="/contact" element={<Contact />} />

    {/* Shared Authenticated */}
    <Route path="/notifications" element={
      <ProtectedRoute><Notifications /></ProtectedRoute>
    } />
    <Route path="/profile" element={
      <ProtectedRoute><Profile /></ProtectedRoute>
    } />

    {/* Customer Routes */}
    <Route path="/cart" element={
      <ProtectedRoute allowedRoles={['CUSTOMER']}><Cart /></ProtectedRoute>
    } />
    <Route path="/checkout" element={
      <ProtectedRoute allowedRoles={['CUSTOMER']}><Checkout /></ProtectedRoute>
    } />
    <Route path="/my-orders" element={
      <ProtectedRoute allowedRoles={['CUSTOMER']}><MyOrders /></ProtectedRoute>
    } />
    <Route path="/orders/:id" element={
      <ProtectedRoute allowedRoles={['CUSTOMER', 'ADMIN', 'RESTAURANT_OWNER', 'DELIVERY_PARTNER']}><OrderTracking /></ProtectedRoute>
    } />
    <Route path="/addresses" element={
      <ProtectedRoute allowedRoles={['CUSTOMER']}><AddressManagement /></ProtectedRoute>
    } />

    {/* Restaurant Owner Routes */}
    <Route path="/restaurant/dashboard" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><RestaurantDashboard /></ProtectedRoute>
    } />
    <Route path="/restaurant/profile" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><RestaurantProfile /></ProtectedRoute>
    } />
    <Route path="/restaurant/foods" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><FoodManagement /></ProtectedRoute>
    } />
    <Route path="/restaurant/foods/add" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><AddFood /></ProtectedRoute>
    } />
    <Route path="/restaurant/foods/edit/:id" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><EditFood /></ProtectedRoute>
    } />
    <Route path="/restaurant/categories" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><CategoryManagement /></ProtectedRoute>
    } />
    <Route path="/restaurant/orders/incoming" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><IncomingOrders /></ProtectedRoute>
    } />
    <Route path="/restaurant/orders/history" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><OrderHistory /></ProtectedRoute>
    } />
    <Route path="/restaurant/reports" element={
      <ProtectedRoute allowedRoles={['RESTAURANT_OWNER']}><RestaurantReports /></ProtectedRoute>
    } />

    {/* Delivery Partner Routes */}
    <Route path="/delivery/dashboard" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><DeliveryDashboard /></ProtectedRoute>
    } />
    <Route path="/delivery/assigned" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><AssignedOrders /></ProtectedRoute>
    } />
    <Route path="/delivery/details/:id" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><DeliveryDetails /></ProtectedRoute>
    } />
    <Route path="/delivery/history" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><DeliveryHistory /></ProtectedRoute>
    } />
    <Route path="/delivery/earnings" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><Earnings /></ProtectedRoute>
    } />
    <Route path="/delivery/profile" element={
      <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}><DeliveryProfile /></ProtectedRoute>
    } />

    {/* Admin Routes */}
    <Route path="/admin/dashboard" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>
    } />
    <Route path="/admin/users" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><UserManagement /></ProtectedRoute>
    } />
    <Route path="/admin/restaurants" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><RestaurantManagement /></ProtectedRoute>
    } />
    <Route path="/admin/approvals" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><RestaurantApprovals /></ProtectedRoute>
    } />
    <Route path="/admin/foods" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><AdminFoodManagement /></ProtectedRoute>
    } />
    <Route path="/admin/orders" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><OrderManagement /></ProtectedRoute>
    } />
    <Route path="/admin/payments" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><PaymentManagement /></ProtectedRoute>
    } />
    <Route path="/admin/coupons" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><CouponManagement /></ProtectedRoute>
    } />
    <Route path="/admin/reviews" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><ReviewManagement /></ProtectedRoute>
    } />
    <Route path="/admin/complaints" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><ComplaintManagement /></ProtectedRoute>
    } />
    <Route path="/admin/reports" element={
      <ProtectedRoute allowedRoles={['ADMIN']}><Reports /></ProtectedRoute>
    } />

    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes>
);

export default AppRoutes;
