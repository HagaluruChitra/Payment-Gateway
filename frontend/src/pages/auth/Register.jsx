import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { ShieldCheck, Building2, User, Mail, Phone, Lock, ArrowRight, Loader2 } from 'lucide-react';
import useAuth from '../../hooks/useAuth';
import toast from 'react-hot-toast';

export const Register = () => {
  const { register: registerField, handleSubmit, watch, formState: { errors } } = useForm();
  const { register: registerMerchant } = useAuth();
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const password = watch('password');

  const onSubmit = async (data) => {
    setLoading(true);
    const payload = {
      businessName: data.businessName,
      contactName: data.contactName,
      email: data.email,
      phone: data.phone,
      password: data.password,
    };

    const result = await registerMerchant(payload);
    setLoading(false);

    if (result.success) {
      toast.success('Registration successful! Please sign in with your credentials.');
      navigate('/login');
    } else {
      toast.error(result.message || 'Registration failed. Email or Business Name already in use.');
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 flex items-center justify-center p-4 relative overflow-hidden py-12">
      {/* Glows */}
      <div className="absolute top-1/3 right-1/4 w-96 h-96 bg-blue-600/15 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute bottom-1/3 left-1/4 w-96 h-96 bg-indigo-600/15 rounded-full blur-3xl pointer-events-none" />

      <div className="w-full max-w-lg relative z-10">
        {/* Branding Header */}
        <div className="text-center mb-8">
          <div className="w-14 h-14 mx-auto rounded-2xl bg-gradient-to-tr from-blue-600 to-indigo-500 flex items-center justify-center shadow-xl shadow-blue-500/25 mb-4">
            <ShieldCheck className="w-8 h-8 text-white" />
          </div>
          <h2 className="text-3xl font-extrabold bg-gradient-to-r from-white via-slate-200 to-slate-400 bg-clip-text text-transparent">
            Create Merchant Account
          </h2>
          <p className="text-sm text-slate-400 mt-1">
            Start processing payments securely in minutes
          </p>
        </div>

        {/* Form Card */}
        <div className="bg-slate-900/80 backdrop-blur-xl border border-slate-800 rounded-3xl p-8 shadow-2xl shadow-slate-950/80">
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            {/* Business Name */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                Business Name
              </label>
              <div className="relative">
                <Building2 className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  placeholder="Acme Payments Inc."
                  {...registerField('businessName', { required: 'Business Name is required' })}
                  className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                    errors.businessName ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                  } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                />
              </div>
              {errors.businessName && (
                <p className="text-xs text-rose-400 mt-1">{errors.businessName.message}</p>
              )}
            </div>

            {/* Contact Name */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                Contact Person Name
              </label>
              <div className="relative">
                <User className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  placeholder="John Doe"
                  {...registerField('contactName', { required: 'Contact Name is required' })}
                  className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                    errors.contactName ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                  } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                />
              </div>
              {errors.contactName && (
                <p className="text-xs text-rose-400 mt-1">{errors.contactName.message}</p>
              )}
            </div>

            {/* Grid: Email & Phone */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                  Email
                </label>
                <div className="relative">
                  <Mail className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                  <input
                    type="email"
                    placeholder="merchant@acme.com"
                    {...registerField('email', {
                      required: 'Email required',
                      pattern: { value: /\S+@\S+\.\S+/, message: 'Invalid email' }
                    })}
                    className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                      errors.email ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                    } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                  />
                </div>
                {errors.email && (
                  <p className="text-xs text-rose-400 mt-1">{errors.email.message}</p>
                )}
              </div>

              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                  Phone Number
                </label>
                <div className="relative">
                  <Phone className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                  <input
                    type="tel"
                    placeholder="+91 9876543210"
                    {...registerField('phone', { required: 'Phone required' })}
                    className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                      errors.phone ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                    } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                  />
                </div>
                {errors.phone && (
                  <p className="text-xs text-rose-400 mt-1">{errors.phone.message}</p>
                )}
              </div>
            </div>

            {/* Password */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                Password
              </label>
              <div className="relative">
                <Lock className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  placeholder="••••••••"
                  {...registerField('password', {
                    required: 'Password is required',
                    minLength: { value: 6, message: 'Minimum 6 characters' }
                  })}
                  className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                    errors.password ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                  } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                />
              </div>
              {errors.password && (
                <p className="text-xs text-rose-400 mt-1">{errors.password.message}</p>
              )}
            </div>

            {/* Confirm Password */}
            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-slate-300 mb-1.5">
                Confirm Password
              </label>
              <div className="relative">
                <Lock className="w-5 h-5 text-slate-500 absolute left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  placeholder="••••••••"
                  {...registerField('confirmPassword', {
                    required: 'Confirm password required',
                    validate: (val) => val === password || 'Passwords do not match'
                  })}
                  className={`w-full pl-11 pr-4 py-2.5 bg-slate-950/60 border ${
                    errors.confirmPassword ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                  } rounded-xl text-slate-100 placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500/20`}
                />
              </div>
              {errors.confirmPassword && (
                <p className="text-xs text-rose-400 mt-1">{errors.confirmPassword.message}</p>
              )}
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={loading}
              className="w-full mt-2 py-3 px-4 bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white font-semibold text-sm rounded-xl shadow-lg shadow-blue-600/25 hover:shadow-blue-500/35 transition-all duration-200 flex items-center justify-center space-x-2 disabled:opacity-50 cursor-pointer"
            >
              {loading ? (
                <>
                  <Loader2 className="w-5 h-5 animate-spin" />
                  <span>Registering Merchant...</span>
                </>
              ) : (
                <>
                  <span>Create Merchant Account</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>

          {/* Footer Navigation */}
          <div className="mt-6 pt-6 border-t border-slate-800/80 text-center">
            <p className="text-sm text-slate-400">
              Already have an account?{' '}
              <Link
                to="/login"
                className="font-semibold text-blue-400 hover:text-blue-300 hover:underline transition-colors"
              >
                Sign In
              </Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Register;
