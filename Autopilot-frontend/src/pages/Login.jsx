import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../components/Toast';
import { Rocket, Eye, EyeOff, ArrowRight, Lock, Mail } from 'lucide-react';
import './Auth.css';

export default function Login() {
  const { login } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await login(email, password);
      addToast('Signed in successfully', 'success');
      navigate('/dashboard');
    } catch (err) {
      setError(err.message || 'Invalid credentials');
      addToast(err.message || 'Login failed', 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="container container-narrow">
        <div className="auth-card card animate-fade-in-up">
          <div className="auth-header">
            <div className="auth-logo-badge">
              <Rocket size={22} />
            </div>
            <h2 className="heading-md">Sign in to Autopilot</h2>
            <p className="text-muted text-sm">Enter your developer account credentials</p>
          </div>

          {error && (
            <div className="auth-error-banner animate-fade-in">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="auth-form">
            <div className="input-group">
              <label htmlFor="email">Work Email</label>
              <div className="input-with-icon">
                <Mail size={16} className="input-icon" />
                <input
                  id="email"
                  type="email"
                  className="input"
                  placeholder="developer@company.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  autoFocus
                />
              </div>
            </div>

            <div className="input-group">
              <div className="flex items-center justify-between">
                <label htmlFor="password">Password</label>
              </div>
              <div className="input-with-icon">
                <Lock size={16} className="input-icon" />
                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  className="input"
                  placeholder="••••••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
                <button
                  type="button"
                  className="input-eye-btn"
                  onClick={() => setShowPassword(!showPassword)}
                >
                  {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-lg auth-submit-btn"
              disabled={loading}
              id="login-submit-btn"
            >
              {loading ? <><span className="spinner" /> Signing in...</> : <><ArrowRight size={18} /> Sign In</>}
            </button>
          </form>

          <div className="auth-footer text-center">
            <span className="text-muted text-sm">Don't have an account yet? </span>
            <Link to="/register" className="auth-link">Create Account</Link>
          </div>
        </div>
      </div>
    </div>
  );
}
