import { useState, useEffect } from 'react';
import api, { extractErrorMessage, formatBusType, formatCurrency } from '../services/api';

export default function OperatorDashboardPage() {
  const [tab, setTab] = useState('schedules');
  const [operators, setOperators] = useState([]);
  const [buses, setBuses] = useState([]);
  const [routes, setRoutes] = useState([]);
  const [schedules, setSchedules] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const [newBus, setNewBus] = useState({ operatorId: '', busNumber: '', busName: '', busType: 'AC_SLEEPER', totalSeats: 30, deckLayout: 'DOUBLE', amenities: 'AC,WiFi,Charging Point' });
  const [newRoute, setNewRoute] = useState({ sourceCity: '', destinationCity: '', distanceKm: 300, durationMinutes: 360, boardingPoints: '', droppingPoints: '' });
  const [newSchedule, setNewSchedule] = useState({ busId: '', routeId: '', travelDate: new Date().toISOString().split('T')[0], departureTime: '21:00', arrivalTime: '06:00', fare: 950 });

  const loadAll = async () => {
    try {
      const [opR, bR, rR, sR, bkR] = await Promise.all([
        api.get('/operators'),
        api.get('/buses'),
        api.get('/routes'),
        api.get('/schedules'),
        api.get('/bookings')
      ]);
      setOperators(opR.data);
      setBuses(bR.data);
      setRoutes(rR.data);
      setSchedules(sR.data);
      setBookings(bkR.data);
      if (opR.data.length && !newBus.operatorId) setNewBus((p) => ({ ...p, operatorId: opR.data[0].id }));
      if (bR.data.length && !newSchedule.busId) setNewSchedule((p) => ({ ...p, busId: bR.data[0].id }));
      if (rR.data.length && !newSchedule.routeId) setNewSchedule((p) => ({ ...p, routeId: rR.data[0].id }));
    } catch (e) {
      setErr(extractErrorMessage(e));
    }
  };

  useEffect(() => { loadAll(); }, []);

  const createBus = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      await api.post('/buses', { ...newBus, operatorId: Number(newBus.operatorId), totalSeats: Number(newBus.totalSeats) });
      setMsg('Bus added to fleet.');
      setNewBus((p) => ({ ...p, busNumber: '', busName: '' }));
      loadAll();
    } catch (e2) { setErr(extractErrorMessage(e2)); }
  };

  const createRoute = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      await api.post('/routes', { ...newRoute, distanceKm: Number(newRoute.distanceKm), durationMinutes: Number(newRoute.durationMinutes) });
      setMsg('Route created.');
      setNewRoute({ sourceCity: '', destinationCity: '', distanceKm: 300, durationMinutes: 360, boardingPoints: '', droppingPoints: '' });
      loadAll();
    } catch (e2) { setErr(extractErrorMessage(e2)); }
  };

  const createSchedule = async (e) => {
    e.preventDefault(); setMsg(''); setErr('');
    try {
      await api.post('/schedules', {
        ...newSchedule,
        busId: Number(newSchedule.busId),
        routeId: Number(newSchedule.routeId),
        fare: Number(newSchedule.fare)
      });
      setMsg('Schedule published with live seat inventory!');
      loadAll();
    } catch (e2) { setErr(extractErrorMessage(e2)); }
  };

  return (
    <div className="container py-4">
      <h3 className="fw-bold mb-1">Operator Console</h3>
      <p className="text-muted small mb-4">Manage fleet buses, intercity routes, live schedules & passenger bookings.</p>

      {msg && <div className="alert alert-success">{msg}</div>}
      {err && <div className="alert alert-danger">{err}</div>}

      <div className="row g-3 mb-4">
        {[
          { label: 'Operators', value: operators.length, icon: 'bi-buildings', color: 'primary' },
          { label: 'Fleet Buses', value: buses.length, icon: 'bi-bus-front', color: 'success' },
          { label: 'Active Routes', value: routes.length, icon: 'bi-signpost-split', color: 'warning' },
          { label: 'Schedules', value: schedules.length, icon: 'bi-calendar3', color: 'danger' }
        ].map((kpi) => (
          <div className="col-6 col-lg-3" key={kpi.label}>
            <div className="bc-card p-3 d-flex align-items-center gap-3">
              <div className={`bc-stat-icon bg-${kpi.color}-subtle text-${kpi.color}`}><i className={`bi ${kpi.icon}`} /></div>
              <div>
                <div className="small text-muted">{kpi.label}</div>
                <div className="fs-4 fw-bold">{kpi.value}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      <ul className="nav nav-tabs mb-4">
        {['schedules', 'buses', 'routes', 'bookings'].map((t) => (
          <li className="nav-item" key={t}>
            <button className={`nav-link text-capitalize fw-semibold ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>{t}</button>
          </li>
        ))}
      </ul>

      {tab === 'schedules' && (
        <div className="row g-4">
          <div className="col-lg-4">
            <form className="bc-card p-3" onSubmit={createSchedule}>
              <h6 className="fw-bold mb-3">Publish New Schedule</h6>
              <div className="mb-2">
                <label className="form-label small">Bus</label>
                <select className="form-select form-select-sm" value={newSchedule.busId} onChange={(e) => setNewSchedule({ ...newSchedule, busId: e.target.value })}>
                  {buses.map((b) => <option key={b.id} value={b.id}>{b.busName} ({b.busNumber})</option>)}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label small">Route</label>
                <select className="form-select form-select-sm" value={newSchedule.routeId} onChange={(e) => setNewSchedule({ ...newSchedule, routeId: e.target.value })}>
                  {routes.map((r) => <option key={r.id} value={r.id}>{r.sourceCity} → {r.destinationCity}</option>)}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label small">Travel Date</label>
                <input type="date" className="form-control form-control-sm" value={newSchedule.travelDate} onChange={(e) => setNewSchedule({ ...newSchedule, travelDate: e.target.value })} required />
              </div>
              <div className="row g-2 mb-2">
                <div className="col-6">
                  <label className="form-label small">Departure</label>
                  <input type="time" className="form-control form-control-sm" value={newSchedule.departureTime} onChange={(e) => setNewSchedule({ ...newSchedule, departureTime: e.target.value })} required />
                </div>
                <div className="col-6">
                  <label className="form-label small">Arrival</label>
                  <input type="time" className="form-control form-control-sm" value={newSchedule.arrivalTime} onChange={(e) => setNewSchedule({ ...newSchedule, arrivalTime: e.target.value })} required />
                </div>
              </div>
              <div className="mb-3">
                <label className="form-label small">Base Fare (₹)</label>
                <input type="number" className="form-control form-control-sm" min={50} value={newSchedule.fare} onChange={(e) => setNewSchedule({ ...newSchedule, fare: e.target.value })} required />
              </div>
              <button className="btn btn-bc-primary btn-sm w-100">Publish & Generate Seats</button>
            </form>
          </div>
          <div className="col-lg-8">
            <div className="bc-card p-3 table-responsive">
              <table className="table table-sm align-middle mb-0">
                <thead><tr><th>Route</th><th>Bus</th><th>Date</th><th>Time</th><th>Fare</th><th>Seats</th></tr></thead>
                <tbody>
                  {schedules.slice(0, 20).map((s) => (
                    <tr key={s.id}>
                      <td className="fw-semibold">{s.sourceCity} → {s.destinationCity}</td>
                      <td>{s.busName}</td>
                      <td>{s.travelDate}</td>
                      <td>{String(s.departureTime).slice(0, 5)}</td>
                      <td>{formatCurrency(s.fare)}</td>
                      <td><span className="badge bg-success-subtle text-success">{s.availableSeats}/{s.totalSeats}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'buses' && (
        <div className="row g-4">
          <div className="col-lg-4">
            <form className="bc-card p-3" onSubmit={createBus}>
              <h6 className="fw-bold mb-3">Add Bus to Fleet</h6>
              <select className="form-select form-select-sm mb-2" value={newBus.operatorId} onChange={(e) => setNewBus({ ...newBus, operatorId: e.target.value })}>
                {operators.map((o) => <option key={o.id} value={o.id}>{o.companyName}</option>)}
              </select>
              <input className="form-control form-control-sm mb-2" placeholder="Bus Number (e.g. TS09BC9999)" required value={newBus.busNumber} onChange={(e) => setNewBus({ ...newBus, busNumber: e.target.value })} />
              <input className="form-control form-control-sm mb-2" placeholder="Bus Name" required value={newBus.busName} onChange={(e) => setNewBus({ ...newBus, busName: e.target.value })} />
              <select className="form-select form-select-sm mb-2" value={newBus.busType} onChange={(e) => setNewBus({ ...newBus, busType: e.target.value })}>
                <option value="VOLVO_MULTI_AXLE">Volvo Multi-Axle</option>
                <option value="AC_SLEEPER">AC Sleeper</option>
                <option value="AC_SEATER">AC Seater</option>
                <option value="NON_AC_SLEEPER">Non-AC Sleeper</option>
              </select>
              <input type="number" className="form-control form-control-sm mb-2" min={12} max={60} value={newBus.totalSeats} onChange={(e) => setNewBus({ ...newBus, totalSeats: e.target.value })} required />
              <input className="form-control form-control-sm mb-3" placeholder="Amenities (comma-separated)" value={newBus.amenities} onChange={(e) => setNewBus({ ...newBus, amenities: e.target.value })} />
              <button className="btn btn-bc-primary btn-sm w-100">Add Bus</button>
            </form>
          </div>
          <div className="col-lg-8">
            <div className="bc-card p-3 table-responsive">
              <table className="table table-sm align-middle mb-0">
                <thead><tr><th>Number</th><th>Name</th><th>Operator</th><th>Type</th><th>Seats</th></tr></thead>
                <tbody>
                  {buses.map((b) => (
                    <tr key={b.id}>
                      <td><code>{b.busNumber}</code></td>
                      <td className="fw-semibold">{b.busName}</td>
                      <td>{b.operatorName}</td>
                      <td>{formatBusType(b.busType)}</td>
                      <td>{b.totalSeats} ({b.deckLayout})</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'routes' && (
        <div className="row g-4">
          <div className="col-lg-4">
            <form className="bc-card p-3" onSubmit={createRoute}>
              <h6 className="fw-bold mb-3">Create Route</h6>
              <input className="form-control form-control-sm mb-2" placeholder="Source City" required value={newRoute.sourceCity} onChange={(e) => setNewRoute({ ...newRoute, sourceCity: e.target.value })} />
              <input className="form-control form-control-sm mb-2" placeholder="Destination City" required value={newRoute.destinationCity} onChange={(e) => setNewRoute({ ...newRoute, destinationCity: e.target.value })} />
              <input type="number" className="form-control form-control-sm mb-2" placeholder="Distance (km)" required value={newRoute.distanceKm} onChange={(e) => setNewRoute({ ...newRoute, distanceKm: e.target.value })} />
              <input type="number" className="form-control form-control-sm mb-2" placeholder="Duration (mins)" required value={newRoute.durationMinutes} onChange={(e) => setNewRoute({ ...newRoute, durationMinutes: e.target.value })} />
              <input className="form-control form-control-sm mb-2" placeholder="Boarding Points (CSV)" value={newRoute.boardingPoints} onChange={(e) => setNewRoute({ ...newRoute, boardingPoints: e.target.value })} />
              <input className="form-control form-control-sm mb-3" placeholder="Dropping Points (CSV)" value={newRoute.droppingPoints} onChange={(e) => setNewRoute({ ...newRoute, droppingPoints: e.target.value })} />
              <button className="btn btn-bc-primary btn-sm w-100">Create Route</button>
            </form>
          </div>
          <div className="col-lg-8">
            <div className="bc-card p-3 table-responsive">
              <table className="table table-sm align-middle mb-0">
                <thead><tr><th>From</th><th>To</th><th>Distance</th><th>Duration</th></tr></thead>
                <tbody>
                  {routes.map((r) => (
                    <tr key={r.id}>
                      <td className="fw-semibold">{r.sourceCity}</td>
                      <td className="fw-semibold">{r.destinationCity}</td>
                      <td>{r.distanceKm} km</td>
                      <td>{Math.round(r.durationMinutes / 60 * 10) / 10} hrs</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'bookings' && (
        <div className="bc-card p-3 table-responsive">
          <table className="table table-sm align-middle mb-0">
            <thead><tr><th>PNR</th><th>Passenger Email</th><th>Route</th><th>Seats</th><th>Amount</th><th>Status</th></tr></thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.pnr}</strong></td>
                  <td>{b.userEmail}</td>
                  <td>{b.sourceCity} → {b.destinationCity}</td>
                  <td>{b.seatNumbers?.join(', ')}</td>
                  <td>{formatCurrency(b.totalAmount)}</td>
                  <td><span className={`badge bg-${b.status === 'CONFIRMED' ? 'success' : b.status === 'CANCELLED' ? 'danger' : 'warning text-dark'}`}>{b.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
