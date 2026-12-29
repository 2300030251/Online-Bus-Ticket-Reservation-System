import { useState, useEffect } from 'react';
import api, { extractErrorMessage } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function NotificationsPage() {
  const { refreshUnread } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    api.get('/notifications/my')
      .then(({ data }) => setItems(Array.isArray(data) ? data : []))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    await api.patch(`/notifications/${id}/read`);
    load();
    refreshUnread();
  };

  const markAllRead = async () => {
    await api.patch('/notifications/my/read-all');
    load();
    refreshUnread();
  };

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h3 className="fw-bold mb-1">Notifications Inbox</h3>
          <p className="text-muted small mb-0">Real-time events delivered asynchronously via Apache Kafka topics.</p>
        </div>
        <button className="btn btn-sm btn-outline-primary" onClick={markAllRead}>
          <i className="bi bi-check2-all me-1" /> Mark All Read
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {loading ? (
        <div className="text-center py-5"><div className="spinner-border text-danger" /></div>
      ) : items.length === 0 ? (
        <div className="bc-card p-5 text-center text-muted">
          <i className="bi bi-bell-slash fs-1 d-block mb-2" />
          No notifications yet. Book a ticket to see Kafka-driven alerts appear here!
        </div>
      ) : (
        <div className="d-flex flex-column gap-2">
          {items.map((n) => (
            <div key={n.id} className={`bc-card p-3 d-flex justify-content-between align-items-start gap-3 ${!n.read ? 'border-start border-4 border-danger' : ''}`}>
              <div>
                <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
                  <span className="badge bg-dark">{n.channel}</span>
                  <span className="badge bg-secondary-subtle text-secondary">{n.eventType}</span>
                  {n.pnr && <span className="badge bg-danger-subtle text-danger">PNR {n.pnr}</span>}
                  {!n.read && <span className="badge bg-primary">NEW</span>}
                </div>
                <h6 className="fw-bold mb-1">{n.title}</h6>
                <p className="small text-muted mb-1">{n.message}</p>
                <div className="text-muted" style={{ fontSize: '0.75rem' }}>
                  {n.createdAt ? new Date(n.createdAt).toLocaleString('en-IN') : ''}
                </div>
              </div>
              {!n.read && (
                <button className="btn btn-sm btn-light border text-nowrap" onClick={() => markRead(n.id)}>
                  Mark Read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
