import { useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { Rocket, Menu, X, LogOut, ChevronDown, User, Plus, LayoutDashboard } from 'lucide-react';
import './Navbar.css';

export default function Navbar() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [dropdownOpen, setDropdownOpen] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 15);
    window.addEventListener('scroll', onScroll);
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => {
    setMobileOpen(false);
    setDropdownOpen(false);
  }, [location]);

  const isLanding = location.pathname === '/';

  return (
    <nav className={`navbar ${scrolled ? 'navbar-scrolled' : ''}`} id="main-navbar">
      <div className="navbar-inner container">
        {/* Brand Logo */}
        <Link to={user ? '/dashboard' : '/'} className="navbar-logo" id="navbar-logo">
          <div className="navbar-logo-badge">
            <Rocket size={18} className="navbar-logo-icon" />
          </div>
          <div className="navbar-logo-text-group">
            <span className="navbar-logo-title">Autopilot</span>
            <span className="navbar-logo-tag hide-mobile">cloud ops</span>
          </div>
        </Link>

        {/* Navigation Links */}
        <div className="navbar-links hide-mobile">
          {isLanding && !user && (
            <>
              <a href="#features" className="navbar-link">Features</a>
              <a href="#architecture" className="navbar-link">BYOC & Security</a>
              <a href="#how-it-works" className="navbar-link">Engine Pipeline</a>
              <a href="#faq" className="navbar-link">FAQ</a>
            </>
          )}
          {user && (
            <>
              <Link
                to="/dashboard"
                className={`navbar-link ${location.pathname === '/dashboard' ? 'active' : ''}`}
              >
                <LayoutDashboard size={15} /> Dashboard
              </Link>
              <Link
                to="/deploy/new"
                className={`navbar-link ${location.pathname === '/deploy/new' ? 'active' : ''}`}
              >
                <Plus size={15} /> New Deployment
              </Link>
            </>
          )}
        </div>

        {/* Auth & Actions */}
        <div className="navbar-actions">
          {!user ? (
            <>
              <Link to="/login" className="btn btn-ghost btn-sm hide-mobile" id="nav-login-btn">
                Sign In
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm" id="nav-signup-btn">
                Launch Platform
              </Link>
            </>
          ) : (
            <div className="navbar-user" id="navbar-user-menu">
              <button
                className="navbar-user-btn"
                onClick={() => setDropdownOpen(!dropdownOpen)}
              >
                <div className="navbar-avatar">
                  {user.name?.[0]?.toUpperCase() || <User size={14} />}
                </div>
                <span className="hide-mobile user-name-label">{user.name?.split(' ')[0]}</span>
                <ChevronDown size={14} className={`navbar-chevron ${dropdownOpen ? 'open' : ''}`} />
              </button>

              {dropdownOpen && (
                <div className="navbar-dropdown animate-fade-in" id="user-dropdown">
                  <div className="navbar-dropdown-header">
                    <span className="navbar-dropdown-name">{user.name}</span>
                    <span className="navbar-dropdown-email">{user.email}</span>
                  </div>
                  <hr className="divider" />
                  <Link to="/dashboard" className="navbar-dropdown-item">
                    <LayoutDashboard size={14} /> Ops Dashboard
                  </Link>
                  <Link to="/deploy/new" className="navbar-dropdown-item">
                    <Plus size={14} /> Deploy New Service
                  </Link>
                  <hr className="divider" />
                  <button className="navbar-dropdown-item navbar-dropdown-logout" onClick={logout}>
                    <LogOut size={14} /> Sign Out
                  </button>
                </div>
              )}
            </div>
          )}

          {/* Mobile Hamburger */}
          <button
            className="navbar-hamburger"
            onClick={() => setMobileOpen(!mobileOpen)}
            aria-label="Toggle menu"
          >
            {mobileOpen ? <X size={20} /> : <Menu size={20} />}
          </button>
        </div>
      </div>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="navbar-mobile animate-fade-in">
          {isLanding && !user && (
            <>
              <a href="#features" className="navbar-mobile-link">Features</a>
              <a href="#architecture" className="navbar-mobile-link">BYOC & Security</a>
              <a href="#how-it-works" className="navbar-mobile-link">Engine Pipeline</a>
              <a href="#faq" className="navbar-mobile-link">FAQ</a>
              <hr className="divider" />
              <Link to="/login" className="navbar-mobile-link">Sign In</Link>
              <Link to="/register" className="btn btn-primary btn-sm" style={{ marginTop: 8 }}>Launch Platform</Link>
            </>
          )}
          {user && (
            <>
              <Link to="/dashboard" className="navbar-mobile-link">Dashboard</Link>
              <Link to="/deploy/new" className="navbar-mobile-link">New Deployment</Link>
              <hr className="divider" />
              <button className="navbar-mobile-link" onClick={logout} style={{ color: 'var(--status-error)' }}>
                Sign Out
              </button>
            </>
          )}
        </div>
      )}
    </nav>
  );
}
