import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Lock } from 'lucide-react';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import { useToast } from '../../context/ToastContext';

export const LoginPage = () => {
  const navigate = useNavigate();
  const toast = useToast();

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    rememberMe: false,
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: formData.email, password: formData.password }),
      });
      const body = await response.json().catch(() => ({}));
      if (!response.ok || !body.success || !body.data?.token) {
        throw new Error(body.message || 'Unable to log in. Check your email and password.');
      }
      const user = body.data;
      localStorage.setItem('token', user.token);
      localStorage.setItem('userEmail', user.email);
      localStorage.setItem('userName', user.fullName);
      localStorage.setItem('userRole', user.role);
      localStorage.setItem('userId', String(user.id));
      toast.success(`Welcome back, ${user.fullName}!`, 'Logged In');
      navigate('/dashboard');
    } catch (error) {
      toast.error(error.message || 'Unable to connect to the StudySync server.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#f8fafc] flex items-center justify-center p-4 md:p-8">
      <div className="w-full max-w-4xl bg-white rounded-3xl shadow-card border border-navy-100 overflow-hidden grid grid-cols-1 md:grid-cols-2">
        {/* Left Side: Branding & Illustration */}
        <div className="bg-gradient-to-b from-sky-50/70 to-blue-50/30 p-8 md:p-12 flex flex-col justify-between border-b md:border-b-0 md:border-r border-navy-100">
          <div>
            <div className="flex items-center gap-3">
              <img
                src="/assets/studysync-logo.png"
                alt="StudySync Logo"
                className="h-10 w-auto object-contain"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'flex';
                }}
              />
              <div className="hidden items-center gap-2">
                <div className="w-9 h-9 rounded-xl bg-primary-600 flex items-center justify-center text-white font-bold">
                  SS
                </div>
                <span className="text-2xl font-extrabold text-navy-900">
                  Study<span className="text-primary-600">Sync</span>
                </span>
              </div>
            </div>

            <div className="mt-10">
              <h2 className="text-2xl md:text-3xl font-extrabold text-navy-900 tracking-tight">
                Welcome Back!
              </h2>
              <p className="text-sm text-navy-500 mt-2 leading-relaxed">
                Log in to continue your personalized learning journey and stay on top of your goals.
              </p>
            </div>
          </div>

          {/* Student Illustration */}
          <div className="my-8 flex justify-center">
            <div className="relative">
              <img
                src="/assets/login-illustration.png"
                alt="Student studying with laptop"
                className="max-h-48 w-auto object-contain drop-shadow-md"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'flex';
                }}
              />
              <div className="hidden w-44 h-44 rounded-full bg-primary-100/60 items-center justify-center">
                <span className="text-4xl">📚</span>
              </div>
            </div>
          </div>

          <div className="text-xs text-navy-400">
            © 2026 StudySync. All rights reserved.
          </div>
        </div>

        {/* Right Side: Login Form */}
        <div className="p-8 md:p-12 flex flex-col justify-center">
          <div className="mb-6">
            <h3 className="text-xl font-bold text-navy-900">Login to your account</h3>
            <p className="text-xs text-navy-500 mt-1">Enter your credentials to access your dashboard</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <Input
              label="Email address"
              type="email"
              placeholder="Enter your email"
              leftIcon={Mail}
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              required
            />

            <Input
              label="Password"
              type="password"
              placeholder="Enter your password"
              leftIcon={Lock}
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              required
            />

            <div className="flex items-center justify-between text-xs">
              <label className="flex items-center gap-2 cursor-pointer select-none text-navy-600 hover:text-navy-900">
                <input
                  type="checkbox"
                  checked={formData.rememberMe}
                  onChange={(e) => setFormData({ ...formData, rememberMe: e.target.checked })}
                  className="w-4 h-4 rounded border-navy-300 text-primary-600 focus:ring-primary-500"
                />
                <span>Remember me</span>
              </label>

              <Link
                to="/forgot-password"
                className="text-xs font-semibold text-primary-600 hover:text-primary-700 hover:underline"
              >
                Forgot password?
              </Link>
            </div>

            <Button
              type="submit"
              variant="primary"
              className="w-full h-11 text-sm font-semibold mt-2"
              isLoading={isLoading}
            >
              Login
            </Button>

            <div className="relative my-5">
              <div className="absolute inset-0 flex items-center">
                <div className="w-full border-t border-navy-200" />
              </div>
              <div className="relative flex justify-center text-xs">
                <span className="px-3 bg-white text-navy-400 font-medium">or continue with</span>
              </div>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <button
                type="button"
                onClick={() => navigate('/dashboard')}
                className="flex items-center justify-center gap-2 h-10 px-3 border border-navy-200 rounded-xl text-xs font-semibold text-navy-700 hover:bg-navy-50 hover:border-navy-300 transition-colors shadow-sm"
              >
                <svg className="w-4 h-4" viewBox="0 0 24 24">
                  <path
                    fill="#4285F4"
                    d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                  />
                  <path
                    fill="#34A853"
                    d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                  />
                  <path
                    fill="#FBBC05"
                    d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"
                  />
                  <path
                    fill="#EA4335"
                    d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"
                  />
                </svg>
                <span>Google</span>
              </button>

              <button
                type="button"
                onClick={() => navigate('/dashboard')}
                className="flex items-center justify-center gap-2 h-10 px-3 border border-navy-200 rounded-xl text-xs font-semibold text-navy-700 hover:bg-navy-50 hover:border-navy-300 transition-colors shadow-sm"
              >
                <svg className="w-4 h-4" viewBox="0 0 21 21">
                  <path fill="#f25022" d="M1 1h9v9H1z" />
                  <path fill="#00a4ef" d="M1 11h9v9H1z" />
                  <path fill="#7fba00" d="M11 1h9v9h-9z" />
                  <path fill="#ffb900" d="M11 11h9v9h-9z" />
                </svg>
                <span>Microsoft</span>
              </button>
            </div>

            <div className="text-center pt-4">
              <p className="text-xs text-navy-500">
                Don't have an account?{' '}
                <Link
                  to="/signup"
                  className="font-bold text-primary-600 hover:text-primary-700 hover:underline"
                >
                  Sign up
                </Link>
              </p>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
