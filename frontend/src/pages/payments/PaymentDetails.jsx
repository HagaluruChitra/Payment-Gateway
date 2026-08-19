import React, { useEffect, useState } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import {
  CreditCard,
  User,
  Mail,
  Phone,
  DollarSign,
  Calendar,
  XCircle,
  CheckCircle,
  ArrowLeft,
  RefreshCw,
  Copy,
  Check
} from 'lucide-react';
import paymentService from '../../services/paymentService';
import { formatCurrency, formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const PaymentDetails = () => {
  const { reference } = useParams();
  const [payment, setPayment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [updatingStatus, setUpdatingStatus] = useState(false);
  const [selectedStatus, setSelectedStatus] = useState('SUCCESS');
  const [copied, setCopied] = useState(false);
  const navigate = useNavigate();

  const fetchPayment = async () => {
    setLoading(true);
    try {
      const data = await paymentService.getPaymentByReference(reference);
      setPayment(data);
      if (data?.status) setSelectedStatus(data.status);
    } catch {
      toast.error(`Could not fetch payment reference: ${reference}`);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (reference) fetchPayment();
  }, [reference]);

  const handleUpdateStatus = async () => {
    if (!payment) return;
    setUpdatingStatus(true);
    try {
      const updated = await paymentService.updatePaymentStatus(reference, selectedStatus);
      setPayment(updated);
      toast.success(`Payment status updated to ${selectedStatus}`);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to update payment status');
    } finally {
      setUpdatingStatus(false);
    }
  };

  const handleCancel = async () => {
    if (!window.confirm('Are you sure you want to cancel this payment?')) return;
    try {
      const updated = await paymentService.cancelPayment(reference);
      setPayment(updated);
      toast.success('Payment cancelled');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to cancel payment');
    }
  };

  const copyReference = () => {
    navigator.clipboard.writeText(reference);
    setCopied(true);
    toast.success('Reference copied');
    setTimeout(() => setCopied(false), 2000);
  };

  if (loading) {
    return <div className="py-24 text-center text-slate-400 text-sm">Loading payment details...</div>;
  }

  if (!payment) {
    return (
      <div className="py-24 text-center space-y-4">
        <CreditCard className="w-12 h-12 text-slate-600 mx-auto" />
        <p className="text-slate-300 font-semibold">Payment Record Not Found</p>
        <Link to="/payments" className="inline-block px-4 py-2 bg-blue-600 text-white rounded-xl text-sm font-semibold">
          Back to Payments
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      {/* Top Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={() => navigate('/payments')}
          className="flex items-center space-x-2 text-sm text-slate-400 hover:text-slate-200 transition-colors"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>Back to Payments</span>
        </button>

        <div className="flex items-center space-x-3">
          <button
            onClick={fetchPayment}
            className="p-2 rounded-xl bg-slate-900 border border-slate-800 text-slate-400 hover:text-white"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Main Details Card */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl p-6 sm:p-8 shadow-2xl space-y-8">
        {/* Status Pill Header */}
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 border-b border-slate-800 pb-6">
          <div>
            <div className="flex items-center space-x-3">
              <h2 className="text-2xl font-mono font-extrabold text-blue-400">{reference}</h2>
              <button onClick={copyReference} className="text-slate-400 hover:text-white p-1">
                {copied ? <Check className="w-4 h-4 text-emerald-400" /> : <Copy className="w-4 h-4" />}
              </button>
            </div>
            <p className="text-xs text-slate-400 mt-1">Merchant ID: {payment.merchantId}</p>
          </div>

          <div className="flex items-center space-x-3">
            <span className={`px-3 py-1 rounded-full text-xs font-bold uppercase border ${getStatusBadgeClass(payment.status)}`}>
              {payment.status}
            </span>
          </div>
        </div>

        {/* Info Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {/* Payment Amount & Description */}
          <div className="p-5 rounded-2xl bg-slate-950/60 border border-slate-800 space-y-3">
            <h3 className="text-xs font-bold uppercase text-slate-400 tracking-wider">Payment Specifications</h3>
            <div className="space-y-2">
              <div className="flex justify-between items-center text-sm">
                <span className="text-slate-400">Total Amount:</span>
                <span className="text-2xl font-extrabold text-slate-100">
                  {formatCurrency(payment.amount, payment.currency)}
                </span>
              </div>
              <div className="flex justify-between items-center text-xs">
                <span className="text-slate-400">Currency:</span>
                <span className="font-mono text-slate-200">{payment.currency}</span>
              </div>
              <div className="flex justify-between items-center text-xs">
                <span className="text-slate-400">Created Date:</span>
                <span className="text-slate-300">{formatDate(payment.createdAt)}</span>
              </div>
              {payment.description && (
                <div className="pt-2 border-t border-slate-800">
                  <span className="text-xs text-slate-400 block mb-1">Description:</span>
                  <p className="text-xs text-slate-300">{payment.description}</p>
                </div>
              )}
            </div>
          </div>

          {/* Customer Metadata */}
          <div className="p-5 rounded-2xl bg-slate-950/60 border border-slate-800 space-y-3">
            <h3 className="text-xs font-bold uppercase text-slate-400 tracking-wider">Customer Details</h3>
            <div className="space-y-2 text-sm">
              <div className="flex items-center space-x-3 text-slate-200">
                <User className="w-4 h-4 text-slate-500" />
                <span className="font-medium">{payment.customerName || 'N/A'}</span>
              </div>
              <div className="flex items-center space-x-3 text-slate-300">
                <Mail className="w-4 h-4 text-slate-500" />
                <span className="text-xs font-mono">{payment.customerEmail || 'N/A'}</span>
              </div>
              <div className="flex items-center space-x-3 text-slate-300">
                <Phone className="w-4 h-4 text-slate-500" />
                <span className="text-xs font-mono">{payment.customerPhone || 'N/A'}</span>
              </div>
            </div>
          </div>
        </div>

        {/* Action Controls */}
        <div className="p-5 rounded-2xl bg-slate-950 border border-slate-800 space-y-4">
          <h3 className="text-xs font-bold uppercase text-slate-400 tracking-wider">Update Payment Status</h3>
          <div className="flex flex-col sm:flex-row items-center gap-3">
            <select
              value={selectedStatus}
              onChange={(e) => setSelectedStatus(e.target.value)}
              className="w-full sm:w-64 px-3.5 py-2 bg-slate-900 border border-slate-800 rounded-xl text-slate-200 text-sm focus:outline-none focus:border-blue-500 cursor-pointer"
            >
              <option value="SUCCESS">SUCCESS</option>
              <option value="FAILED">FAILED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>

            <button
              onClick={handleUpdateStatus}
              disabled={updatingStatus || payment.status === 'SUCCESS' || payment.status === 'CANCELLED'}
              className="w-full sm:w-auto px-5 py-2 bg-blue-600 hover:bg-blue-500 text-white font-semibold text-sm rounded-xl transition-all disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
            >
              Update Status
            </button>

            {payment.status !== 'CANCELLED' && payment.status !== 'SUCCESS' && (
              <button
                onClick={handleCancel}
                className="w-full sm:w-auto px-5 py-2 bg-rose-600/20 hover:bg-rose-600/30 text-rose-400 font-semibold text-sm rounded-xl border border-rose-500/20 transition-all cursor-pointer"
              >
                Cancel Payment
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default PaymentDetails;
