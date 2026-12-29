import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const POPULAR_ROUTES = [
  { source: 'Hyderabad', destination: 'Bengaluru', fare: '₹850+' },
  { source: 'Hyderabad', destination: 'Chennai', fare: '₹1,150+' },
  { source: 'Bengaluru', destination: 'Chennai', fare: '₹590+' },
  { source: 'Mumbai', destination: 'Pune', fare: '₹480+' },
  { source: 'Delhi', destination: 'Jaipur', fare: '₹760+' }
];

const HERO_STATS = [
  { value: '500+', label: 'Daily Routes' },
  { value: '4.7★', label: 'Operator Rating' },
  { value: '90%', label: 'Max Refund Policy' },
  { value: '24/7', label: 'Travel Support' }
];

const OFFERS = [
  {
    code: 'FIRSTBUS',
    badge: 'NEW USER',
    title: 'Flat 20% Off First Ride',
    subtitle: 'Save up to ₹250 on your very first intercity bus booking.',
    validity: 'Min. booking ₹500',
    gradient: 'linear-gradient(135deg, #d84e55 0%, #9f1239 100%)',
    icon: 'bi-gift-fill'
  },
  {
    code: 'WEEKEND15',
    badge: 'WEEKEND',
    title: '15% Off Weekend Trips',
    subtitle: 'Plan Friday–Sunday getaways on Volvo & A/C Sleeper coaches.',
    validity: 'Valid Fri – Sun',
    gradient: 'linear-gradient(135deg, #1d4ed8 0%, #1e3a8a 100%)',
    icon: 'bi-calendar-heart-fill'
  },
  {
    code: 'SLEEPER200',
    badge: 'A/C SLEEPER',
    title: 'Save ₹200 on Sleepers',
    subtitle: 'Extra comfort on overnight routes like HYD → BLR & BLR → CHE.',
    validity: 'Min. booking ₹1,000',
    gradient: 'linear-gradient(135deg, #0f766e 0%, #115e59 100%)',
    icon: 'bi-moon-stars-fill'
  },
  {
    code: 'GROUP10',
    badge: 'GROUP DEAL',
    title: '10% Off Group Bookings',
    subtitle: 'Book 3 or more seats together and save instantly on your trip.',
    validity: '3+ seats in one PNR',
    gradient: 'linear-gradient(135deg, #c2410c 0%, #7c2d12 100%)',
    icon: 'bi-people-fill'
  }
];

const TRAVEL_BENEFITS = [
  {
    icon: 'bi-patch-check-fill',
    color: 'primary',
    title: 'Verified Bus Operators',
    text: 'Travel safely with top-rated intercity partners, clean coaches, and punctual departures.'
  },
  {
    icon: 'bi-grid-3x3-gap-fill',
    color: 'success',
    title: 'Pick Your Preferred Seat',
    text: 'Choose Lower or Upper sleeper berths and window or aisle seats right before checkout.'
  },
  {
    icon: 'bi-arrow-counterclockwise',
    color: 'warning',
    title: 'Flexible Cancellations',
    text: 'Cancel online before departure and get up to 90% back under our clear refund policy.'
  },
  {
    icon: 'bi-headset',
    color: 'danger',
    title: '24/7 Travel Assistance',
    text: 'Instant e-ticket access, boarding point details, and live booking updates anytime.'
  }
];

const TOP_OPERATORS = [
  {
    name: 'Deccan Travels',
    rating: '4.7',
    fleet: 'Volvo Multi-Axle • A/C Sleeper',
    route: { source: 'Hyderabad', destination: 'Bengaluru' }
  },
  {
    name: 'Southern Express',
    rating: '4.5',
    fleet: 'A/C Seater • Non-A/C Sleeper',
    route: { source: 'Bengaluru', destination: 'Chennai' }
  },
  {
    name: 'Western Star Lines',
    rating: '4.6',
    fleet: 'Volvo Cruiser • Luxury Express',
    route: { source: 'Mumbai', destination: 'Pune' }
  }
];

const FAQS = [
  {
    id: 'faq1',
    q: 'How do I book a bus ticket on BusConnect?',
    a: 'Enter your source city, destination city, and travel date above. Choose your preferred bus, select your seats from the interactive layout, fill in passenger details, and complete payment to receive an instant e-ticket with PNR.'
  },
  {
    id: 'faq2',
    q: 'Can I cancel my ticket and get a refund?',
    a: 'Yes! You can cancel directly from My Bookings before departure: 90% refund for 24+ hours prior, 75% for 12–24 hours, 50% for 6–12 hours, and 25% under 6 hours.'
  },
  {
    id: 'faq3',
    q: 'How can I download or verify my e-ticket?',
    a: 'Use the PNR Lookup section below (or open My Bookings) to view and print your official e-ticket or save it as a PDF.'
  },
  {
    id: 'faq4',
    q: 'How do I apply a promo offer?',
    a: 'Click any offer card above to copy the promo code. You can also explore seasonal discounts across popular Volvo and A/C Sleeper routes.'
  }
];

export default function HomePage() {
  const navigate = useNavigate();
  const now = new Date();
  const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;

  const [cities, setCities] = useState([
    'Bengaluru', 'Chennai', 'Delhi', 'Goa', 'Hyderabad', 'Jaipur',
    'Madurai', 'Mumbai', 'Mysuru', 'Pune', 'Vijayawada', 'Visakhapatnam'
  ]);
  const [source, setSource] = useState('Hyderabad');
  const [destination, setDestination] = useState('Bengaluru');
  const [date, setDate] = useState(today);
  const [pnrInput, setPnrInput] = useState('');
  const [copiedCode, setCopiedCode] = useState('');

  useEffect(() => {
    api.get('/buses/cities')
      .then(({ data }) => {
        if (Array.isArray(data) && data.length > 0) setCities(data);
      })
      .catch(() => {});
  }, []);

  const handleSwap = () => {
    setSource(destination);
    setDestination(source);
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (!source || !destination) return;
    navigate(`/search?source=${encodeURIComponent(source)}&destination=${encodeURIComponent(destination)}&date=${date}`);
  };

  const handlePnrLookup = (e) => {
    e.preventDefault();
    if (!pnrInput.trim()) return;
    navigate(`/ticket/${encodeURIComponent(pnrInput.trim().toUpperCase())}`);
  };

  const handleCopyCode = (code) => {
    if (navigator.clipboard) {
      navigator.clipboard.writeText(code).catch(() => {});
    }
    setCopiedCode(code);
    setTimeout(() => setCopiedCode((prev) => (prev === code ? '' : prev)), 2000);
  };

  return (
    <>
      <section className="bc-hero">
        <div className="bc-hero-pattern" />
        <div className="container position-relative">
          <div className="row align-items-center g-4">
            <div className="col-lg-8">
              <span className="bc-hero-badge">
                <i className="bi bi-lightning-charge-fill me-2" /> Instant Seat Selection & E-Ticket Confirmation
              </span>
              <h1 className="bc-hero-title mb-3">
                Book Intercity Bus Tickets Across India, <span className="bc-hero-accent">Effortlessly.</span>
              </h1>
              <p className="bc-hero-sub mb-0">
                Compare trusted Volvo, A/C Sleeper & Semi-Sleeper operators, pick your exact berth, and unlock exclusive travel offers on every trip.
              </p>
            </div>
            <div className="col-lg-4 d-none d-lg-block">
              <div className="bc-hero-stats">
                {HERO_STATS.map((st) => (
                  <div key={st.label} className="bc-hero-stat">
                    <div className="bc-hero-stat-value">{st.value}</div>
                    <div className="bc-hero-stat-label">{st.label}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>

      <div className="container">
        <div className="bc-search-card">
          <form onSubmit={handleSearch}>
            <div className="row g-3 align-items-end">
              <div className="col-md-4">
                <label className="bc-field-label">
                  <i className="bi bi-geo-alt-fill text-danger me-1" /> From
                </label>
                <input
                  list="bc-cities"
                  className="form-control form-control-lg bc-input"
                  value={source}
                  onChange={(e) => setSource(e.target.value)}
                  placeholder="Enter source city"
                  required
                />
              </div>

              <div className="col-md-1 text-center d-none d-md-block">
                <button
                  type="button"
                  className="bc-swap-btn"
                  title="Swap cities"
                  onClick={handleSwap}
                >
                  <i className="bi bi-arrow-left-right" />
                </button>
              </div>

              <div className="col-md-3">
                <label className="bc-field-label">
                  <i className="bi bi-pin-map-fill text-success me-1" /> To
                </label>
                <input
                  list="bc-cities"
                  className="form-control form-control-lg bc-input"
                  value={destination}
                  onChange={(e) => setDestination(e.target.value)}
                  placeholder="Enter destination city"
                  required
                />
              </div>

              <div className="col-md-2">
                <label className="bc-field-label">
                  <i className="bi bi-calendar-event me-1" /> Date
                </label>
                <input
                  type="date"
                  className="form-control form-control-lg bc-input"
                  value={date}
                  min={today}
                  onChange={(e) => setDate(e.target.value)}
                />
              </div>

              <div className="col-md-2 d-grid">
                <button type="submit" className="btn btn-bc-primary btn-lg">
                  <i className="bi bi-search me-1" /> Search
                </button>
              </div>
            </div>
            <datalist id="bc-cities">
              {cities.map((c) => <option key={c} value={c} />)}
            </datalist>
          </form>

          <div className="bc-popular-strip">
            <span className="small text-muted fw-semibold me-1">Popular routes:</span>
            {POPULAR_ROUTES.map((r) => (
              <button
                key={`${r.source}-${r.destination}`}
                type="button"
                className="bc-route-chip"
                onClick={() => navigate(`/search?source=${encodeURIComponent(r.source)}&destination=${encodeURIComponent(r.destination)}&date=${date}`)}
              >
                {r.source} → {r.destination} <span className="text-danger fw-semibold ms-1">{r.fare}</span>
              </button>
            ))}
          </div>
        </div>

        {/* Trending Offers & Deals */}
        <section className="mt-5">
          <div className="bc-section-head">
            <div>
              <div className="bc-section-eyebrow">Save More</div>
              <h4 className="bc-section-title">
                <i className="bi bi-tags-fill text-danger me-2" /> Exclusive Offers & Deals
              </h4>
              <p className="small text-muted mb-0">Grab extra savings on your next intercity journey.</p>
            </div>
            <span className="badge bg-danger-subtle text-danger px-3 py-2 rounded-pill">
              Click any code to copy
            </span>
          </div>

          <div className="row g-3">
            {OFFERS.map((offer) => {
              const isCopied = copiedCode === offer.code;
              return (
                <div className="col-md-6 col-lg-3" key={offer.code}>
                  <div
                    className="bc-offer-card h-100 p-4 text-white d-flex flex-column justify-content-between"
                    style={{ background: offer.gradient }}
                  >
                    <div className="position-relative" style={{ zIndex: 1 }}>
                      <div className="d-flex justify-content-between align-items-center mb-3">
                        <span className="bc-offer-badge">{offer.badge}</span>
                        <i className={`bi ${offer.icon} fs-4 opacity-75`} />
                      </div>
                      <h5 className="fw-bold mb-2">{offer.title}</h5>
                      <p className="small opacity-75 mb-3">{offer.subtitle}</p>
                    </div>
                    <div className="position-relative" style={{ zIndex: 1 }}>
                      <div className="small opacity-75 mb-2">{offer.validity}</div>
                      <button
                        type="button"
                        className="bc-offer-code-btn w-100 d-flex justify-content-between align-items-center"
                        onClick={() => handleCopyCode(offer.code)}
                      >
                        <span className="fw-bold letter-spacing-1">{offer.code}</span>
                        <span className="small fw-semibold">
                          {isCopied ? (
                            <><i className="bi bi-check2-circle me-1" />Copied!</>
                          ) : (
                            <><i className="bi bi-copy me-1" />Copy</>
                          )}
                        </span>
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </section>

        {/* Why Travel With BusConnect */}
        <section className="mt-5">
          <div className="bc-section-head">
            <div>
              <div className="bc-section-eyebrow">Travel Smarter</div>
              <h4 className="bc-section-title">Why Book With BusConnect?</h4>
              <p className="small text-muted mb-0">Built for comfortable, reliable, and stress-free road travel.</p>
            </div>
          </div>
          <div className="row g-3">
            {TRAVEL_BENEFITS.map((item) => (
              <div className="col-md-6 col-lg-3" key={item.title}>
                <div className="bc-card bc-card-hover p-4 h-100">
                  <div className={`bc-stat-icon bg-${item.color}-subtle text-${item.color} mb-3`}>
                    <i className={`bi ${item.icon}`} />
                  </div>
                  <h6 className="fw-bold mb-2">{item.title}</h6>
                  <p className="small text-muted mb-0">{item.text}</p>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Top Rated Operators */}
        <section className="mt-5">
          <div className="bc-section-head">
            <div>
              <div className="bc-section-eyebrow">Trusted Partners</div>
              <h4 className="bc-section-title">Top-Rated Bus Operators</h4>
              <p className="small text-muted mb-0">Explore buses from our most trusted travel partners.</p>
            </div>
          </div>
          <div className="row g-3">
            {TOP_OPERATORS.map((op) => (
              <div className="col-md-4" key={op.name}>
                <div className="bc-card bc-card-hover p-4 h-100 d-flex flex-column justify-content-between">
                  <div>
                    <div className="d-flex justify-content-between align-items-center mb-2">
                      <h6 className="fw-bold mb-0">{op.name}</h6>
                      <span className="badge bg-success-subtle text-success">
                        <i className="bi bi-star-fill me-1" />{op.rating}
                      </span>
                    </div>
                    <p className="small text-muted mb-3">{op.fleet}</p>
                  </div>
                  <button
                    type="button"
                    className="btn btn-sm btn-bc-outline align-self-start"
                    onClick={() => navigate(`/search?source=${encodeURIComponent(op.route.source)}&destination=${encodeURIComponent(op.route.destination)}&date=${date}`)}
                  >
                    View {op.route.source} → {op.route.destination} <i className="bi bi-arrow-right ms-1" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* PNR Lookup Strip */}
        <div className="bc-pnr-strip p-4 mt-5 text-white">
          <div className="row align-items-center g-3">
            <div className="col-lg-7">
              <h5 className="fw-bold mb-1">
                <i className="bi bi-qr-code-scan text-warning me-2" /> Already have a ticket?
              </h5>
              <p className="text-light opacity-75 small mb-0">
                Enter your 10-character BusConnect PNR (e.g., <code className="text-warning">BC8X2K9P1M</code>) to view, print, or verify your e-ticket.
              </p>
            </div>
            <div className="col-lg-5">
              <form className="input-group" onSubmit={handlePnrLookup}>
                <input
                  type="text"
                  className="form-control"
                  placeholder="Enter PNR number"
                  value={pnrInput}
                  onChange={(e) => setPnrInput(e.target.value)}
                />
                <button className="btn btn-bc-light px-4" type="submit">
                  Check Ticket
                </button>
              </form>
            </div>
          </div>
        </div>

        {/* FAQs */}
        <section className="mt-5 mb-2">
          <div className="bc-section-head">
            <div>
              <div className="bc-section-eyebrow">Help Center</div>
              <h4 className="bc-section-title">Frequently Asked Questions</h4>
              <p className="small text-muted mb-0">Quick answers about bookings, refunds, and e-tickets.</p>
            </div>
          </div>
          <div className="accordion bc-card overflow-hidden" id="bcFaqAccordion">
            {FAQS.map((item, idx) => (
              <div className="accordion-item border-0 border-bottom" key={item.id}>
                <h2 className="accordion-header">
                  <button
                    className={`accordion-button fw-semibold ${idx !== 0 ? 'collapsed' : ''}`}
                    type="button"
                    data-bs-toggle="collapse"
                    data-bs-target={`#${item.id}`}
                    aria-expanded={idx === 0 ? 'true' : 'false'}
                    aria-controls={item.id}
                  >
                    {item.q}
                  </button>
                </h2>
                <div
                  id={item.id}
                  className={`accordion-collapse collapse ${idx === 0 ? 'show' : ''}`}
                  data-bs-parent="#bcFaqAccordion"
                >
                  <div className="accordion-body small text-muted">{item.a}</div>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </>
  );
}
