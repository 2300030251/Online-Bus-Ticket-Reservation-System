import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, unreadCount } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bc-navbar sticky-top no-print py-2">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2 fw-bold fs-4" to="/">
          <span className="bc-brand-badge">
            <i className="bi bi-bus-front-fill" />
          </span>
          <span>
            Bus<span style={{ color: '#ff8a8f' }}>Connect</span>
          </span>
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#bcNav"
          aria-controls="bcNav"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="bcNav">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3 gap-lg-1">
            <li className="nav-item">
              <NavLink className="nav-link" to="/">
                <i className="bi bi-search me-1" /> Search Buses
              </NavLink>
            </li>
            {user && (
              <>
                <li className="nav-item">
                  <NavLink className="nav-link" to="/bookings">
                    <i className="bi bi-ticket-perforated me-1" /> My Bookings
                  </NavLink>
                </li>
                <li className="nav-item">
                  <NavLink className="nav-link position-relative" to="/notifications">
                    <i className="bi bi-bell me-1" /> Alerts
                    {unreadCount > 0 && (
                      <span className="badge rounded-pill bg-danger ms-1">{unreadCount}</span>
                    )}
                  </NavLink>
                </li>
              </>
            )}
            {user && (user.role === 'OPERATOR' || user.role === 'ADMIN') && (
              <li className="nav-item">
                <NavLink className="nav-link" to="/operator">
                  <i className="bi bi-speedometer2 me-1" /> Operator Console
                </NavLink>
              </li>
            )}
            {user && user.role === 'ADMIN' && (
              <li className="nav-item">
                <NavLink className="nav-link" to="/admin">
                  <i className="bi bi-shield-check me-1" /> Admin Portal
                </NavLink>
              </li>
            )}
          </ul>

          <div className="d-flex align-items-center gap-2">
            {!user ? (
              <>
                <Link className="btn btn-outline-light btn-sm px-3" to="/login">
                  Log In
                </Link>
                <Link className="btn btn-bc-primary btn-sm px-3" to="/register">
                  Sign Up
                </Link>
              </>
            ) : (
              <div className="dropdown">
                <button
                  className="btn btn-outline-light btn-sm dropdown-toggle d-flex align-items-center gap-2 px-3"
                  data-bs-toggle="dropdown"
                  aria-expanded="false"
                >
                  <i className="bi bi-person-circle" />
                  <span>{user.fullName?.split(' ')[0] || user.email}</span>
                  <span className="badge bg-warning text-dark" style={{ fontSize: '0.68rem' }}>
                    {user.role}
                  </span>
                </button>
                <ul className="dropdown-menu dropdown-menu-end shadow-sm">
                  <li className="px-3 py-1 small text-muted">{user.email}</li>
                  <li><hr className="dropdown-divider" /></li>
                  <li>
                    <Link className="dropdown-item" to="/profile">
                      <i className="bi bi-person-gear me-2" /> Profile & Passengers
                    </Link>
                  </li>
                  <li>
                    <Link className="dropdown-item" to="/bookings">
                      <i className="bi bi-ticket-detailed me-2" /> My Bookings
                    </Link>
                  </li>
                  <li><hr className="dropdown-divider" /></li>
                  <li>
                    <button className="dropdown-item text-danger" onClick={handleLogout}>
                      <i className="bi bi-box-arrow-right me-2" /> Sign Out
                    </button>
                  </li>
                </ul>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
