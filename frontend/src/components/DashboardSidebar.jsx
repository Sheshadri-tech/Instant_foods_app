import React from 'react';
import { NavLink, Link } from 'react-router-dom';
import { FaUtensils } from 'react-icons/fa';

const DashboardSidebar = ({ title, navItems = [] }) => {
  return (
    <aside className="if-sidebar p-3">
      <Link to="/" className="d-flex align-items-center gap-2 text-white mb-4 px-2 py-1">
        <span className="bg-orange rounded-3 p-2 d-inline-flex">
          <FaUtensils size={16} />
        </span>
        <div>
          <div className="fw-bold lh-1">Instant<span className="text-orange">_Foods</span></div>
          <small className="text-secondary" style={{ fontSize: '0.72rem' }}>{title}</small>
        </div>
      </Link>

      <nav className="nav flex-column flex-grow-1">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            >
              {Icon && <Icon size={16} />}
              <span>{item.label}</span>
            </NavLink>
          );
        })}
      </nav>
    </aside>
  );
};

export default DashboardSidebar;
