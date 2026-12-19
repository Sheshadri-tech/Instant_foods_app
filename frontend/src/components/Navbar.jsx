import React from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { FaShoppingCart, FaBell, FaUserCircle, FaUtensils, FaSignOutAlt } from 'react-icons/fa';
import { useAuth } from '../contexts/AuthContext';
import { useCart } from '../contexts/CartContext';

const Navbar = () => {
  const { user, isAuthenticated, unreadNotifications, logout } = useAuth();
  const { cart } = useCart();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const dashboardLink = () => {
    if (!user) return '/';
    if (user.role === 'RESTAURANT_OWNER') return '/restaurant/dashboard';
    if (user.role === 'DELIVERY_PARTNER') return '/delivery/dashboard';
    if (user.role === 'ADMIN') return '/admin/dashboard';
    return '/my-orders';
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-white sticky-top border-bottom py-2 shadow-sm">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2 fw-bold fs-4 text-dark" to="/">
          <span className="bg-orange text-white rounded-3 p-2 d-inline-flex align-items-center justify-content-center">
            <FaUtensils size={18} />
          </span>
          <span>
            Instant<span className="text-orange">_Foods</span>
          </span>
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#mainNavbar"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="mainNavbar">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-4 gap-lg-2">
            <li className="nav-item">
              <NavLink className="nav-link fw-medium" to="/">Home</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link fw-medium" to="/restaurants">Restaurants</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link fw-medium" to="/about">About</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link fw-medium" to="/contact">Contact</NavLink>
            </li>
          </ul>

          <div className="d-flex align-items-center gap-3">
            {isAuthenticated && user?.role === 'CUSTOMER' && (
              <Link to="/cart" className="btn btn-light position-relative rounded-pill px-3 py-2 border">
                <FaShoppingCart className="text-orange me-1" />
                <span className="fw-semibold">Cart</span>
                {cart?.totalItems > 0 && (
                  <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-orange">
                    {cart.totalItems}
                  </span>
                )}
              </Link>
            )}

            {isAuthenticated ? (
              <>
                <Link to="/notifications" className="btn btn-light position-relative rounded-circle p-2 border" title="Notifications">
                  <FaBell size={18} className="text-dark" />
                  {unreadNotifications > 0 && (
                    <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                      {unreadNotifications > 9 ? '9+' : unreadNotifications}
                    </span>
                  )}
                </Link>

                <div className="dropdown">
                  <button
                    className="btn btn-outline-secondary dropdown-toggle d-flex align-items-center gap-2 rounded-pill px-3"
                    type="button"
                    data-bs-toggle="dropdown"
                  >
                    <FaUserCircle size={18} className="text-orange" />
                    <span className="fw-semibold text-truncate" style={{ maxWidth: 120 }}>
                      {user.fullName}
                    </span>
                  </button>
                  <ul className="dropdown-menu dropdown-menu-end shadow border-0 rounded-3 mt-2">
                    <li>
                      <span className="dropdown-item-text small text-muted">{user.role.replace('_', ' ')}</span>
                    </li>
                    <li><hr className="dropdown-divider" /></li>
                    <li>
                      <Link className="dropdown-item" to={dashboardLink()}>
                        {user.role === 'CUSTOMER' ? 'My Orders' : 'Dashboard'}
                      </Link>
                    </li>
                    {user.role === 'CUSTOMER' && (
                      <>
                        <li><Link className="dropdown-item" to="/profile">Profile</Link></li>
                        <li><Link className="dropdown-item" to="/addresses">Saved Addresses</Link></li>
                      </>
                    )}
                    <li><Link className="dropdown-item" to="/notifications">Notifications</Link></li>
                    <li><hr className="dropdown-divider" /></li>
                    <li>
                      <button className="dropdown-item text-danger d-flex align-items-center gap-2" onClick={handleLogout}>
                        <FaSignOutAlt /> Logout
                      </button>
                    </li>
                  </ul>
                </div>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-outline-orange px-3 py-2">Login</Link>
                <Link to="/register" className="btn btn-orange px-3 py-2">Sign Up</Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
