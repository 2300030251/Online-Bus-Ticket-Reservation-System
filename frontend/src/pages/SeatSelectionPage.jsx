import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api, { extractErrorMessage, formatBusType, formatCurrency } from '../services/api';
import { useAuth } from '../context/AuthContext';

function SteeringWheelIcon() {
  return (
    <svg width="28" height="28" viewBox="0 0 28 28" fill="none" aria-hidden="true">
      <circle cx="14" cy="14" r="11" stroke="#94a3b8" strokeWidth="2.5" />
      <circle cx="14" cy="14" r="3" fill="#94a3b8" />
      <path d="M3.5 12.5H24.5" stroke="#94a3b8" strokeWidth="2.3" strokeLinecap="round" />
      <path d="M14 17V24.5" stroke="#94a3b8" strokeWidth="2.3" strokeLinecap="round" />
    </svg>
  );
}

function SeaterIcon({ status, selected }) {
  const stroke = selected ? '#15803d' : status === 'AVAILABLE' ? '#16a34a' : '#cbd5e1';
  const fill = selected ? '#16a34a' : status === 'AVAILABLE' ? '#ffffff' : '#eef2f6';
  const barFill = selected ? '#ffffff' : status === 'AVAILABLE' ? '#16a34a' : '#cbd5e1';
  return (
    <svg width="36" height="36" viewBox="0 0 36 36" fill="none" aria-hidden="true">
      {/* Seat body */}
      <rect x="6" y="4" width="24" height="26" rx="6" fill={fill} stroke={stroke} strokeWidth="2" />
      {/* Left armrest */}
      <rect x="3" y="13" width="4.5" height="12" rx="2" fill={fill} stroke={stroke} strokeWidth="1.8" />
      {/* Right armrest */}
      <rect x="28.5" y="13" width="4.5" height="12" rx="2" fill={fill} stroke={stroke} strokeWidth="1.8" />
      {/* Bottom backrest bar */}
      <rect x="10" y="24" width="16" height="3.5" rx="1.75" fill={barFill} />
      {status !== 'AVAILABLE' && (
        <>
          <line x1="11" y1="9" x2="25" y2="23" stroke="#94a3b8" strokeWidth="2" strokeLinecap="round" />
          <line x1="25" y1="9" x2="11" y2="23" stroke="#94a3b8" strokeWidth="2" strokeLinecap="round" />
        </>
      )}
    </svg>
  );
}

function SleeperIcon({ status, selected }) {
  const stroke = selected ? '#15803d' : status === 'AVAILABLE' ? '#16a34a' : '#cbd5e1';
  const fill = selected ? '#16a34a' : status === 'AVAILABLE' ? '#ffffff' : '#eef2f6';
  const pillowFill = selected ? '#dcfce7' : status === 'AVAILABLE' ? '#bbf7d0' : '#dce2ea';
  return (
    <svg width="38" height="70" viewBox="0 0 38 70" fill="none" aria-hidden="true">
      <rect x="3" y="3" width="32" height="64" rx="7" fill={fill} stroke={stroke} strokeWidth="2" />
      <rect x="9" y="55" width="20" height="7" rx="3" fill={pillowFill} />
      {status !== 'AVAILABLE' && (
        <>
          <line x1="12" y1="22" x2="26" y2="40" stroke="#94a3b8" strokeWidth="2" strokeLinecap="round" />
          <line x1="26" y1="22" x2="12" y2="40" stroke="#94a3b8" strokeWidth="2" strokeLinecap="round" />
        </>
      )}
    </svg>
  );
}

export default function SeatSelectionPage() {
  const { scheduleId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [schedule, setSchedule] = useState(null);
  const [seats, setSeats] = useState([]);
  const [selectedSeats, setSelectedSeats] = useState([]);
  const [passengers, setPassengers] = useState({});
  const [boardingPoint, setBoardingPoint] = useState('');
  const [droppingPoint, setDroppingPoint] = useState('');
  const [savedPassengers, setSavedPassengers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('policy'); // 'policy' | 'points' | 'passengers'
  const [activeStep, setActiveStep] = useState(2); // 1: Board/Drop, 2: Select seats, 3: Passenger Info

  useEffect(() => {
    setLoading(true);
    Promise.all([
      api.get(`/schedules/${scheduleId}`),
      api.get(`/schedules/${scheduleId}/seats`)
    ])
      .then(([schRes, seatRes]) => {
        setSchedule(schRes.data);
        setSeats(seatRes.data);
        setBoardingPoint(schRes.data.boardingPoints?.[0] || schRes.data.sourceCity);
        setDroppingPoint(schRes.data.droppingPoints?.[0] || schRes.data.destinationCity);
      })
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load seat layout.')))
      .finally(() => setLoading(false));

    if (user) {
      api.get('/users/me/passengers')
        .then(({ data }) => setSavedPassengers(Array.isArray(data) ? data : []))
        .catch(() => {});
    }
  }, [scheduleId, user]);

  const toggleSeat = (seat) => {
    if (seat.status !== 'AVAILABLE') return;
    setSelectedSeats((prev) => {
      const exists = prev.some((s) => s.seatNumber === seat.seatNumber);
      if (exists) {
        return prev.filter((s) => s.seatNumber !== seat.seatNumber);
      }
      if (prev.length >= 6) {
        setError('Maximum 6 seats can be booked per transaction.');
        return prev;
      }
      setError('');
      setPassengers((p) => ({
        ...p,
        [seat.seatNumber]: p[seat.seatNumber] || { fullName: '', age: 25, gender: 'MALE' }
      }));
      return [...prev, seat];
    });
  };

  const updatePassenger = (seatNumber, field, value) => {
    setPassengers((prev) => ({
      ...prev,
      [seatNumber]: { ...prev[seatNumber], [field]: value }
    }));
  };

  const applySavedPassenger = (seatNumber, sp) => {
    setPassengers((prev) => ({
      ...prev,
      [seatNumber]: { fullName: sp.fullName, age: sp.age, gender: sp.gender }
    }));
  };

  const goToStep = (step) => {
    setActiveStep(step);
    if (step === 1) setActiveTab('points');
    if (step === 2) setActiveTab('policy');
    if (step === 3) setActiveTab('passengers');
  };

  const baseFare = selectedSeats.reduce((sum, s) => sum + Number(s.fare), 0);
  const tax = Math.round(baseFare * 0.05 * 100) / 100;
  const totalAmount = baseFare + tax;

  const handleProceed = async (e) => {
    e.preventDefault();
    if (!user) {
      navigate('/login', { state: { from: { pathname: `/schedules/${scheduleId}/seats` } } });
      return;
    }
    if (selectedSeats.length === 0) {
      setError('Please select at least one seat.');
      goToStep(2);
      return;
    }
    const missing = selectedSeats.find((s) => !passengers[s.seatNumber]?.fullName?.trim());
    if (missing) {
      setError(`Please enter passenger name for seat ${missing.seatNumber}.`);
      goToStep(3);
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const payload = {
        scheduleId: Number(scheduleId),
        boardingPoint,
        droppingPoint,
        passengers: selectedSeats.map((s) => ({
          seatNumber: s.seatNumber,
          fullName: passengers[s.seatNumber]?.fullName?.trim(),
          age: Number(passengers[s.seatNumber]?.age),
          gender: passengers[s.seatNumber]?.gender || 'MALE'
        }))
      };
      const { data } = await api.post('/bookings', payload);
      navigate(`/checkout/${data.id}`, { state: { booking: data } });
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not lock seats. Please refresh and try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  const renderSeatTile = (seat, isSleeper) => {
    const isSelected = selectedSeats.some((s) => s.seatNumber === seat.seatNumber);
    const isAvailable = seat.status === 'AVAILABLE';
    return (
      <button
        key={seat.id}
        type="button"
        className={`rb-seat-tile ${isSleeper ? 'sleeper' : 'seater'} ${isSelected ? 'selected' : ''} ${!isAvailable ? 'sold' : ''}`}
        disabled={!isAvailable}
        onClick={() => toggleSeat(seat)}
        title={`Seat ${seat.seatNumber} (${seat.deck}) — ${isAvailable ? formatCurrency(seat.fare) : 'Sold / Unavailable'}`}
      >
        {isSleeper ? (
          <SleeperIcon status={seat.status} selected={isSelected} />
        ) : (
          <SeaterIcon status={seat.status} selected={isSelected} />
        )}
        <span className={`rb-seat-label ${!isAvailable ? 'sold' : isSelected ? 'selected' : ''}`}>
          {isAvailable ? `₹${Math.round(Number(seat.fare))}` : 'Sold'}
        </span>
      </button>
    );
  };

  const renderDeck = (deckName, showSteering) => {
    const deckSeats = seats.filter((s) => s.deck === deckName);
    if (deckSeats.length === 0) return null;
    const isSleeper = deckSeats[0]?.seatType === 'SLEEPER';

    // Organize seats into rows matching real 1+2 (sleeper/double) or 2+2 (seater) bus aisle layout
    const rowsMap = new Map();
    deckSeats.forEach((s) => {
      const r = s.rowIndex || 1;
      if (!rowsMap.has(r)) rowsMap.set(r, []);
      rowsMap.get(r).push(s);
    });
    const rows = Array.from(rowsMap.entries()).sort((a, b) => a[0] - b[0]);

    return (
      <div className="rb-deck-wrap" key={deckName}>
        <div className="rb-deck-header">
          <h6 className="fw-bold mb-0">{deckName === 'LOWER' ? 'Lower deck' : 'Upper deck'}</h6>
          {showSteering ? <SteeringWheelIcon /> : <span style={{ width: 28, height: 28 }} />}
        </div>

        <div className="rb-deck-shell">
          <div className="d-flex flex-column gap-3">
            {rows.map(([rowNum, rowSeats]) => {
              const sorted = [...rowSeats].sort((a, b) => (a.colIndex || 0) - (b.colIndex || 0));
              const leftSeats = isSleeper ? sorted.slice(0, 1) : sorted.slice(0, 2);
              const rightSeats = isSleeper ? sorted.slice(1) : sorted.slice(2);
              return (
                <div key={rowNum} className="rb-seat-row">
                  <div className="rb-seat-side">
                    {leftSeats.map((s) => renderSeatTile(s, isSleeper))}
                  </div>
                  <div className="rb-aisle" />
                  <div className="rb-seat-side">
                    {rightSeats.map((s) => renderSeatTile(s, isSleeper))}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    );
  };

  if (loading) {
    return (
      <div className="container py-5 text-center">
        <div className="spinner-border text-danger" />
      </div>
    );
  }

  if (!schedule) {
    return (
      <div className="container py-5">
        <div className="alert alert-danger">{error || 'Schedule not found.'}</div>
        <Link to="/" className="btn btn-dark">Return Home</Link>
      </div>
    );
  }

  const boardingList = schedule.boardingPoints?.length ? schedule.boardingPoints : [schedule.sourceCity];
  const droppingList = schedule.droppingPoints?.length ? schedule.droppingPoints : [schedule.destinationCity];
  const hasUpperDeck = seats.some((s) => s.deck === 'UPPER');

  return (
    <div className="rb-booking-page">
      {/* Top Route Header */}
      <div className="rb-top-bar">
        <div className="container-fluid px-lg-4 d-flex align-items-center justify-content-between gap-3">
          <div className="d-flex align-items-center gap-3">
            <Link
              to={`/search?source=${encodeURIComponent(schedule.sourceCity)}&destination=${encodeURIComponent(schedule.destinationCity)}&date=${schedule.travelDate}`}
              className="rb-close-btn"
              title="Back to search results"
            >
              <i className="bi bi-x-lg" />
            </Link>
            <div>
              <h5 className="fw-bold mb-0">
                {schedule.sourceCity} <span className="text-muted mx-1">→</span> {schedule.destinationCity}
              </h5>
              <div className="small text-muted d-none d-sm-block">
                {schedule.operatorName} &bull; {schedule.busName} &bull; {schedule.travelDate}
              </div>
            </div>
          </div>

          <div className="rb-stepper d-none d-md-flex">
            {[
              { id: 1, label: '1. Board/Drop point' },
              { id: 2, label: '2. Select seats' },
              { id: 3, label: '3. Passenger Info' }
            ].map((st) => (
              <button
                key={st.id}
                type="button"
                className={`rb-step-btn ${activeStep === st.id ? 'active' : ''}`}
                onClick={() => goToStep(st.id)}
              >
                {st.label}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Main Split Workspace */}
      <div className="container-fluid px-lg-4 py-4">
        {error && <div className="alert alert-danger py-2 small">{error}</div>}

        <div className="row g-4 align-items-start">
          {/* Left: Vertical Decks side-by-side */}
          <div className="col-lg-7">
            <div className="rb-canvas-card p-3 p-md-4">
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div className="d-flex flex-wrap gap-3 small fw-medium text-secondary">
                  <span className="d-inline-flex align-items-center gap-1">
                    <span className="rb-legend available" /> Available
                  </span>
                  <span className="d-inline-flex align-items-center gap-1">
                    <span className="rb-legend selected" /> Selected
                  </span>
                  <span className="d-inline-flex align-items-center gap-1">
                    <span className="rb-legend sold" /> Sold
                  </span>
                </div>
                <span className="badge bg-light text-dark border">
                  {schedule.availableSeats} of {schedule.totalSeats} seats open
                </span>
              </div>

              <div className={`rb-decks-grid ${hasUpperDeck ? 'two-decks' : 'single-deck'}`}>
                {renderDeck('LOWER', true)}
                {hasUpperDeck && renderDeck('UPPER', false)}
              </div>
            </div>
          </div>

          {/* Right: Operator Details + Tabbed Panel */}
          <div className="col-lg-5">
            <div className="rb-info-card">
              <div className="p-4 pb-0">
                <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
                  <div>
                    <h5 className="fw-bold mb-1">{schedule.operatorName}</h5>
                    <div className="text-muted small">
                      <strong>{String(schedule.departureTime).slice(0, 5)} – {String(schedule.arrivalTime).slice(0, 5)}</strong> &bull; {schedule.travelDate}
                    </div>
                    <div className="text-muted small">{schedule.busName} &bull; {formatBusType(schedule.busType)}</div>
                  </div>
                  <span className="badge bg-success-subtle text-success">
                    <i className="bi bi-star-fill me-1" />{schedule.operatorRating}
                  </span>
                </div>

                <div className="rb-tabs mt-3">
                  <button
                    type="button"
                    className={`rb-tab-btn ${activeTab === 'policy' ? 'active' : ''}`}
                    onClick={() => { setActiveTab('policy'); setActiveStep(2); }}
                  >
                    Cancellation policy
                  </button>
                  <button
                    type="button"
                    className={`rb-tab-btn ${activeTab === 'points' ? 'active' : ''}`}
                    onClick={() => { setActiveTab('points'); setActiveStep(1); }}
                  >
                    Board / Drop
                  </button>
                  <button
                    type="button"
                    className={`rb-tab-btn ${activeTab === 'passengers' ? 'active' : ''}`}
                    onClick={() => { setActiveTab('passengers'); setActiveStep(3); }}
                  >
                    Passenger Info {selectedSeats.length > 0 && <span className="badge bg-danger rounded-pill ms-1">{selectedSeats.length}</span>}
                  </button>
                </div>
              </div>

              <div className="p-4">
                {activeTab === 'policy' && (
                  <div>
                    <h5 className="fw-bold mb-3">Cancellation policy</h5>
                    <div className="rb-refund-callout mb-3">
                      <i className="bi bi-exclamation-circle-fill me-2" />
                      <div>
                        <strong>Important refund details</strong>
                        <div className="small">Refunds are calculated automatically on base fare + GST as per departure time.</div>
                      </div>
                    </div>

                    <div className="table-responsive">
                      <table className="table table-sm rb-policy-table mb-0">
                        <thead>
                          <tr>
                            <th>Time before travel</th>
                            <th className="text-end">Refund</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr className="table-success">
                            <td>24+ hours before departure</td>
                            <td className="text-end fw-bold">90% Refund</td>
                          </tr>
                          <tr>
                            <td>12 – 24 hours before departure</td>
                            <td className="text-end fw-bold">75% Refund</td>
                          </tr>
                          <tr>
                            <td>6 – 12 hours before departure</td>
                            <td className="text-end fw-bold">50% Refund</td>
                          </tr>
                          <tr>
                            <td>Less than 6 hours</td>
                            <td className="text-end fw-bold">25% Refund</td>
                          </tr>
                          <tr>
                            <td>After departure</td>
                            <td className="text-end text-muted">0% Refund</td>
                          </tr>
                        </tbody>
                      </table>
                    </div>

                    <button
                      type="button"
                      className="btn btn-bc-outline w-100 mt-3"
                      onClick={() => goToStep(1)}
                    >
                      Choose Boarding & Dropping Points <i className="bi bi-arrow-right ms-1" />
                    </button>
                  </div>
                )}

                {activeTab === 'points' && (
                  <div>
                    <h6 className="fw-bold mb-2">
                      <i className="bi bi-geo-alt-fill text-danger me-1" /> Select Boarding Point ({schedule.sourceCity})
                    </h6>
                    <div className="d-flex flex-column gap-2 mb-4">
                      {boardingList.map((pt) => (
                        <label key={pt} className={`rb-point-item ${boardingPoint === pt ? 'active' : ''}`}>
                          <input
                            type="radio"
                            name="boarding"
                            checked={boardingPoint === pt}
                            onChange={() => setBoardingPoint(pt)}
                          />
                          <span className="fw-medium">{pt}</span>
                          <span className="ms-auto small text-muted">{String(schedule.departureTime).slice(0, 5)}</span>
                        </label>
                      ))}
                    </div>

                    <h6 className="fw-bold mb-2">
                      <i className="bi bi-pin-map-fill text-success me-1" /> Select Dropping Point ({schedule.destinationCity})
                    </h6>
                    <div className="d-flex flex-column gap-2 mb-3">
                      {droppingList.map((pt) => (
                        <label key={pt} className={`rb-point-item ${droppingPoint === pt ? 'active' : ''}`}>
                          <input
                            type="radio"
                            name="dropping"
                            checked={droppingPoint === pt}
                            onChange={() => setDroppingPoint(pt)}
                          />
                          <span className="fw-medium">{pt}</span>
                          <span className="ms-auto small text-muted">{String(schedule.arrivalTime).slice(0, 5)}</span>
                        </label>
                      ))}
                    </div>

                    <button
                      type="button"
                      className="btn btn-bc-primary w-100"
                      onClick={() => goToStep(selectedSeats.length > 0 ? 3 : 2)}
                    >
                      {selectedSeats.length > 0 ? 'Continue to Passenger Info' : 'Select Seats on Map'}
                    </button>
                  </div>
                )}

                {activeTab === 'passengers' && (
                  <form onSubmit={handleProceed}>
                    <div className="d-flex justify-content-between align-items-center mb-3 small text-muted bg-light rounded-3 px-3 py-2">
                      <span><strong>{boardingPoint}</strong> → <strong>{droppingPoint}</strong></span>
                      <button type="button" className="btn btn-link btn-sm p-0 text-danger" onClick={() => goToStep(1)}>Change</button>
                    </div>

                    {selectedSeats.length === 0 ? (
                      <div className="alert alert-light border text-center small text-muted py-4">
                        <i className="bi bi-hand-index-thumb fs-4 d-block mb-1" />
                        Select at least one seat from the Lower or Upper deck to enter passenger details.
                      </div>
                    ) : (
                      <div className="d-flex flex-column gap-3 mb-3">
                        {selectedSeats.map((seat) => (
                          <div key={seat.seatNumber} className="border rounded-3 p-3 bg-light">
                            <div className="d-flex justify-content-between align-items-center mb-2">
                              <span className="badge bg-success">Seat {seat.seatNumber} ({seat.deck})</span>
                              <span className="small fw-semibold">{formatCurrency(seat.fare)}</span>
                            </div>
                            {savedPassengers.length > 0 && (
                              <div className="mb-2 d-flex flex-wrap gap-1">
                                {savedPassengers.slice(0, 3).map((sp) => (
                                  <button
                                    key={sp.id}
                                    type="button"
                                    className="btn btn-outline-primary py-0 px-2"
                                    style={{ fontSize: '0.72rem' }}
                                    onClick={() => applySavedPassenger(seat.seatNumber, sp)}
                                  >
                                    Use {sp.fullName}
                                  </button>
                                ))}
                              </div>
                            )}
                            <div className="row g-2">
                              <div className="col-12">
                                <input
                                  type="text"
                                  className="form-control form-control-sm"
                                  placeholder="Full name"
                                  required
                                  value={passengers[seat.seatNumber]?.fullName || ''}
                                  onChange={(e) => updatePassenger(seat.seatNumber, 'fullName', e.target.value)}
                                />
                              </div>
                              <div className="col-6">
                                <input
                                  type="number"
                                  className="form-control form-control-sm"
                                  placeholder="Age"
                                  min={1}
                                  max={120}
                                  required
                                  value={passengers[seat.seatNumber]?.age || ''}
                                  onChange={(e) => updatePassenger(seat.seatNumber, 'age', e.target.value)}
                                />
                              </div>
                              <div className="col-6">
                                <select
                                  className="form-select form-select-sm"
                                  value={passengers[seat.seatNumber]?.gender || 'MALE'}
                                  onChange={(e) => updatePassenger(seat.seatNumber, 'gender', e.target.value)}
                                >
                                  <option value="MALE">Male</option>
                                  <option value="FEMALE">Female</option>
                                  <option value="OTHER">Other</option>
                                </select>
                              </div>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}

                    <div className="border-top pt-3 small">
                      <div className="d-flex justify-content-between mb-1">
                        <span className="text-muted">Seats ({selectedSeats.map((s) => s.seatNumber).join(', ') || 'None'})</span>
                        <span>{formatCurrency(baseFare)}</span>
                      </div>
                      <div className="d-flex justify-content-between mb-1">
                        <span className="text-muted">GST (5%)</span>
                        <span>{formatCurrency(tax)}</span>
                      </div>
                      <div className="d-flex justify-content-between fw-bold fs-6 mt-2 pt-2 border-top">
                        <span>Total Payable</span>
                        <span className="text-danger">{formatCurrency(totalAmount)}</span>
                      </div>
                    </div>

                    <button
                      type="submit"
                      className="btn btn-bc-primary w-100 mt-3 py-2"
                      disabled={submitting || selectedSeats.length === 0}
                    >
                      {submitting ? 'Locking Seats...' : (user ? 'Proceed to Payment' : 'Sign In & Continue')}
                    </button>
                  </form>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Sticky Selection Bar */}
      {selectedSeats.length > 0 && activeTab !== 'passengers' && (
        <div className="rb-sticky-bar">
          <div className="container-fluid px-lg-4 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
              <div className="small text-muted">
                {selectedSeats.length} seat{selectedSeats.length > 1 ? 's' : ''} selected: <strong className="text-dark">{selectedSeats.map((s) => s.seatNumber).join(', ')}</strong>
              </div>
              <div className="fs-5 fw-bold text-dark">
                {formatCurrency(totalAmount)} <span className="small fw-normal text-muted">(incl. 5% GST)</span>
              </div>
            </div>
            <button type="button" className="btn btn-bc-primary btn-lg px-4" onClick={() => goToStep(3)}>
              Enter Passenger Info <i className="bi bi-arrow-right ms-1" />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
