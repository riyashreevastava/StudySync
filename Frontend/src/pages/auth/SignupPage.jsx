import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { User, Mail, Lock } from 'lucide-react';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import { useToast } from '../../context/ToastContext';

export const SignupPage = () => {
  const navigate = useNavigate();
  const toast = useToast();

  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',
    agreeTerms: false,
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!formData.agreeTerms) {
      toast.warning('Please accept the Terms of Service and Privacy Policy.', 'Terms Required');
      return;
    }
    if (formData.password !== formData.confirmPassword) {
      toast.error('Passwords do not match.', 'Password Mismatch');
      return;
    }

    setIsLoading(true);
    setTimeout(() => {
      setIsLoading(false);
      localStorage.setItem('userEmail', formData.email || 'student@studysync.edu');
      localStorage.setItem('userName', formData.fullName || 'New Student');
      localStorage.setItem('userRole', 'STUDENT');
      localStorage.setItem('userId', '1');
      localStorage.setItem('token', 'studysync_demo_session_token');
      toast.success('Account created successfully!', 'Welcome to StudySync');
      navigate('/dashboard');
    }, 600);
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
                Create Account
              </h2>
              <p className="text-sm text-navy-500 mt-2 leading-relaxed">
                Start your journey to smarter learning, organized study routines, and improved focus.
              </p>
            </div>
          </div>

          {/* Student Illustration */}
          <div className="my-8 flex justify-center">
            <div className="relative">
              <img
                src="/assets/signup-illustration.png"
                alt="Student creating account"
                className="max-h-48 w-auto object-contain drop-shadow-md"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'flex';
                }}
              />
              <div className="hidden w-44 h-44 rounded-full bg-primary-100/60 items-center justify-center">
                <span className="text-4xl">🚀</span>
              </div>
            </div>
          </div>

          <div className="text-xs text-navy-400">
            © 2026 StudySync. All rights reserved.
          </div>
        </div>

        {/* Right Side: Signup Form */}
        <div className="p-8 md:p-12 flex flex-col justify-center">
          <div className="mb-5">
            <h3 className="text-xl font-bold text-navy-900">Create your account</h3>
            <p className="text-xs text-navy-500 mt-1">Fill in the information below to get started</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-3.5">
            <Input
              label="Full Name"
              placeholder="Enter your full name"
              leftIcon={User}
              value={formData.fullName}
              onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
              required
            />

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
              placeholder="Create a password"
              leftIcon={Lock}
              value={formData.password}
              onChange={(e) => setFormData({ ...formData, password: e.target.value })}
              required
            />

            <Input
              label="Confirm Password"
              type="password"
              placeholder="Confirm your password"
              leftIcon={Lock}
              value={formData.confirmPassword}
              onChange={(e) => setFormData({ ...formData, confirmPassword: e.target.value })}
              required
            />

            <div className="flex items-start gap-2 pt-1 text-xs">
              <input
                type="checkbox"
                id="terms"
                checked={formData.agreeTerms}
                onChange={(e) => setFormData({ ...formData, agreeTerms: e.target.checked })}
                className="mt-0.5 w-4 h-4 rounded border-navy-300 text-primary-600 focus:ring-primary-500"
                required
              />
              <label htmlFor="terms" className="text-navy-600 leading-tight">
                I agree to the{' '}
                <span className="text-primary-600 font-semibold cursor-pointer hover:underline">
                  Terms of Service
                </span>{' '}
                and{' '}
                <span className="text-primary-600 font-semibold cursor-pointer hover:underline">
                  Privacy Policy
                </span>
              </label>
            </div>

            <Button
              type="submit"
              variant="primary"
              className="w-full h-11 text-sm font-semibold mt-2"
              isLoading={isLoading}
            >
              Sign Up
            </Button>

            <div className="relative my-4">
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

            <div className="text-center pt-3">
              <p className="text-xs text-navy-500">
                Already have an account?{' '}
                <Link
                  to="/login"
                  className="font-bold text-primary-600 hover:text-primary-700 hover:underline"
                >
                  Login
                </Link>
              </p>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default SignupPage;
