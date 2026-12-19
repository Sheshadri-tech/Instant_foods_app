import React from 'react';
import { FaBolt, FaShieldAlt, FaUtensils } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';

const About = () => (
  <div className="d-flex flex-column min-vh-100">
    <Navbar />
    <main className="container py-5 flex-grow-1">
      <div className="if-hero p-5 mb-5">
        <h1 className="fw-bold mb-3">About Instant<span className="text-orange">_Foods</span></h1>
        <p className="lead opacity-75 mb-0" style={{ maxWidth: 680 }}>
          Instant_Foods connects hungry customers, neighborhood kitchens, and local delivery partners on one real-time platform powered by live WebSocket tracking.
        </p>
      </div>
      <div className="row g-4">
        <div className="col-md-4">
          <div className="if-card p-4 h-100">
            <FaBolt size={28} className="text-orange mb-3" />
            <h5 className="fw-bold">Real-Time Tracking</h5>
            <p className="text-muted small mb-0">Instant kitchen confirmation, prep updates, and live delivery status over STOMP WebSockets.</p>
          </div>
        </div>
        <div className="col-md-4">
          <div className="if-card p-4 h-100">
            <FaUtensils size={28} className="text-orange mb-3" />
            <h5 className="fw-bold">Curated Kitchens</h5>
            <p className="text-muted small mb-0">Every restaurant partner is verified by platform administrators for quality and reliability.</p>
          </div>
        </div>
        <div className="col-md-4">
          <div className="if-card p-4 h-100">
            <FaShieldAlt size={28} className="text-orange mb-3" />
            <h5 className="fw-bold">Verified Payments</h5>
            <p className="text-muted small mb-0">Secure Cash on Delivery and server-verified Razorpay online transactions.</p>
          </div>
        </div>
      </div>
    </main>
    <Footer />
  </div>
);

export default About;
