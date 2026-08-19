import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { useNavigate } from 'react-router-dom';
import {
  PlusCircle,
  KeyRound,
  ShieldCheck,
  User,
  Mail,
  Phone,
  DollarSign,
  FileText,
  Copy,
  Check,
  Loader2,
  RefreshCw,
  ArrowRight
} from 'lucide-react';
import paymentService from '../../services/paymentService';
import apiKeyService from '../../services/apiKeyService';
import useAuth from '../../hooks/useAuth';
import { formatCurrency, formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const CreatePayment = () => {
  const { merchant } = useAuth();
  const { register, handleSubmit, setValue, formState: { errors } } = useForm();
  const [loading, setLoading] = useState(false);
  const [createdPayment, setCreatedPayment] = useState(null);
  const [copiedField, setCopiedField] = useState(null);
  const [merchantApiKeys, setMerchantApiKeys] = useState([]);
  const navigate = useNavigate();

  // Generate random UUID for Idempotency Key
  const generateUUID = () => `idemp_${Math.random().toString(36).substring(2, 11)}_${Date.now()}`;

  useEffect(() => {
    // Pre-fill Idempotency Key
    setValue('idempotencyKey', generateUUID());

    // Fetch Merchant's active secret keys to auto-populate if available
    const loadApiKeys = async () => {
      if (merchant?.id) {
        try {
          const keys = await apiKeyService.getApiKeysByMerchant(merchant.id);
          const activeKeys = (Array.isArray(keys) ? keys : []).filter(k => k.status === 'ACTIVE');
          setMerchantApiKeys(activeKeys);
          if (activeKeys.length > 0) {
            setValue('secretKey', activeKeys[0].secretKey);
          }
        } catch {
          // ignore if API key endpoint fails
        }
      }
    };
    loadApiKeys();
  }, [merchant?.id, setValue]);

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const payload = {
        amount: parseFloat(data.amount),
        currency: data.currency,
        customerName: data.customerName,
        customerEmail: data.customerEmail,
        customerPhone: data.customerPhone,
        description: data.description,
      };

      const result = await paymentService.createPayment(
        data.secretKey,
        data.idempotencyKey,
        payload
      );

      setCreatedPayment(result);
      toast.success('Payment created successfully!');
    } catch (error) {
      const msg = error.response?.data?.message || 'Failed to create payment request.';
      toast.error(msg);
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = (text, fieldName) => {
    navigator.clipboard.writeText(text);
    setCopiedField(fieldName);
    toast.success(`Copied ${fieldName} to clipboard`);
    setTimeout(() => setCopiedField(null), 2000);
  };

  return (
    <div className="max-w-3xl mx-auto space-y-8">
      {/* Header */}
      <div>
        <h2 className="text-2xl font-extrabold text-slate-100 flex items-center space-x-3">
          <PlusCircle className="w-7 h-7 text-blue-500" />
          <span>Create Payment Request</span>
        </h2>
        <p className="text-sm text-slate-400 mt-1">
          Generate an idempotent payment reference with customer metadata and secret key header.
        </p>
      </div>

      {!createdPayment ? (
        /* Form Card */
        <div className="bg-slate-900/80 border border-slate-800 rounded-3xl p-6 sm:p-8 shadow-2xl">
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            {/* Header Credentials Group */}
            <div className="p-4 rounded-2xl bg-slate-950/60 border border-slate-800 space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-blue-400 flex items-center space-x-2">
                <KeyRound className="w-4 h-4" />
                <span>API & Header Credentials</span>
              </h3>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {/* Secret Key Header */}
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1.5">
                    X-API-KEY (Secret Key)
                  </label>
                  <input
                    type="text"
                    placeholder="sk_live_..."
                    {...register('secretKey', { required: 'X-API-KEY is required' })}
                    className={`w-full px-3.5 py-2.5 bg-slate-900 border ${
                      errors.secretKey ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                    } rounded-xl text-slate-100 font-mono text-xs focus:outline-none`}
                  />
                  {errors.secretKey && (
                    <p className="text-xs text-rose-400 mt-1">{errors.secretKey.message}</p>
                  )}
                </div>

                {/* Idempotency Key Header */}
                <div>
                  <div className="flex items-center justify-between mb-1.5">
                    <label className="block text-xs font-semibold text-slate-300">
                      Idempotency-Key Header
                    </label>
                    <button
                      type="button"
                      onClick={() => setValue('idempotencyKey', generateUUID())}
                      className="text-[11px] text-blue-400 hover:underline flex items-center space-x-1"
                    >
                      <RefreshCw className="w-3 h-3" />
                      <span>Regenerate</span>
                    </button>
                  </div>
                  <input
                    type="text"
                    {...register('idempotencyKey', { required: 'Idempotency Key required' })}
                    className={`w-full px-3.5 py-2.5 bg-slate-900 border ${
                      errors.idempotencyKey ? 'border-rose-500' : 'border-slate-800 focus:border-blue-500'
                    } rounded-xl text-slate-100 font-mono text-xs focus:outline-none`}
                  />
                  {errors.idempotencyKey && (
                    <p className="text-xs text-rose-400 mt-1">{errors.idempotencyKey.message}</p>
                  )}
                </div>
              </div>
            </div>

            {/* Customer Details */}
            <div className="space-y-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">Customer Details</h3>
              
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                {/* Customer Name */}
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1.5">Customer Name</label>
                  <div className="relative">
                    <User className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                    <input
                      type="text"
                      placeholder="Jane Doe"
                      {...register('customerName', { required: 'Customer name is required' })}
                      className="w-full pl-9 pr-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500"
                    />
                  </div>
                  {errors.customerName && <p className="text-xs text-rose-400 mt-1">{errors.customerName.message}</p>}
                </div>

                {/* Customer Email */}
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1.5">Customer Email</label>
                  <div className="relative">
                    <Mail className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                    <input
                      type="email"
                      placeholder="jane@example.com"
                      {...register('customerEmail', { required: 'Customer email is required' })}
                      className="w-full pl-9 pr-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500"
                    />
                  </div>
                  {errors.customerEmail && <p className="text-xs text-rose-400 mt-1">{errors.customerEmail.message}</p>}
                </div>

                {/* Customer Phone */}
                <div>
                  <label className="block text-xs font-semibold text-slate-300 mb-1.5">Customer Phone</label>
                  <div className="relative">
                    <Phone className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                    <input
                      type="tel"
                      placeholder="9876543210"
                      {...register('customerPhone', { required: 'Phone is required' })}
                      className="w-full pl-9 pr-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500"
                    />
                  </div>
                  {errors.customerPhone && <p className="text-xs text-rose-400 mt-1">{errors.customerPhone.message}</p>}
                </div>
              </div>
            </div>

            {/* Payment Specifications */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              {/* Amount */}
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Amount</label>
                <div className="relative">
                  <DollarSign className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="number"
                    step="0.01"
                    placeholder="100.00"
                    {...register('amount', {
                      required: 'Amount is required',
                      min: { value: 0.01, message: 'Amount must be greater than 0' }
                    })}
                    className="w-full pl-9 pr-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500"
                  />
                </div>
                {errors.amount && <p className="text-xs text-rose-400 mt-1">{errors.amount.message}</p>}
              </div>

              {/* Currency Dropdown */}
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Currency</label>
                <select
                  {...register('currency', { required: 'Currency required' })}
                  className="w-full px-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500 cursor-pointer"
                >
                  <option value="INR">INR (₹)</option>
                  <option value="USD">USD ($)</option>
                  <option value="EUR">EUR (€)</option>
                </select>
              </div>
            </div>

            {/* Description */}
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Payment Description</label>
              <textarea
                rows={2}
                placeholder="e.g. Order payment for SaaS subscription #1042"
                {...register('description')}
                className="w-full px-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-blue-500"
              />
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={loading}
              className="w-full py-3.5 px-4 bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white font-semibold text-sm rounded-xl shadow-lg shadow-blue-600/25 transition-all flex items-center justify-center space-x-2 disabled:opacity-50 cursor-pointer"
            >
              {loading ? (
                <>
                  <Loader2 className="w-5 h-5 animate-spin" />
                  <span>Processing Payment Request...</span>
                </>
              ) : (
                <>
                  <span>Generate Payment Request</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>
        </div>
      ) : (
        /* Success Output Card */
        <div className="bg-slate-900/90 border border-emerald-500/30 rounded-3xl p-8 shadow-2xl space-y-6">
          <div className="flex items-center space-x-4">
            <div className="w-12 h-12 rounded-2xl bg-emerald-500/10 border border-emerald-500/20 flex items-center justify-center text-emerald-400">
              <Check className="w-6 h-6" />
            </div>
            <div>
              <h3 className="text-xl font-bold text-slate-100">Payment Generated Successfully</h3>
              <p className="text-xs text-slate-400">Reference stored in system database.</p>
            </div>
          </div>

          <div className="p-4 rounded-2xl bg-slate-950 border border-slate-800 space-y-3 font-mono text-xs">
            <div className="flex items-center justify-between">
              <span className="text-slate-400">Payment Reference:</span>
              <div className="flex items-center space-x-2">
                <span className="text-blue-400 font-bold">{createdPayment.paymentId || createdPayment.paymentReference}</span>
                <button
                  onClick={() => copyToClipboard(createdPayment.paymentId || createdPayment.paymentReference, 'Reference')}
                  className="text-slate-400 hover:text-white p-1"
                >
                  {copiedField === 'Reference' ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                </button>
              </div>
            </div>

            <div className="flex items-center justify-between">
              <span className="text-slate-400">Status:</span>
              <span className={`px-2 py-0.5 rounded-full border text-[11px] font-sans font-semibold ${getStatusBadgeClass(createdPayment.status)}`}>
                {createdPayment.status}
              </span>
            </div>

            <div className="flex items-center justify-between">
              <span className="text-slate-400">Amount:</span>
              <span className="text-slate-200 font-bold">{formatCurrency(createdPayment.amount, createdPayment.currency)}</span>
            </div>

            <div className="flex items-center justify-between">
              <span className="text-slate-400">Created At:</span>
              <span className="text-slate-300">{formatDate(createdPayment.createdAt)}</span>
            </div>
          </div>

          <div className="flex items-center space-x-4">
            <button
              onClick={() => setCreatedPayment(null)}
              className="flex-1 py-3 bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-semibold rounded-xl transition-colors cursor-pointer"
            >
              Create Another Payment
            </button>
            <button
              onClick={() => navigate(`/payments/${createdPayment.paymentId || createdPayment.paymentReference}`)}
              className="flex-1 py-3 bg-blue-600 hover:bg-blue-500 text-white text-sm font-semibold rounded-xl transition-colors cursor-pointer"
            >
              View Payment Details
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default CreatePayment;
