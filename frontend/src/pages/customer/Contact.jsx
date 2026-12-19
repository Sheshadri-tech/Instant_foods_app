import React, { useState } from 'react';
import { toast } from 'react-toastify';
import { FaHeadset, FaPaperPlane } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import { useAuth } from '../../contexts/AuthContext';
import { userService } from '../../services/userService';
import { extractErrorMessage } from '../../services/api';

const Contact = () => {
  const { isAuthenticated } = useAuth();
  const [form, setForm] = useState({ subject: '', description: '', orderId: '' });
  const [sending, setSending] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) {
      toast.info('Please sign in to submit a support ticket.');
      return;
    }
    setSending(true);
    try {
      await userService.createComplaint({
        subject: form.subject,
        description: form.description,
        orderId: form.orderId ? Number(form.orderId) : null
      });
      toast.success('Support ticket submitted! Our team will respond shortly.');
      setForm({ subject: '', description: '', orderId: '' });
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-5 flex-grow-1">
        <div className="row justify-content-center">
          <div className="col-lg-7">
            <div className="if-card p-4 p-md-5">
              <div className="d-flex align-items-center gap-3 mb-4">
                <span className="bg-orange-soft text-orange p-3 rounded-4"><FaHeadset size={24} /></span>
                <div>
                  <h3 className="fw-bold mb-0">Contact &amp; Support</h3>
                  <p className="text-muted small mb-0">Have an issue with an order? File a support ticket below.</p>
                </div>
              </div>

              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Subject *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={form.subject}
                    onChange={(e) => setForm({ ...form, subject: e.target.value })}
                    placeholder="e.g., Missing item or payment question"
                    required
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Order ID (Optional)</label>
                  <input
                    type="number"
                    className="form-control"
                    value={form.orderId}
                    onChange={(e) => setForm({ ...form, orderId: e.target.value })}
                    placeholder="Numeric order ID if applicable"
                  />
                </div>
                <div className="mb-4">
                  <label className="form-label small fw-semibold">Message / Complaint Details *</label>
                  <textarea
                    className="form-control"
                    rows="4"
                    value={form.description}
                    onChange={(e) => setForm({ ...form, description: e.target.value })}
                    required
                  />
                </div>
                <button type="submit" className="btn btn-orange px-4 d-flex align-items-center gap-2" disabled={sending}>
                  <FaPaperPlane /> {sending ? 'Submitting...' : 'Submit Ticket'}
                </button>
              </form>
            </div>
          </div>
        </div>
      </main>
      <Footer />
    </div>
  );
};

export default Contact;
