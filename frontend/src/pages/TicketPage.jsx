import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api, { extractErrorMessage, formatCurrency } from '../services/api';

export default function TicketPage() {
  const { pnr } = useParams();
  const [booking, setBooking] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get(`/bookings/pnr/${pnr}`)
      .then(({ data }) => setBooking(data))
      .catch((err) => setError(extractErrorMessage(err, 'Ticket not found.')));
  }, [pnr]);

  if (error) {
    return (
      <div className="container py-5">
        <div className="alert alert-danger">{error}</div>
        <Link to="/" className="btn btn-dark">Search Buses</Link>
      </div>
    );
  }

  if (!booking) {
    return <div className="container py-5 text-center"><div className="spinner-border text-danger" /></div>;
  }

  const badgeColor =
    booking.status === 'CONFIRMED' ? 'success' :
    booking.status === 'CANCELLED' ? 'danger' : 'warning';

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3 no-print">
        <h4 className="fw-bold mb-0">BusConnect E-Ticket</h4>
        <div className="d-flex gap-2">
          <button className="btn btn-outline-dark btn-sm" onClick={() => window.print()}>
            <i className="bi bi-printer me-1" /> Print / Save PDF
          </button>
          <Link to="/bookings" className="btn btn-bc-primary btn-sm">My Bookings</Link>
        </div>
      </div>

      <div className="ticket-shell shadow-sm mx-auto" style={{ maxWidth: 820 }}>
        <div className="ticket-header p-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
          <div>
            <div className="small opacity-75">BUSCONNECT OFFICIAL E-TICKET</div>
            <h3 className="fw-bold mb-0">{booking.sourceCity} → {booking.destinationCity}</h3>
            <div className="small opacity-75 mt-1">{booking.operatorName} &bull; {booking.busName} ({booking.busNumber})</div>
          </div>
          <div className="text-end">
            <div className="small opacity-75">PNR NUMBER</div>
            <div className="fs-3 fw-bold letter-spacing-1">{booking.pnr}</div>
            <span className={`badge bg-${badgeColor} mt-1`}>{booking.status}</span>
          </div>
        </div>

        <div className="p-4">
          <div className="row g-3 pb-3 border-bottom">
            <div className="col-6 col-md-3">
              <div className="small text-muted">Travel Date</div>
              <div className="fw-bold">{booking.travelDate}</div>
            </div>
            <div className="col-6 col-md-3">
              <div className="small text-muted">Departure</div>
              <div className="fw-bold">{String(booking.departureTime).slice(0, 5)}</div>
            </div>
            <div className="col-6 col-md-3">
              <div className="small text-muted">Boarding Point</div>
              <div className="fw-bold">{booking.boardingPoint || booking.sourceCity}</div>
            </div>
            <div className="col-6 col-md-3">
              <div className="small text-muted">Dropping Point</div>
              <div className="fw-bold">{booking.droppingPoint || booking.destinationCity}</div>
            </div>
          </div>

          <h6 className="fw-bold mt-4 mb-2">Passenger Manifest</h6>
          <div className="table-responsive">
            <table className="table table-sm table-bordered mb-4">
              <thead className="table-light">
                <tr>
                  <th>Seat</th>
                  <th>Passenger Name</th>
                  <th>Age</th>
                  <th>Gender</th>
                </tr>
              </thead>
              <tbody>
                {(booking.passengers || []).map((p) => (
                  <tr key={p.id || p.seatNumber}>
                    <td><span className="badge bg-dark">{p.seatNumber}</span></td>
                    <td className="fw-semibold">{p.fullName}</td>
                    <td>{p.age}</td>
                    <td>{p.gender}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="row g-3 bg-light rounded-3 p-3">
            <div className="col-md-4">
              <div className="small text-muted">Payment Status</div>
              <div className="fw-bold">{booking.paymentStatus}</div>
            </div>
            <div className="col-md-4">
              <div className="small text-muted">Total Paid (incl. GST)</div>
              <div className="fw-bold text-success fs-5">{formatCurrency(booking.totalAmount)}</div>
            </div>
            <div className="col-md-4">
              <div className="small text-muted">Refund Status</div>
              <div className="fw-bold">
                {booking.refundStatus}
                {Number(booking.refundAmount) > 0 && ` (${formatCurrency(booking.refundAmount)})`}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
