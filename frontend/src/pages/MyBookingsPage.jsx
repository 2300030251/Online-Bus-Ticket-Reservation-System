import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api, { extractErrorMessage, formatCurrency } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function MyBookingsPage() {
  const { refreshUnread } = useAuth();
  const [bookings, setBookings] = useState([]);
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelTarget, setCancelTarget] = useState(null);
  const [reason, setReason] = useState('Change of travel plans');
  const [cancelling, setCancelling] = useState(false);

  const loadBookings = () => {
    setLoading(true);
    api.get('/bookings/my')
      .then(({ data }) => setBookings(Array.isArray(data) ? data : []))
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const handleConfirmCancel = async () => {
    if (!cancelTarget) return;
    setCancelling(true);
    try {
      await api.post(`/bookings/${cancelTarget.id}/cancel`, { reason });
      setCancelTarget(null);
      loadBookings();
      refreshUnread();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to cancel booking.'));
    } finally {
      setCancelling(false);
    }
  };

  const visible = bookings.filter((b) => filter === 'ALL' || b.status === filter);

  return (
    <div className="container py-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <div>
          <h3 className="fw-bold mb-1">My Bookings</h3>
          <p className="text-muted small mb-0">View e-tickets, complete pending payments, or cancel with tiered refunds.</p>
        </div>
        <div className="btn-group btn-group-sm">
          {['ALL', 'CONFIRMED', 'PENDING_PAYMENT', 'CANCELLED'].map((st) => (
            <button
              key={st}
              className={`btn ${filter === st ? 'btn-bc-primary' : 'btn-outline-secondary'}`}
              onClick={() => setFilter(st)}
            >
              {st.replace('_', ' ')}
            </button>
          ))}
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {loading ? (
        <div className="text-center py-5"><div className="spinner-border text-danger" /></div>
      ) : visible.length === 0 ? (
        <div className="bc-card p-5 text-center">
          <i className="bi bi-ticket-perforated text-muted" style={{ fontSize: '3rem' }} />
          <h5 className="fw-bold mt-3">No bookings found</h5>
          <Link to="/" className="btn btn-bc-primary btn-sm mt-2">Book Your First Bus</Link>
        </div>
      ) : (
        <div className="d-flex flex-column gap-3">
          {visible.map((b) => (
            <div key={b.id} className="bc-card p-4">
              <div className="row align-items-center g-3">
                <div className="col-lg-5">
                  <div className="d-flex align-items-center gap-2 mb-1">
                    <span className="badge bg-dark">{b.pnr}</span>
                    <span className={`badge bg-${b.status === 'CONFIRMED' ? 'success' : b.status === 'CANCELLED' ? 'danger' : 'warning text-dark'}`}>
                      {b.status}
                    </span>
                    {b.refundStatus !== 'NONE' && (
                      <span className="badge bg-info text-dark">Refund: {b.refundStatus} ({formatCurrency(b.refundAmount)})</span>
                    )}
                  </div>
                  <h5 className="fw-bold mb-1">{b.sourceCity} → {b.destinationCity}</h5>
                  <div className="small text-muted">
                    {b.busName} &bull; {b.travelDate} at {String(b.departureTime).slice(0, 5)} &bull; Seats: <strong>{b.seatNumbers?.join(', ')}</strong>
                  </div>
                </div>
                <div className="col-lg-3 text-lg-center">
                  <div className="small text-muted">Total Amount</div>
                  <div className="fs-5 fw-bold">{formatCurrency(b.totalAmount)}</div>
                  <div className="small text-muted">Payment: {b.paymentStatus}</div>
                </div>
                <div className="col-lg-4 text-lg-end d-flex flex-wrap justify-content-lg-end gap-2">
                  <Link to={`/ticket/${b.pnr}`} className="btn btn-sm btn-outline-dark">
                    <i className="bi bi-ticket-detailed me-1" /> E-Ticket
                  </Link>
                  {b.status === 'PENDING_PAYMENT' && (
                    <Link to={`/checkout/${b.id}`} className="btn btn-sm btn-bc-primary">
                      Pay Now
                    </Link>
                  )}
                  {(b.status === 'CONFIRMED' || b.status === 'PENDING_PAYMENT') && (
                    <button className="btn btn-sm btn-outline-danger" onClick={() => setCancelTarget(b)}>
                      Cancel
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {cancelTarget && (
        <div className="modal d-block" tabIndex="-1" style={{ background: 'rgba(15,23,42,0.55)' }}>
          <div className="modal-dialog modal-dialog-centered">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title fw-bold">Cancel Booking ({cancelTarget.pnr})</h5>
                <button className="btn-close" onClick={() => setCancelTarget(null)} />
              </div>
              <div className="modal-body">
                <p className="small text-muted">
                  Tiered refund policy applies automatically (90% if ≥24h before departure, 75% for 12–24h, 50% for 6–12h, 25% under 6h).
                </p>
                <label className="form-label small fw-semibold">Reason for cancellation</label>
                <input className="form-control" value={reason} onChange={(e) => setReason(e.target.value)} />
              </div>
              <div className="modal-footer">
                <button className="btn btn-light" onClick={() => setCancelTarget(null)}>Keep Ticket</button>
                <button className="btn btn-danger" onClick={handleConfirmCancel} disabled={cancelling}>
                  {cancelling ? 'Cancelling...' : 'Confirm Cancel'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
