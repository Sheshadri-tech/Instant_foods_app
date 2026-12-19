import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaUtensils, FaSignInAlt } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import { useAuth } from '../../contexts/AuthContext';
import { extractErrorMessage } from '../../services/api';

const Login = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const authRes = await login({ email, password });
      toast.success(`Welcome back, ${authRes.user.fullName}!`);
      navigate(authRes.redirectPath || '/', { replace: true });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Invalid email or password'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container my-auto py-5">
        <div className="row justify-content-center">
          <div className="col-md-6 col-lg-5">
            <div className="if-card p-4 p-md-5 shadow-sm">
              <div className="text-center mb-4">
                <span className="bg-orange text-white rounded-4 p-3 d-inline-flex mb-3">
                  <FaUtensils size={24} />
                </span>
                <h3 className="fw-bold">Welcome Back</h3>
                <p className="text-muted small">Sign in to your Instant_Foods account</p>
              </div>

              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label fw-semibold small">Email Address</label>
                  <input
                    type="email"
                    className="form-control form-control-lg rounded-3"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="you@example.com"
                    required
                  />
                </div>
                <div className="mb-4">
                  <label className="form-label fw-semibold small">Password</label>
                  <input
                    type="password"
                    className="form-control form-control-lg rounded-3"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter your password"
                    required
                  />
                </div>
                <button
                  type="submit"
                  className="btn btn-orange btn-lg w-100 d-flex align-items-center justify-content-center gap-2"
                  disabled={submitting}
                >
                  <FaSignInAlt /> {submitting ? 'Signing in...' : 'Sign In'}
                </button>
              </form>

              <p className="text-center small text-muted mt-4 mb-0">
                New to Instant_Foods?{' '}
                <Link to="/register" className="text-orange fw-bold">Create an account</Link>
              </p>
            </div>
          </div>
        </div>
      </main>
      <Footer />
    </div>
  );
};

export default Login;
