import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import { FaBell, FaCheckDouble } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import LoadingSpinner from '../../components/LoadingSpinner';
import EmptyState from '../../components/EmptyState';
import { userService } from '../../services/userService';
import { useAuth } from '../../contexts/AuthContext';

const Notifications = () => {
  const { setUnreadNotifications } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    try {
      setLoading(true);
      const data = await userService.getNotifications({ page: 0, size: 30 });
      setNotifications(data?.content || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleMarkRead = async (id) => {
    await userService.markNotificationRead(id);
    setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    setUnreadNotifications((prev) => Math.max(0, prev - 1));
  };

  const handleMarkAllRead = async () => {
    await userService.markAllNotificationsRead();
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    setUnreadNotifications(0);
    toast.success('All notifications marked as read');
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <h2 className="fw-bold mb-0"><FaBell className="text-orange me-2" />Notifications</h2>
          {notifications.length > 0 && (
            <button className="btn btn-outline-orange btn-sm d-flex align-items-center gap-1" onClick={handleMarkAllRead}>
              <FaCheckDouble /> Mark All Read
            </button>
          )}
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : notifications.length === 0 ? (
          <EmptyState icon={FaBell} title="No notifications yet" message="Real-time order and delivery updates will appear here." />
        ) : (
          <div className="d-flex flex-column gap-3">
            {notifications.map((n) => (
              <div
                key={n.id}
                className={`if-card p-3 d-flex justify-content-between align-items-start ${!n.read ? 'bg-orange-soft' : ''}`}
              >
                <div>
                  <div className="d-flex align-items-center gap-2">
                    <span className="fw-bold">{n.title}</span>
                    {!n.read && <span className="badge bg-orange">New</span>}
                  </div>
                  <p className="small text-muted mb-1 mt-1">{n.message}</p>
                  <small className="text-muted" style={{ fontSize: '0.75rem' }}>
                    {new Date(n.createdAt).toLocaleString()}
                  </small>
                </div>
                {!n.read && (
                  <button className="btn btn-sm btn-light border" onClick={() => handleMarkRead(n.id)}>
                    Mark read
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </main>
      <Footer />
    </div>
  );
};

export default Notifications;
