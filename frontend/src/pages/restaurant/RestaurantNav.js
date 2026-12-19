import {
  FaTachometerAlt,
  FaStore,
  FaUtensils,
  FaTags,
  FaBell,
  FaHistory,
  FaChartBar
} from 'react-icons/fa';

export const RESTAURANT_NAV_ITEMS = [
  { to: '/restaurant/dashboard', label: 'Dashboard', icon: FaTachometerAlt, end: true },
  { to: '/restaurant/orders/incoming', label: 'Incoming Orders', icon: FaBell },
  { to: '/restaurant/orders/history', label: 'Order History', icon: FaHistory },
  { to: '/restaurant/foods', label: 'Food Menu', icon: FaUtensils },
  { to: '/restaurant/categories', label: 'Categories', icon: FaTags },
  { to: '/restaurant/profile', label: 'Restaurant Profile', icon: FaStore },
  { to: '/restaurant/reports', label: 'Reports', icon: FaChartBar }
];
