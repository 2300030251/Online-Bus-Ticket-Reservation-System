import { useState, useEffect } from 'react';
import { useParams, useLocation, useNavigate } from 'react-router-dom';
import api, { extractErrorMessage, formatCurrency } from '../services/api';
import { useAuth } from '../context/AuthContext';

const METHODS = [
  { id: 'UPI', label: 'UPI / QR', icon: 'bi-phone' },
  { id: 'CREDIT_CARD', label: 'Credit Card', icon: 'bi-credit-card-2-front' },
  { id: 'DEBIT_CARD', label: 'Debit Card', icon: 'bi-credit-card' },
  { id: 'NET_BANKING', label: 'Net Banking', icon: 'bi-bank' },
  { id: 'WALLET', label: 'Wallet', icon: 'bi-wallet2' }
];

export default function CheckoutPage() {
  const { bookingId } = useParams();
  const { state } = useLocation();
  const navigate = useNavigate();
  const { refreshUnread } = useAuth();

  const [booking, setBooking] = useState(state?.booking || null);
  const [method, setMethod] = useState('UPI');
  const [upiId, setUpiId] = useState('priya@upi');
  const [simulateFailure, setSimulateFailure] = useState(false);
  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!booking) {
      api.get(`/bookings/${bookingId}`)
        .then(({ data }) => setBooking(data))
        .catch((err) => setError(extractErrorMessage(err, 'Booking not found.')));
    }
  }, [bookingId, booking]);

  const handlePay = async (e) => {
    e.preventDefault();
    if (!booking) return;
    setProcessing(true);
    setError('');
    try {
      const { data: payment } = await api.post('/payments/process', {
        bookingId: booking.id,
        pnr: booking.pnr,
        amount: booking.totalAmount,
        paymentMethod: method,
        simulateFailure
      });

      if (payment.status === 'FAILED') {
        setError('Simulated payment failed! Kafka payment.failed event released your seats.');
        setProcessing(false);
        return;
      }

      // Ensure immediate confirmation even if Kafka listener is still settling
      await api.post(`/bookings/${booking.id}/confirm`);
      refreshUnread();
      navigate(`/ticket/${booking.pnr}`, { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Payment processing failed.'));
    } finally {
      setProcessing(false);
    }
  };

  if (!booking) {
    return <div className="container py-5 text-center">{error ? <div className="alert alert-danger">{error}</div> : <div className="spinner-border text-danger" />}</div>;
  }

  return (
    <div className="container py-4">
      <div className="row g-4 justify-content-center">
        <div className="col-lg-7">
          <div className="bc-card p-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="fw-bold mb-0">
                <i className="bi bi-lock-fill text-success me-2" /> Secure Local Checkout
              </h4>
              <span className="badge bg-warning-subtle text-dark">Simulated Gateway</span>
            </div>

            {error && <div className="alert alert-danger">{error}</div>}

            <form onSubmit={handlePay}>
              <div className="row g-2 mb-4">
                {METHODS.map((m) => (
                  <div className="col-6 col-md-4" key={m.id}>
                    <button
                      type="button"
                      className={`btn w-100 py-3 border ${method === m.id ? 'btn-bc-primary' : 'btn-light'}`}
                      onClick={() => setMethod(m.id)}
                    >
                      <i className={`bi ${m.icon} d-block fs-4 mb-1`} />
                      <span className="small fw-semibold">{m.label}</span>
                    </button>
                  </div>
                ))}
              </div>

              {method === 'UPI' && (
                <div className="mb-3">
                  <label className="form-label small fw-semibold">UPI ID (Demo)</label>
                  <input className="form-control" value={upiId} onChange={(e) => setUpiId(e.target.value)} required />
                </div>
              )}

              {(method === 'CREDIT_CARD' || method === 'DEBIT_CARD') && (
                <div className="row g-2 mb-3">
                  <div className="col-12">
                    <label className="form-label small fw-semibold">Card Number (Simulated)</label>
                    <input className="form-control" defaultValue="4111 1111 1111 4242" required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Expiry</label>
                    <input className="form-control" defaultValue="12/29" required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">CVV</label>
                    <input className="form-control" defaultValue="123" maxLength={4} required />
                  </div>
                </div>
              )}

              <div className="form-check form-switch border rounded p-3 mb-3 bg-light">
                <input
                  className="form-check-input ms-0 me-2"
                  type="checkbox"
                  id="simFail"
                  checked={simulateFailure}
                  onChange={(e) => setSimulateFailure(e.target.checked)}
                />
                <label className="form-check-label small" htmlFor="simFail">
                  <strong>Demo Toggle:</strong> Simulate payment failure (triggers Kafka <code>payment.failed</code> & seat release)
                </label>
              </div>

              <button type="submit" className="btn btn-bc-primary btn-lg w-100" disabled={processing}>
                {processing ? 'Processing Payment...' : `Pay ${formatCurrency(booking.totalAmount)}`}
              </button>
            </form>
          </div>
        </div>

        <div className="col-lg-5">
          <div className="bc-card p-4">
            <h5 className="fw-bold mb-3">Booking Summary</h5>
            <div className="d-flex justify-content-between mb-2">
              <span className="text-muted">PNR Reference</span>
              <strong className="text-danger">{booking.pnr}</strong>
            </div>
            <div className="d-flex justify-content-between mb-2">
              <span className="text-muted">Route</span>
              <strong>{booking.sourceCity} → {booking.destinationCity}</strong>
            </div>
            <div className="d-flex justify-content-between mb-2">
              <span className="text-muted">Bus</span>
              <span>{booking.busName}</span>
            </div>
            <div className="d-flex justify-content-between mb-2">
              <span className="text-muted">Journey Date</span>
              <span>{booking.travelDate} ({String(booking.departureTime).slice(0, 5)})</span>
            </div>
            <div className="d-flex justify-content-between mb-2">
              <span className="text-muted">Seats</span>
              <span>{booking.seatNumbers?.join(', ')}</span>
            </div>
            <hr />
            <div className="d-flex justify-content-between small mb-1">
              <span className="text-muted">Base Fare</span>
              <span>{formatCurrency(booking.baseFare)}</span>
            </div>
            <div className="d-flex justify-content-between small mb-2">
              <span className="text-muted">GST (5%)</span>
              <span>{formatCurrency(booking.taxAmount)}</span>
            </div>
            <div className="d-flex justify-content-between fw-bold fs-5">
              <span>Total</span>
              <span className="text-danger">{formatCurrency(booking.totalAmount)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
