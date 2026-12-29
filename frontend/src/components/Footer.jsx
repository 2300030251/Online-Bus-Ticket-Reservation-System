import { Link } from "react-router-dom";

export default function Footer() {
  return (
    <footer className="bc-footer pt-5 pb-3 mt-5 no-print">
      <div className="container">
        <div className="row g-4">

          {/* Brand Section */}
          <div className="col-lg-4 col-md-6">
            <div className="d-flex align-items-center gap-2 mb-3">
              <span
                className="bc-brand-badge"
                style={{
                  width: 38,
                  height: 38,
                  fontSize: "1.2rem"
                }}
              >
                <i className="bi bi-bus-front-fill" />
              </span>

              <h4 className="text-white mb-0 fw-bold">
                BusConnect
              </h4>
            </div>

            <p className="bc-footer-description">
              Your trusted online bus ticket reservation platform.
              Book your journey with ease, enjoy comfortable travel,
              and connect with your favourite destinations.
            </p>

            <p className="fw-semibold text-white">
              Connecting Cities, Connecting People.
            </p>
          </div>

          {/* Quick Links */}
          <div className="col-lg-2 col-md-6">
            <h6 className="bc-footer-heading">Quick Links</h6>

            <ul className="bc-footer-links">
              <li><Link to="/">Home</Link></li>
              <li><Link to="/search">Book Tickets</Link></li>
              <li><Link to="/my-bookings">My Bookings</Link></li>
              <li><Link to="/about">About Us</Link></li>
              <li><Link to="/contact">Contact Us</Link></li>
            </ul>
          </div>

          {/* Customer Support */}
          <div className="col-lg-3 col-md-6">
            <h6 className="bc-footer-heading">
              Customer Support
            </h6>

            <ul className="bc-footer-links">
              <li><Link to="/help">Help Center</Link></li>
              <li><Link to="/faq">FAQs</Link></li>
              <li>
                <Link to="/cancellation-policy">
                  Cancellation Policy
                </Link>
              </li>
              <li>
                <Link to="/refund-policy">
                  Refund Policy
                </Link>
              </li>
              <li>
                <Link to="/privacy-policy">
                  Privacy Policy
                </Link>
              </li>
              <li>
                <Link to="/terms">
                  Terms & Conditions
                </Link>
              </li>
            </ul>
          </div>

          {/* Contact Information */}
          <div className="col-lg-3 col-md-6">
            <h6 className="bc-footer-heading">Contact Us</h6>

            <ul className="bc-footer-links">
              <li>
                <i className="bi bi-geo-alt me-2" />
                India
              </li>

              <li>
                <i className="bi bi-envelope me-2" />
                <Link to="/contact">Email Support</Link>
              </li>

              <li>
                <i className="bi bi-headset me-2" />
                <Link to="/help">Customer Assistance</Link>
              </li>

              <li>
                <i className="bi bi-chat-dots me-2" />
                <Link to="/contact">Send Feedback</Link>
              </li>
            </ul>

            <div className="mt-3">
              <span className="bc-secure-booking">
                <i className="bi bi-shield-check me-2" />
                Safe & Secure Booking
              </span>
            </div>
          </div>

        </div>

        {/* Copyright Section */}
        <hr className="bc-footer-divider" />

        <div className="row align-items-center g-3">
          <div className="col-md-7 text-center text-md-start">
            <p className="bc-copyright mb-0">
              &copy; {new Date().getFullYear()} BusConnect.
              All Rights Reserved.
            </p>
          </div>

          <div className="col-md-5 text-center text-md-end">
            <div className="bc-bottom-links">
              <Link to="/privacy-policy">Privacy Policy</Link>
              <span>|</span>
              <Link to="/terms">Terms of Service</Link>
            </div>
          </div>
        </div>
      </div>
    </footer>
  );
}