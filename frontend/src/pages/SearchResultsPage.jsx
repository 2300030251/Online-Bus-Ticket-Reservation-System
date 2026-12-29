import { useState, useEffect, useMemo } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import api, { extractErrorMessage, formatBusType, formatCurrency, formatDuration } from '../services/api';

const BUS_TYPES = ['ALL', 'VOLVO_MULTI_AXLE', 'AC_SLEEPER', 'AC_SEATER', 'NON_AC_SLEEPER'];

export default function SearchResultsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const source = searchParams.get('source') || 'Hyderabad';
  const destination = searchParams.get('destination') || 'Bengaluru';
  const date = searchParams.get('date') || '';

  const [schedules, setSchedules] = useState([]);
  const [availableRoutes, setAvailableRoutes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busType, setBusType] = useState('ALL');
  const [sortBy, setSortBy] = useState('FARE_ASC');

  useEffect(() => {
    api.get('/routes')
      .then(({ data }) => setAvailableRoutes(Array.isArray(data) ? data : []))
      .catch(() => {});
  }, []);

  useEffect(() => {
    setLoading(true);
    setError('');
    const params = { source, destination };
    if (date) params.date = date;
    if (busType !== 'ALL') params.busType = busType;

    api.get('/schedules/search', { params })
      .then(({ data }) => setSchedules(Array.isArray(data) ? data : []))
      .catch((err) => setError(extractErrorMessage(err, 'Could not load bus schedules.')))
      .finally(() => setLoading(false));
  }, [source, destination, date, busType]);

  const sortedSchedules = useMemo(() => {
    const copy = [...schedules];
    if (sortBy === 'FARE_ASC') copy.sort((a, b) => Number(a.fare) - Number(b.fare));
    if (sortBy === 'FARE_DESC') copy.sort((a, b) => Number(b.fare) - Number(a.fare));
    if (sortBy === 'DEP_ASC') copy.sort((a, b) => String(a.departureTime).localeCompare(String(b.departureTime)));
    if (sortBy === 'RATING_DESC') copy.sort((a, b) => Number(b.operatorRating) - Number(a.operatorRating));
    return copy;
  }, [schedules, sortBy]);

  return (
    <div className="container py-4">
      {/* Header strip */}
      <div className="bc-card p-3 mb-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
        <div>
          <h4 className="fw-bold mb-1">
            {source} <i className="bi bi-arrow-right text-danger mx-2" /> {destination}
          </h4>
          <div className="small text-muted">
            {date ? `Travel Date: ${date}` : 'All upcoming dates'} &bull;{' '}
            <strong>{sortedSchedules.length}</strong> buses found
          </div>
        </div>
        <div className="d-flex gap-2 align-items-center">
          <select
            className="form-select form-select-sm"
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            style={{ width: 185 }}
          >
            <option value="FARE_ASC">Price: Low to High</option>
            <option value="FARE_DESC">Price: High to Low</option>
            <option value="DEP_ASC">Departure: Earliest First</option>
            <option value="RATING_DESC">Operator Rating</option>
          </select>
          <button
            className="btn btn-sm btn-outline-secondary"
            onClick={() => setSearchParams({ source: destination, destination: source, ...(date ? { date } : {}) })}
          >
            <i className="bi bi-arrow-repeat me-1" /> Reverse
          </button>
          <Link to="/" className="btn btn-sm btn-dark">
            Modify Search
          </Link>
        </div>
      </div>

      {/* Filter pills */}
      <div className="d-flex flex-wrap gap-2 mb-4">
        {BUS_TYPES.map((type) => (
          <button
            key={type}
            className={`btn btn-sm rounded-pill px-3 ${busType === type ? 'btn-bc-primary' : 'btn-light border'}`}
            onClick={() => setBusType(type)}
          >
            {type === 'ALL' ? 'All Bus Types' : formatBusType(type)}
          </button>
        ))}
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-danger" role="status" />
          <div className="text-muted mt-2">Searching live schedules...</div>
        </div>
      ) : sortedSchedules.length === 0 ? (
        <div className="bc-card p-5 text-center">
          <i className="bi bi-bus-front text-muted" style={{ fontSize: '3rem' }} />
          <h5 className="mt-3 fw-bold">No buses found for {source} → {destination}</h5>
          <p className="text-muted mb-3">Try clearing the date filter, reversing the route, or picking an active route below:</p>
          <div className="d-flex justify-content-center gap-2 mb-3">
            {date && (
              <button
                className="btn btn-bc-outline btn-sm"
                onClick={() => setSearchParams({ source, destination })}
              >
                Show All Dates
              </button>
            )}
            <Link to="/" className="btn btn-bc-primary btn-sm">Back to Home</Link>
          </div>
          {availableRoutes.length > 0 && (
            <div className="pt-3 border-top">
              <div className="small fw-semibold text-muted mb-2">Live routes available right now:</div>
              <div className="d-flex flex-wrap justify-content-center gap-2">
                {availableRoutes.slice(0, 12).map((r) => (
                  <button
                    key={r.id}
                    type="button"
                    className="bc-route-chip"
                    onClick={() => {
                      setBusType('ALL');
                      setSearchParams({ source: r.sourceCity, destination: r.destinationCity, ...(date ? { date } : {}) });
                    }}
                  >
                    {r.sourceCity} → {r.destinationCity}
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      ) : (
        <div className="d-flex flex-column gap-3">
          {sortedSchedules.map((s) => (
            <div key={s.id} className="bc-card bc-card-hover p-4">
              <div className="row align-items-center g-3">
                <div className="col-lg-4">
                  <div className="d-flex align-items-center gap-2 mb-1">
                    <h5 className="fw-bold mb-0">{s.busName}</h5>
                    <span className="badge bg-success-subtle text-success">
                      <i className="bi bi-star-fill me-1" />{s.operatorRating}
                    </span>
                  </div>
                  <div className="small text-muted mb-2">
                    {s.operatorName} &bull; {formatBusType(s.busType)} &bull; {s.busNumber}
                  </div>
                  <div className="d-flex flex-wrap gap-1">
                    {(s.amenities || '').split(',').filter(Boolean).slice(0, 5).map((a) => (
                      <span key={a} className="badge bg-light text-secondary border fw-normal">{a.trim()}</span>
                    ))}
                  </div>
                </div>

                <div className="col-lg-4">
                  <div className="d-flex align-items-center justify-content-between text-center">
                    <div>
                      <div className="fs-4 fw-bold">{String(s.departureTime).slice(0, 5)}</div>
                      <div className="small text-muted">{s.sourceCity}</div>
                    </div>
                    <div className="px-3 flex-grow-1">
                      <div className="small text-muted">{formatDuration(s.durationMinutes)}</div>
                      <div className="border-top border-2 my-1" style={{ borderColor: '#cbd5e1' }} />
                      <div className="small text-muted">{s.distanceKm} km &bull; {s.travelDate}</div>
                    </div>
                    <div>
                      <div className="fs-4 fw-bold">{String(s.arrivalTime).slice(0, 5)}</div>
                      <div className="small text-muted">{s.destinationCity}</div>
                    </div>
                  </div>
                </div>

                <div className="col-lg-4 text-lg-end">
                  <div className="small text-muted">Starts from</div>
                  <div className="fs-3 fw-bold text-dark">{formatCurrency(s.fare)}</div>
                  <div className={`small fw-semibold mb-2 ${s.availableSeats <= 5 ? 'text-danger' : 'text-success'}`}>
                    <i className="bi bi-check-circle me-1" />{s.availableSeats} of {s.totalSeats} seats available
                  </div>
                  <Link
                    to={`/schedules/${s.id}/seats`}
                    className={`btn btn-bc-primary px-4 ${s.availableSeats === 0 ? 'disabled' : ''}`}
                  >
                    {s.availableSeats === 0 ? 'Sold Out' : 'Select Seats'}
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
