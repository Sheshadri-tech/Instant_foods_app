import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaUserPlus } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import { useAuth } from '../../contexts/AuthContext';
import { extractErrorMessage } from '../../services/api';

const Register = () => {
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: '',
    role: 'CUSTOMER',
    streetAddress: '',
    city: '',
    state: '',
    postalCode: '',
    vehicleType: 'Motorcycle',
    vehicleNumber: '',
    licenseNumber: ''
  });
  const [submitting, setSubmitting] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();

  const updateField = (field, val) => setForm((prev) => ({ ...prev, [field]: val }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (form.password !== form.confirmPassword) {
      toast.error('Password and Confirm Password do not match');
      return;
    }
    setSubmitting(true);
    try {
      const authRes = await register(form);
      toast.success('Account created successfully!');
      navigate(authRes.redirectPath || '/', { replace: true });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-5 flex-grow-1">
        <div className="row justify-content-center">
          <div className="col-lg-7">
            <div className="if-card p-4 p-md-5 shadow-sm">
              <div className="text-center mb-4">
                <h3 className="fw-bold">Create Your Account</h3>
                <p className="text-muted small">Join Instant_Foods as a Customer, Restaurant Owner, or Delivery Partner</p>
              </div>

              <form onSubmit={handleSubmit}>
                <div className="row g-3">
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Full Name *</label>
                    <input
                      type="text"
                      className="form-control"
                      value={form.fullName}
                      onChange={(e) => updateField('fullName', e.target.value)}
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Account Role *</label>
                    <select
                      className="form-select"
                      value={form.role}
                      onChange={(e) => updateField('role', e.target.value)}
                    >
                      <option value="CUSTOMER">Customer</option>
                      <option value="RESTAURANT_OWNER">Restaurant Owner</option>
                      <option value="DELIVERY_PARTNER">Delivery Partner</option>
                    </select>
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Email Address *</label>
                    <input
                      type="email"
                      className="form-control"
                      value={form.email}
                      onChange={(e) => updateField('email', e.target.value)}
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Phone Number *</label>
                    <input
                      type="tel"
                      className="form-control"
                      value={form.phone}
                      onChange={(e) => updateField('phone', e.target.value)}
                      placeholder="10-digit mobile number"
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Password *</label>
                    <input
                      type="password"
                      className="form-control"
                      value={form.password}
                      onChange={(e) => updateField('password', e.target.value)}
                      required
                    />
                    <div className="form-text" style={{ fontSize: '0.72rem' }}>
                      Min 8 chars with uppercase, lowercase, number, and symbol.
                    </div>
                  </div>
                  <div className="col-md-6">
                    <label className="form-label fw-semibold small">Confirm Password *</label>
                    <input
                      type="password"
                      className="form-control"
                      value={form.confirmPassword}
                      onChange={(e) => updateField('confirmPassword', e.target.value)}
                      required
                    />
                  </div>

                  {form.role === 'CUSTOMER' && (
                    <>
                      <div className="col-12 mt-4">
                        <h6 className="fw-bold text-muted mb-0">Delivery Address (Optional)</h6>
                      </div>
                      <div className="col-md-8">
                        <label className="form-label small">Street Address</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.streetAddress}
                          onChange={(e) => updateField('streetAddress', e.target.value)}
                        />
                      </div>
                      <div className="col-md-4">
                        <label className="form-label small">Postal Code</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.postalCode}
                          onChange={(e) => updateField('postalCode', e.target.value)}
                        />
                      </div>
                      <div className="col-md-6">
                        <label className="form-label small">City</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.city}
                          onChange={(e) => updateField('city', e.target.value)}
                        />
                      </div>
                      <div className="col-md-6">
                        <label className="form-label small">State</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.state}
                          onChange={(e) => updateField('state', e.target.value)}
                        />
                      </div>
                    </>
                  )}

                  {form.role === 'DELIVERY_PARTNER' && (
                    <>
                      <div className="col-12 mt-4">
                        <h6 className="fw-bold text-muted mb-0">Vehicle Details</h6>
                      </div>
                      <div className="col-md-4">
                        <label className="form-label small">Vehicle Type *</label>
                        <select
                          className="form-select"
                          value={form.vehicleType}
                          onChange={(e) => updateField('vehicleType', e.target.value)}
                        >
                          <option value="Motorcycle">Motorcycle</option>
                          <option value="Scooter">Scooter</option>
                          <option value="Bicycle">Bicycle</option>
                          <option value="Car">Car</option>
                        </select>
                      </div>
                      <div className="col-md-4">
                        <label className="form-label small">Vehicle Number *</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.vehicleNumber}
                          onChange={(e) => updateField('vehicleNumber', e.target.value)}
                          placeholder="KA-01-AB-1234"
                          required
                        />
                      </div>
                      <div className="col-md-4">
                        <label className="form-label small">License Number *</label>
                        <input
                          type="text"
                          className="form-control"
                          value={form.licenseNumber}
                          onChange={(e) => updateField('licenseNumber', e.target.value)}
                          required
                        />
                      </div>
                    </>
                  )}
                </div>

                <button
                  type="submit"
                  className="btn btn-orange btn-lg w-100 mt-4 d-flex align-items-center justify-content-center gap-2"
                  disabled={submitting}
                >
                  <FaUserPlus /> {submitting ? 'Creating Account...' : 'Create Account'}
                </button>
              </form>

              <p className="text-center small text-muted mt-4 mb-0">
                Already have an account? <Link to="/login" className="text-orange fw-bold">Sign In</Link>
              </p>
            </div>
          </div>
        </div>
      </main>
      <Footer />
    </div>
  );
};

export default Register;
