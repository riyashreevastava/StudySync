import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Mail, ArrowLeft, CheckCircle } from 'lucide-react';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import { useToast } from '../../context/ToastContext';

export const ForgotPasswordPage = () => {
  const toast = useToast();
  const [email, setEmail] = useState('');
  const [submitted, setSubmitted] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    setIsLoading(true);

    setTimeout(() => {
      setIsLoading(false);
      setSubmitted(true);
      toast.success('Password reset instructions sent to your email.', 'Email Sent');
    }, 700);
  };

  return (
    <div className="min-h-screen bg-[#f8fafc] flex items-center justify-center p-4 md:p-8">
      <div className="w-full max-w-md bg-white rounded-3xl shadow-card border border-navy-100 p-8 md:p-10 text-center">
        <div className="flex justify-center mb-6">
          <img
            src="/assets/studysync-logo.png"
            alt="StudySync Logo"
            className="h-10 w-auto object-contain"
            onError={(e) => {
              e.target.style.display = 'none';
            }}
          />
        </div>

        {!submitted ? (
          <>
            <h2 className="text-2xl font-extrabold text-navy-900 tracking-tight">
              Reset Password
            </h2>
            <p className="text-xs text-navy-500 mt-2 mb-6 leading-relaxed">
              Enter your registered email address and we'll send you a link to reset your password.
            </p>

            <form onSubmit={handleSubmit} className="space-y-4 text-left">
              <Input
                label="Email address"
                type="email"
                placeholder="Enter your registered email"
                leftIcon={Mail}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />

              <Button
                type="submit"
                variant="primary"
                className="w-full h-11 text-sm font-semibold"
                isLoading={isLoading}
              >
                Send Reset Link
              </Button>
            </form>
          </>
        ) : (
          <div className="py-4">
            <div className="w-14 h-14 rounded-full bg-emerald-50 text-emerald-600 mx-auto flex items-center justify-center mb-4 border border-emerald-100">
              <CheckCircle className="w-8 h-8" />
            </div>
            <h3 className="text-xl font-bold text-navy-900">Check your inbox</h3>
            <p className="text-xs text-navy-500 mt-2 mb-6">
              We've sent password reset instructions to <span className="font-semibold text-navy-800">{email}</span>.
            </p>
            <Button
              variant="outline"
              className="w-full"
              onClick={() => setSubmitted(false)}
            >
              Resend email
            </Button>
          </div>
        )}

        <div className="mt-6 pt-6 border-t border-navy-100">
          <Link
            to="/login"
            className="inline-flex items-center gap-2 text-xs font-semibold text-primary-600 hover:text-primary-700"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Back to login</span>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default ForgotPasswordPage;
