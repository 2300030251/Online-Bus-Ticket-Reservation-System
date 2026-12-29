import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../services/api';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', phone: '', password: '', role: 'PASSENGER' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = await register(form);
      navigate(user.role === 'OPERATOR' ? '/operator' : '/');
    } catch (err) {
      setError(extractErrorMessage(err, 'Registration failed.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-5">
          <div className="bc-card p-4 p-md-5">
            <h3 className="fw-bold text-center mb-1">Create Account</h3>
            <p className="text-muted small text-center mb-4">Join BusConnect to book seats or manage bus routes.</p>

            {error && <div className="alert alert-danger py-2 small">{error}</div>}

            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Full Name</label>
                <input className="form-control" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Email Address</label>
                <input type="email" className="form-control" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Phone Number</label>
                <input className="form-control" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Password (min 6 chars)</label>
                <input type="password" minLength={6} className="form-control" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </div>
              <div className="mb-4">
                <label className="form-label small fw-semibold">Account Role</label>
                <select className="form-select" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                  <option value="PASSENGER">Passenger (Book Tickets)</option>
                  <option value="OPERATOR">Bus Operator (Manage Fleet & Schedules)</option>
                </select>
              </div>
              <button type="submit" className="btn btn-bc-primary w-100 py-2" disabled={loading}>
                {loading ? 'Creating Account...' : 'Sign Up'}
              </button>
            </form>

            <p className="text-center small text-muted mt-4 mb-0">
              Already registered? <Link to="/login" className="fw-semibold text-danger">Sign in</Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
