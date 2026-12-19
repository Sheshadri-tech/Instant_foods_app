import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FaBell, FaSignOutAlt, FaHome } from 'react-icons/fa';
import { useAuth } from '../contexts/AuthContext';

const DashboardNavbar = ({ pageTitle }) => {
  const { user, unreadNotifications, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <header className="bg-white border-bottom px-4 py-3 d-flex justify-content-between align-items-center">
      <h5 className="fw-bold mb-0 text-dark">{pageTitle}</h5>

      <div className="d-flex align-items-center gap-3">
        <Link to="/" className="btn btn-light btn-sm border rounded-pill px-3 d-flex align-items-center gap-1">
          <FaHome size={13} /> Storefront
        </Link>
        <Link to="/notifications" className="btn btn-light btn-sm border rounded-circle p-2 position-relative">
          <FaBell size={15} />
          {unreadNotifications > 0 && (
            <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
              {unreadNotifications}
            </span>
          )}
        </Link>
        <div className="d-none d-sm-block text-end">
          <div className="fw-semibold small lh-1">{user?.fullName}</div>
          <small className="text-muted" style={{ fontSize: '0.72rem' }}>{user?.role?.replace('_', ' ')}</small>
        </div>
        <button className="btn btn-outline-danger btn-sm rounded-pill px-3 d-flex align-items-center gap-1" onClick={handleLogout}>
          <FaSignOutAlt size={13} /> Logout
        </button>
      </div>
    </header>
  );
};

export default DashboardNavbar;
