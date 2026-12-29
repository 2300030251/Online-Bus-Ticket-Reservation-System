import { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../services/api';

const DEMO_ACCOUNTS = [
  { label: 'Passenger', email: 'passenger@busconnect.local', password: 'Passenger@123', color: 'primary' },
  { label: 'Operator', email: 'operator@busconnect.local', password: 'Operator@123', color: 'warning' },
  { label: 'Admin', email: 'admin@busconnect.local', password: 'Admin@123', color: 'danger' }
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = await login(email, password);
      const from = location.state?.from?.pathname;
      if (from) navigate(from, { replace: true });
      else if (user.role === 'ADMIN') navigate('/admin');
      else if (user.role === 'OPERATOR') navigate('/operator');
      else navigate('/');
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid email or password.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-5">
          <div className="bc-card p-4 p-md-5">
            <div className="text-center mb-4">
              <div className="bc-brand-badge mx-auto mb-2" style={{ width: 48, height: 48, fontSize: '1.4rem' }}>
                <i className="bi bi-bus-front-fill" />
              </div>
              <h3 className="fw-bold mb-1">Welcome Back</h3>
              <p className="text-muted small mb-0">Sign in to manage bookings, tickets, and BusConnect portals.</p>
            </div>

            {error && <div className="alert alert-danger py-2 small">{error}</div>}

            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Email Address</label>
                <input
                  type="email"
                  className="form-control"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="you@busconnect.local"
                  required
                />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Password</label>
                <input
                  type="password"
                  className="form-control"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="Enter password"
                  required
                />
              </div>
              <button type="submit" className="btn btn-bc-primary w-100 py-2" disabled={loading}>
                {loading ? 'Signing In...' : 'Sign In'}
              </button>
            </form>

            <div className="mt-4 pt-3 border-top">
              <div className="small fw-semibold text-muted mb-2 text-center">Local Demo Quick-Fill:</div>
              <div className="d-flex justify-content-center gap-2 flex-wrap">
                {DEMO_ACCOUNTS.map((acc) => (
                  <button
                    key={acc.label}
                    type="button"
                    className={`btn btn-sm btn-outline-${acc.color}`}
                    onClick={() => { setEmail(acc.email); setPassword(acc.password); }}
                  >
                    {acc.label}
                  </button>
                ))}
              </div>
            </div>

            <p className="text-center small text-muted mt-4 mb-0">
              Don&apos;t have an account? <Link to="/register" className="fw-semibold text-danger">Create one</Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
