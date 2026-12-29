import { useEffect, useState } from 'react';

const API_URL = import.meta.env.VITE_API_URL ?? '';
const currentDate = new Date();
const TODAY = [
  currentDate.getFullYear(),
  String(currentDate.getMonth() + 1).padStart(2, '0'),
  String(currentDate.getDate()).padStart(2, '0'),
].join('-');

async function request(path, { token, ...options } = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: 'Bearer ' + token } : {}),
      ...options.headers,
    },
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.detail || body.message || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

function App() {
  const [session, setSession] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('busconnect-session')) ?? null;
    } catch {
      return null;
    }
  });
  const [authMode, setAuthMode] = useState('login');
  const [authForm, setAuthForm] = useState({ name: '', email: '', password: '' });
  const [tripForm, setTripForm] = useState({ origin: '', destination: '', date: TODAY });
  const [trips, setTrips] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (session?.token) loadBookings(session.token);
  }, [session?.token]);

  async function loadBookings(token) {
    try {
      setBookings(await request('/api/bookings', { token }));
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function submitAuth(event) {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      const endpoint = authMode === 'login' ? 'login' : 'register';
      const result = await request(`/api/auth/${endpoint}`, {
        method: 'POST',
        body: JSON.stringify(authForm),
      });
      localStorage.setItem('busconnect-session', JSON.stringify(result));
      setSession(result);
      setMessage(`Welcome${result.name ? `, ${result.name}` : ''}!`);
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
    }
  }

  async function searchTrips(event) {
    event.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);
    setSearched(true);
    try {
      const query = new URLSearchParams({
        origin: tripForm.origin.trim(),
        destination: tripForm.destination.trim(),
      });
      setTrips(await request(`/api/bookings/trips?${query}`));
    } catch (exception) {
      setError(exception.message);
      setTrips([]);
    } finally {
      setLoading(false);
    }
  }

  async function reserve(trip) {
    setError('');
    setMessage('');
    try {
      const booking = await request('/api/bookings', {
        method: 'POST',
        token: session.token,
        body: JSON.stringify({ tripId: trip.id, travelDate: tripForm.date, seats: 1 }),
      });
      setMessage(`Seat reserved! Booking #${booking.id}`);
      await Promise.all([
        loadBookings(session.token),
        request(`/api/bookings/trips?${new URLSearchParams({
          origin: tripForm.origin.trim(),
          destination: tripForm.destination.trim(),
        })}`).then(setTrips),
      ]);
    } catch (exception) {
      setError(exception.message);
    }
  }

  function signOut() {
    localStorage.removeItem('busconnect-session');
    setSession(null);
    setBookings([]);
    setTrips([]);
    setMessage('You have been signed out.');
  }

  if (!session?.token) {
    return (
      <main className="auth-layout">
        <section className="auth-aside">
          <a className="brand brand-light" href="#"><span className="brand-mark">B</span>BusConnect</a>
          <div className="aside-copy">
            <p className="eyebrow">GO PLACES. FEEL GOOD.</p>
            <h1>Make every mile<br />a little more <em>meaningful.</em></h1>
            <p>Find a ride that fits your plans and save your seat in just a few clicks.</p>
          </div>
          <div className="route-decoration" aria-hidden="true"><span>HYD</span><i /><span>VJA</span></div>
          <p className="aside-foot">A better way to get there.</p>
        </section>
        <section className="auth-panel">
          <div className="auth-card">
            <a className="brand brand-dark" href="#"><span className="brand-mark">B</span>BusConnect</a>
            <p className="eyebrow">YOUR NEXT ADVENTURE AWAITS</p>
            <h2>{authMode === 'login' ? 'Welcome back' : 'Create your account'}</h2>
            <p className="muted">{authMode === 'login' ? 'Sign in to pick up where you left off.' : 'Join us and find your next ride.'}</p>
            <div className="auth-tabs" role="tablist" aria-label="Account access">
              <button className={authMode === 'login' ? 'active' : ''} onClick={() => setAuthMode('login')}>Sign in</button>
              <button className={authMode === 'register' ? 'active' : ''} onClick={() => setAuthMode('register')}>Create account</button>
            </div>
            <form onSubmit={submitAuth} className="form-stack">
              {authMode === 'register' && (
                <label>Full name
                  <input required maxLength="100" autoComplete="name" value={authForm.name}
                    onChange={(event) => setAuthForm({ ...authForm, name: event.target.value })} placeholder="Your name" />
                </label>
              )}
              <label>Email address
                <input required type="email" maxLength="254" autoComplete="email" value={authForm.email}
                  onChange={(event) => setAuthForm({ ...authForm, email: event.target.value })} placeholder="you@example.com" />
              </label>
              <label>Password
                <input required type="password" minLength={authMode === 'register' ? 8 : undefined}
                  autoComplete={authMode === 'login' ? 'current-password' : 'new-password'} value={authForm.password}
                  onChange={(event) => setAuthForm({ ...authForm, password: event.target.value })} placeholder="At least 8 characters" />
              </label>
              {error && <p className="notice error" role="alert">{error}</p>}
              <button className="button primary full" disabled={loading}>{loading ? 'Please wait…' : authMode === 'login' ? 'Sign in' : 'Create account'} <span>→</span></button>
            </form>
            <p className="secure-note"><span>◇</span> Your account is protected with secure authentication.</p>
          </div>
        </section>
      </main>
    );
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand brand-dark" href="#"><span className="brand-mark">B</span>BusConnect</a>
        <div className="user-menu"><span className="avatar">{(session.name || session.email).charAt(0).toUpperCase()}</span>
          <span className="user-name">{session.name || session.email}</span>
          <button className="text-button" onClick={signOut}>Sign out</button>
        </div>
      </header>
      <section className="hero">
        <p className="eyebrow">THE JOURNEY IS YOURS</p>
        <h1>Where will you <em>go next?</em></h1>
        <p>Find your route, reserve your seat, and enjoy the ride.</p>
      </section>
      <section className="search-card">
        <form className="search-form" onSubmit={searchTrips}>
          <label><span>FROM</span><input required value={tripForm.origin} placeholder="e.g. Hyderabad"
            onChange={(event) => setTripForm({ ...tripForm, origin: event.target.value })} /></label>
          <span className="swap" aria-hidden="true">↔</span>
          <label><span>TO</span><input required value={tripForm.destination} placeholder="e.g. Vijayawada"
            onChange={(event) => setTripForm({ ...tripForm, destination: event.target.value })} /></label>
          <label className="date-field"><span>TRAVEL DATE</span><input type="date" required min={TODAY} value={tripForm.date}
            onChange={(event) => setTripForm({ ...tripForm, date: event.target.value })} /></label>
          <button className="button primary" disabled={loading}>{loading ? 'Searching…' : 'Search trips'} <span>→</span></button>
        </form>
      </section>
      {message && <p className="notice success" role="status">{message}</p>}
      {error && <p className="notice error" role="alert">{error}</p>}
      <div className="content-grid">
        <section className="results-section">
          <div className="section-heading"><div><p className="eyebrow">YOUR ROUTE</p><h2>{searched ? 'Available trips' : 'Ready when you are'}</h2></div>
            {searched && <span className="result-count">{trips.length} {trips.length === 1 ? 'trip' : 'trips'}</span>}</div>
          {!searched ? <div className="empty-state"><span className="empty-icon">↗</span><h3>Start with a destination</h3><p>Enter your route above and we’ll find a seat for you.</p></div>
            : trips.length === 0 ? <div className="empty-state"><span className="empty-icon">⌁</span><h3>No trips found</h3><p>Try another route. New destinations are always on the way.</p></div>
              : <div className="trip-list">{trips.map((trip) => (
                <article className="trip-card" key={trip.id}>
                  <div className="trip-time"><strong>{trip.departureTime.slice(0, 5)}</strong><span>{trip.origin}</span></div>
                  <div className="trip-route"><span className="route-dot" /><i /><span className="route-dot end" /></div>
                  <div className="trip-destination"><strong>{trip.busName}</strong><span>{trip.destination} · {trip.availableSeats} seats left</span></div>
                  <div className="trip-fare"><strong>₹{Number(trip.fare).toLocaleString('en-IN')}</strong><span>per seat</span></div>
                  <button className="button reserve-button" disabled={trip.availableSeats < 1} onClick={() => reserve(trip)}>
                    {trip.availableSeats < 1 ? 'Sold out' : 'Reserve seat'}
                  </button>
                </article>
              ))}</div>}
        </section>
        <aside className="bookings-section">
          <div className="section-heading"><div><p className="eyebrow">YOUR PLANS</p><h2>My bookings</h2></div><span className="booking-count">{bookings.length}</span></div>
          {bookings.length === 0 ? <div className="booking-empty"><p>Your upcoming trips will show up here.</p></div>
            : <div className="booking-list">{bookings.map((booking) => (
              <article className="booking-card" key={booking.id}>
                <div className="booking-card-top"><span>BOOKING #{booking.id}</span><span className="booking-badge">Confirmed</span></div>
                <h3>{booking.origin} <span>→</span> {booking.destination}</h3>
                <p>{booking.busName} · {booking.travelDate}</p>
                <div className="booking-card-bottom"><span>{booking.seats} {booking.seats === 1 ? 'seat' : 'seats'}</span><strong>₹{Number(booking.totalFare).toLocaleString('en-IN')}</strong></div>
              </article>
            ))}</div>}
        </aside>
      </div>
      <footer><span>BusConnect</span><span>Your journey, made easy.</span></footer>
    </main>
  );
}

export default App;
