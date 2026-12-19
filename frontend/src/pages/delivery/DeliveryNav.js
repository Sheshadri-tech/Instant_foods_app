import {
  FaTachometerAlt,
  FaMotorcycle,
  FaHistory,
  FaRupeeSign,
  FaUserCog
} from 'react-icons/fa';

export const DELIVERY_NAV_ITEMS = [
  { to: '/delivery/dashboard', label: 'Dashboard', icon: FaTachometerAlt, end: true },
  { to: '/delivery/assigned', label: 'Assigned Deliveries', icon: FaMotorcycle },
  { to: '/delivery/history', label: 'Delivery History', icon: FaHistory },
  { to: '/delivery/earnings', label: 'Earnings', icon: FaRupeeSign },
  { to: '/delivery/profile', label: 'Profile & Vehicle', icon: FaUserCog }
];
