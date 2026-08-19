import React, { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { RotateCcw, PlusCircle, RefreshCw, Loader2 } from 'lucide-react';
import refundService from '../../services/refundService';
import paymentService from '../../services/paymentService';
import useAuth from '../../hooks/useAuth';
import { formatCurrency, formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const RefundList = () => {
  const { merchant } = useAuth();
  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const [refunds, setRefunds] = useState([]);
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [showModal, setShowModal] = useState(false);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [refundsRes, paymentsRes] = await Promise.all([
        refundService.getAllRefunds().catch(() => []),
        merchant?.id ? paymentService.getPaymentsByMerchant(merchant.id).catch(() => []) : paymentService.getAllPayments().catch(() => [])
      ]);

      setRefunds(Array.isArray(refundsRes) ? refundsRes : []);
      setPayments(Array.isArray(paymentsRes) ? paymentsRes : []);
    } catch {
      toast.error('Failed to load refund history');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [merchant?.id]);

  const onSubmitRefund = async (data) => {
    setSubmitting(true);
    try {
      const payload = {
        paymentId: parseInt(data.paymentId, 10),
        amount: parseFloat(data.amount),
        reason: data.reason,
      };

      await refundService.createRefund(payload);
      toast.success('Refund request initiated successfully!');
      reset();
      setShowModal(false);
      fetchData();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to initiate refund');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-extrabold text-slate-100 flex items-center space-x-3">
            <RotateCcw className="w-7 h-7 text-indigo-500" />
            <span>Refund Management</span>
          </h2>
          <p className="text-sm text-slate-400">Process refunds and review historical refund logs.</p>
        </div>

        <div className="flex items-center space-x-3">
          <button
            onClick={fetchData}
            className="p-2.5 rounded-xl bg-slate-900 border border-slate-800 text-slate-300 hover:text-white"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>

          <button
            onClick={() => setShowModal(true)}
            className="px-4 py-2.5 rounded-xl bg-gradient-to-r from-indigo-600 to-blue-600 text-white font-semibold text-sm shadow-lg shadow-indigo-600/20 flex items-center space-x-2 cursor-pointer"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Initiate Refund</span>
          </button>
        </div>
      </div>

      {/* Refund History Table */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl shadow-xl overflow-hidden">
        {loading ? (
          <div className="py-16 text-center text-slate-500 text-sm">Loading refund records...</div>
        ) : refunds.length === 0 ? (
          <div className="py-16 text-center space-y-3">
            <RotateCcw className="w-12 h-12 text-slate-600 mx-auto" />
            <p className="text-slate-400 text-sm">No refund requests processed yet.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-slate-800 bg-slate-950/50 text-xs font-semibold uppercase tracking-wider text-slate-400">
                  <th className="py-3.5 px-4">Refund Reference</th>
                  <th className="py-3.5 px-4">Payment ID</th>
                  <th className="py-3.5 px-4">Amount</th>
                  <th className="py-3.5 px-4">Reason</th>
                  <th className="py-3.5 px-4">Status</th>
                  <th className="py-3.5 px-4">Date</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {refunds.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-800/40">
                    <td className="py-3.5 px-4 font-mono text-xs font-semibold text-indigo-400">
                      {r.refundReference || `REF-${r.id}`}
                    </td>
                    <td className="py-3.5 px-4 font-mono text-xs text-slate-300">
                      {r.paymentId || r.payment?.id || 'N/A'}
                    </td>
                    <td className="py-3.5 px-4 font-bold text-slate-100">{formatCurrency(r.amount)}</td>
                    <td className="py-3.5 px-4 text-xs text-slate-300">{r.reason || 'Customer request'}</td>
                    <td className="py-3.5 px-4">
                      <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${getStatusBadgeClass(r.status)}`}>
                        {r.status}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-xs text-slate-400">{formatDate(r.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Modal: Initiate Refund */}
      {showModal && (
        <div className="fixed inset-0 bg-slate-950/80 backdrop-blur-xs z-50 flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl p-6 w-full max-w-md shadow-2xl space-y-5">
            <h3 className="text-xl font-bold text-slate-100 flex items-center space-x-2">
              <RotateCcw className="w-5 h-5 text-indigo-400" />
              <span>Initiate Refund</span>
            </h3>

            <form onSubmit={handleSubmit(onSubmitRefund)} className="space-y-4">
              {/* Select Payment */}
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Select Payment</label>
                <select
                  {...register('paymentId', { required: 'Payment selection required' })}
                  className="w-full px-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-indigo-500 cursor-pointer"
                >
                  <option value="">-- Choose a Payment --</option>
                  {payments.map(p => (
                    <option key={p.id} value={p.id}>
                      ID #{p.id} - {p.paymentId || p.paymentReference} (₹{p.amount})
                    </option>
                  ))}
                </select>
                {errors.paymentId && <p className="text-xs text-rose-400 mt-1">{errors.paymentId.message}</p>}
              </div>

              {/* Refund Amount */}
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Refund Amount</label>
                <input
                  type="number"
                  step="0.01"
                  placeholder="50.00"
                  {...register('amount', {
                    required: 'Amount required',
                    min: { value: 0.01, message: 'Must be greater than 0' }
                  })}
                  className="w-full px-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-indigo-500"
                />
                {errors.amount && <p className="text-xs text-rose-400 mt-1">{errors.amount.message}</p>}
              </div>

              {/* Reason */}
              <div>
                <label className="block text-xs font-semibold text-slate-300 mb-1.5">Refund Reason</label>
                <textarea
                  rows={3}
                  placeholder="Customer requested cancellation due to duplicate order"
                  {...register('reason', { required: 'Reason is required' })}
                  className="w-full px-3.5 py-2.5 bg-slate-950/60 border border-slate-800 rounded-xl text-slate-100 text-sm focus:outline-none focus:border-indigo-500"
                />
                {errors.reason && <p className="text-xs text-rose-400 mt-1">{errors.reason.message}</p>}
              </div>

              {/* Modal Buttons */}
              <div className="flex items-center space-x-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="flex-1 py-2.5 bg-slate-800 hover:bg-slate-700 text-slate-300 text-sm font-semibold rounded-xl"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="flex-1 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-semibold rounded-xl flex items-center justify-center space-x-2 cursor-pointer"
                >
                  {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : <span>Submit Refund</span>}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default RefundList;
