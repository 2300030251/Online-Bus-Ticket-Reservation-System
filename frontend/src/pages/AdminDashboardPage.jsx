import { useState, useEffect } from 'react';
import api, { extractErrorMessage, formatCurrency } from '../services/api';

export default function AdminDashboardPage() {
  const [tab, setTab] = useState('users');
  const [users, setUsers] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [err, setErr] = useState('');

  const loadAll = () => {
    Promise.all([
      api.get('/auth/admin/users'),
      api.get('/bookings'),
      api.get('/payments'),
      api.get('/notifications')
    ])
      .then(([uR, bR, pR, nR]) => {
        setUsers(uR.data);
        setBookings(bR.data);
        setPayments(pR.data);
        setNotifications(nR.data);
      })
      .catch((e) => setErr(extractErrorMessage(e)));
  };

  useEffect(() => { loadAll(); }, []);

  const toggleUser = async (u) => {
    await api.patch(`/auth/admin/users/${u.id}/status`, { active: !u.active });
    loadAll();
  };

  const totalRevenue = payments
    .filter((p) => p.status === 'SUCCESS')
    .reduce((sum, p) => sum + Number(p.amount), 0);

  const totalRefunded = payments
    .filter((p) => p.status === 'REFUNDED')
    .reduce((sum, p) => sum + Number(p.refundAmount), 0);

  return (
    <div className="container py-4">
      <h3 className="fw-bold mb-1">Admin Governance Portal</h3>
      <p className="text-muted small mb-4">Platform-wide oversight across all 6 Spring Boot microservices.</p>

      {err && <div className="alert alert-danger">{err}</div>}

      <div className="row g-3 mb-4">
        {[
          { label: 'Total Accounts', value: users.length, icon: 'bi-people-fill', color: 'primary' },
          { label: 'Total Bookings', value: bookings.length, icon: 'bi-ticket-perforated-fill', color: 'danger' },
          { label: 'Net Revenue', value: formatCurrency(totalRevenue), icon: 'bi-currency-rupee', color: 'success' },
          { label: 'Refunds Issued', value: formatCurrency(totalRefunded), icon: 'bi-arrow-counterclockwise', color: 'warning' }
        ].map((kpi) => (
          <div className="col-6 col-lg-3" key={kpi.label}>
            <div className="bc-card p-3 d-flex align-items-center gap-3">
              <div className={`bc-stat-icon bg-${kpi.color}-subtle text-${kpi.color}`}><i className={`bi ${kpi.icon}`} /></div>
              <div>
                <div className="small text-muted">{kpi.label}</div>
                <div className="fs-5 fw-bold">{kpi.value}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      <ul className="nav nav-tabs mb-3">
        {['users', 'bookings', 'payments', 'notifications'].map((t) => (
          <li className="nav-item" key={t}>
            <button className={`nav-link text-capitalize fw-semibold ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>{t}</button>
          </li>
        ))}
      </ul>

      <div className="bc-card p-3 table-responsive">
        {tab === 'users' && (
          <table className="table table-sm align-middle mb-0">
            <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.id}</td>
                  <td className="fw-semibold">{u.fullName}</td>
                  <td>{u.email}</td>
                  <td><span className="badge bg-dark">{u.role}</span></td>
                  <td><span className={`badge bg-${u.active ? 'success' : 'secondary'}`}>{u.active ? 'ACTIVE' : 'DISABLED'}</span></td>
                  <td>
                    <button className="btn btn-sm btn-outline-primary" onClick={() => toggleUser(u)}>
                      {u.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'bookings' && (
          <table className="table table-sm align-middle mb-0">
            <thead><tr><th>PNR</th><th>User</th><th>Route</th><th>Seats</th><th>Total</th><th>Status</th><th>Refund</th></tr></thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.pnr}</strong></td>
                  <td>{b.userEmail}</td>
                  <td>{b.sourceCity} → {b.destinationCity}</td>
                  <td>{b.seatNumbers?.join(', ')}</td>
                  <td>{formatCurrency(b.totalAmount)}</td>
                  <td><span className={`badge bg-${b.status === 'CONFIRMED' ? 'success' : b.status === 'CANCELLED' ? 'danger' : 'warning text-dark'}`}>{b.status}</span></td>
                  <td>{Number(b.refundAmount) > 0 ? formatCurrency(b.refundAmount) : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'payments' && (
          <table className="table table-sm align-middle mb-0">
            <thead><tr><th>TXN Ref</th><th>PNR</th><th>User</th><th>Method</th><th>Amount</th><th>Status</th><th>Refund</th></tr></thead>
            <tbody>
              {payments.map((p) => (
                <tr key={p.id}>
                  <td><code>{p.transactionRef}</code></td>
                  <td>{p.pnr}</td>
                  <td>{p.userEmail}</td>
                  <td>{p.paymentMethod}</td>
                  <td>{formatCurrency(p.amount)}</td>
                  <td><span className={`badge bg-${p.status === 'SUCCESS' ? 'success' : p.status === 'REFUNDED' ? 'info text-dark' : 'danger'}`}>{p.status}</span></td>
                  <td>{Number(p.refundAmount) > 0 ? formatCurrency(p.refundAmount) : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {tab === 'notifications' && (
          <table className="table table-sm align-middle mb-0">
            <thead><tr><th>Event</th><th>Channel</th><th>Recipient</th><th>Title</th><th>Time</th></tr></thead>
            <tbody>
              {notifications.slice(0, 50).map((n) => (
                <tr key={n.id}>
                  <td><span className="badge bg-secondary-subtle text-secondary">{n.eventType}</span></td>
                  <td><span className="badge bg-dark">{n.channel}</span></td>
                  <td>{n.userEmail}</td>
                  <td>{n.title}</td>
                  <td className="small text-muted">{n.createdAt ? new Date(n.createdAt).toLocaleString('en-IN') : ''}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
