import {
  FaTachometerAlt,
  FaUsers,
  FaStore,
  FaCheckDouble,
  FaUtensils,
  FaClipboardList,
  FaCreditCard,
  FaTags,
  FaStar,
  FaExclamationCircle,
  FaChartLine
} from 'react-icons/fa';

export const ADMIN_NAV_ITEMS = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: FaTachometerAlt, end: true },
  { to: '/admin/users', label: 'Users & Partners', icon: FaUsers },
  { to: '/admin/restaurants', label: 'Restaurants', icon: FaStore },
  { to: '/admin/approvals', label: 'Approvals', icon: FaCheckDouble },
  { to: '/admin/foods', label: 'Foods & Categories', icon: FaUtensils },
  { to: '/admin/orders', label: 'Orders', icon: FaClipboardList },
  { to: '/admin/payments', label: 'Payments', icon: FaCreditCard },
  { to: '/admin/coupons', label: 'Coupons', icon: FaTags },
  { to: '/admin/reviews', label: 'Reviews', icon: FaStar },
  { to: '/admin/complaints', label: 'Complaints', icon: FaExclamationCircle },
  { to: '/admin/reports', label: 'Reports', icon: FaChartLine }
];
