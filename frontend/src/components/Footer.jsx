import React from 'react';
import { Link } from 'react-router-dom';
import { FaUtensils, FaPhoneAlt, FaEnvelope, FaMapMarkerAlt } from 'react-icons/fa';

const Footer = () => {
  return (
    <footer className="bg-charcoal text-light pt-5 pb-4 mt-auto">
      <div className="container">
        <div className="row g-4">
          <div className="col-lg-4">
            <div className="d-flex align-items-center gap-2 mb-3">
              <span className="bg-orange text-white rounded-3 p-2 d-inline-flex">
                <FaUtensils size={18} />
              </span>
              <h5 className="mb-0 fw-bold">
                Instant<span className="text-orange">_Foods</span>
              </h5>
            </div>
            <p className="text-secondary small">
              Freshly prepared meals delivered fast from top-rated neighborhood kitchens with real-time live order tracking.
            </p>
          </div>
          <div className="col-6 col-lg-2">
            <h6 className="fw-bold mb-3">Explore</h6>
            <ul className="list-unstyled small d-flex flex-column gap-2">
              <li><Link to="/" className="text-secondary">Home</Link></li>
              <li><Link to="/restaurants" className="text-secondary">Restaurants</Link></li>
              <li><Link to="/about" className="text-secondary">About Us</Link></li>
              <li><Link to="/contact" className="text-secondary">Support</Link></li>
            </ul>
          </div>
          <div className="col-6 col-lg-3">
            <h6 className="fw-bold mb-3">Partner With Us</h6>
            <ul className="list-unstyled small d-flex flex-column gap-2">
              <li><Link to="/register" className="text-secondary">Add Your Restaurant</Link></li>
              <li><Link to="/register" className="text-secondary">Become a Delivery Partner</Link></li>
              <li><Link to="/login" className="text-secondary">Partner Portal</Link></li>
            </ul>
          </div>
          <div className="col-lg-3">
            <h6 className="fw-bold mb-3">Contact</h6>
            <ul className="list-unstyled small text-secondary d-flex flex-column gap-2">
              <li><FaMapMarkerAlt className="text-orange me-2" /> Indiranagar, Bengaluru, IN</li>
              <li><FaPhoneAlt className="text-orange me-2" /> +91 80 4123 4567</li>
              <li><FaEnvelope className="text-orange me-2" /> support@instantfoods.com</li>
            </ul>
          </div>
        </div>
        <hr className="border-secondary my-4" />
        <div className="d-flex flex-column flex-sm-row justify-content-between align-items-center small text-secondary">
          <span>&copy; {new Date().getFullYear()} Instant_Foods. All rights reserved.</span>
          <span>Powered by Spring Boot 3, Hibernate ORM &amp; React</span>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
