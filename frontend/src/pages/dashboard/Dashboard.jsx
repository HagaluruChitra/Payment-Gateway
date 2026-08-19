import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  CreditCard,
  DollarSign,
  CheckCircle,
  Clock,
  XCircle,
  RotateCcw,
  PlusCircle,
  ArrowUpRight,
  TrendingUp,
  RefreshCw,
  Eye
} from 'lucide-react';
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, BarChart, Bar } from 'recharts';
import paymentService from '../../services/paymentService';
import refundService from '../../services/refundService';
import useAuth from '../../hooks/useAuth';
import { formatCurrency, formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const Dashboard = () => {
  const { merchant } = useAuth();
  const [payments, setPayments] = useState([]);
  const [refunds, setRefunds] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    setLoading(true);
    try {
      let paymentsData = [];
      let refundsData = [];

      if (merchant?.id) {
        paymentsData = await paymentService.getPaymentsByMerchant(merchant.id);
      } else {
        paymentsData = await paymentService.getAllPayments();
      }

      try {
        refundsData = await refundService.getAllRefunds();
      } catch {
        refundsData = [];
      }

      setPayments(Array.isArray(paymentsData) ? paymentsData : []);
      setRefunds(Array.isArray(refundsData) ? refundsData : []);
    } catch (error) {
      toast.error('Failed to load dashboard data');
      setPayments([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [merchant?.id]);

  // Metrics Calculations
  const totalPayments = payments.length;
  const successfulPayments = payments.filter(p => p.status === 'SUCCESS');
  const pendingPayments = payments.filter(p => p.status === 'CREATED' || p.status === 'PENDING');
  const cancelledPayments = payments.filter(p => p.status === 'CANCELLED' || p.status === 'FAILED');
  
  const totalRevenue = successfulPayments.reduce((acc, p) => acc + (parseFloat(p.amount) || 0), 0);
  const totalRefundsCount = refunds.length;
  const totalRefundAmount = refunds.reduce((acc, r) => acc + (parseFloat(r.amount) || 0), 0);

  // Mock chart data derived from actual payments or fallback
  const chartData = [
    { name: 'Mon', revenue: totalRevenue * 0.1, payments: Math.max(1, Math.floor(totalPayments * 0.1)) },
    { name: 'Tue', revenue: totalRevenue * 0.15, payments: Math.max(2, Math.floor(totalPayments * 0.15)) },
    { name: 'Wed', revenue: totalRevenue * 0.25, payments: Math.max(4, Math.floor(totalPayments * 0.25)) },
    { name: 'Thu', revenue: totalRevenue * 0.2, payments: Math.max(3, Math.floor(totalPayments * 0.2)) },
    { name: 'Fri', revenue: totalRevenue * 0.3, payments: Math.max(5, Math.floor(totalPayments * 0.3)) },
  ];

  return (
    <div className="space-[#111827] space-y-6">
      {/* Top Banner */}
      <div className="p-6 rounded-3xl bg-gradient-to-r from-blue-950/60 via-slate-900 to-indigo-950/40 border border-blue-500/20 shadow-xl relative overflow-hidden flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-100">
            Welcome back, {merchant?.businessName || 'Merchant'} 👋
          </h2>
          <p className="text-sm text-slate-400 mt-1">
            Here's a real-time summary of your payment gateway performance today.
          </p>
        </div>

        <div className="flex items-center space-x-3">
          <button
            onClick={fetchData}
            className="px-3.5 py-2 rounded-xl bg-slate-800/80 hover:bg-slate-700 text-slate-300 text-sm font-medium border border-slate-700 flex items-center space-x-2 transition-all cursor-pointer"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            <span>Refresh</span>
          </button>

          <Link
            to="/payments/create"
            className="px-4 py-2 rounded-xl bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white text-sm font-semibold shadow-lg shadow-blue-600/20 flex items-center space-x-2 transition-all"
          >
            <PlusCircle className="w-4 h-4" />
            <span>New Payment</span>
          </Link>
        </div>
      </div>

      {/* Top Metrics Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
        {/* Total Revenue */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Total Revenue</span>
            <div className="p-2.5 rounded-xl bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
              <DollarSign className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-slate-100">{formatCurrency(totalRevenue)}</span>
            <div className="flex items-center space-x-1 text-xs text-emerald-400 mt-1">
              <TrendingUp className="w-3.5 h-3.5" />
              <span>Processed Volume</span>
            </div>
          </div>
        </div>

        {/* Total Payments */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Total Payments</span>
            <div className="p-2.5 rounded-xl bg-blue-500/10 text-blue-400 border border-blue-500/20">
              <CreditCard className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-slate-100">{totalPayments}</span>
            <p className="text-xs text-slate-400 mt-1">Total requests created</p>
          </div>
        </div>

        {/* Successful Payments */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Successful</span>
            <div className="p-2.5 rounded-xl bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
              <CheckCircle className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-emerald-400">{successfulPayments.length}</span>
            <p className="text-xs text-slate-400 mt-1">Completed transactions</p>
          </div>
        </div>

        {/* Pending Payments */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Pending / Created</span>
            <div className="p-2.5 rounded-xl bg-amber-500/10 text-amber-400 border border-amber-500/20">
              <Clock className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-amber-400">{pendingPayments.length}</span>
            <p className="text-xs text-slate-400 mt-1">Awaiting completion</p>
          </div>
        </div>

        {/* Cancelled Payments */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Cancelled / Failed</span>
            <div className="p-2.5 rounded-xl bg-rose-500/10 text-rose-400 border border-rose-500/20">
              <XCircle className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-rose-400">{cancelledPayments.length}</span>
            <p className="text-xs text-slate-400 mt-1">Terminated requests</p>
          </div>
        </div>

        {/* Refunds */}
        <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 shadow-lg hover:border-slate-700/80 transition-all">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Total Refunds</span>
            <div className="p-2.5 rounded-xl bg-indigo-500/10 text-indigo-400 border border-indigo-500/20">
              <RotateCcw className="w-5 h-5" />
            </div>
          </div>
          <div className="mt-3">
            <span className="text-2xl font-extrabold text-indigo-400">{totalRefundsCount}</span>
            <p className="text-xs text-slate-400 mt-1">Value: {formatCurrency(totalRefundAmount)}</p>
          </div>
        </div>
      </div>

      {/* Analytics Charts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Revenue Volume Chart */}
        <div className="p-6 rounded-3xl bg-slate-900/80 border border-slate-800 shadow-xl">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h3 className="text-base font-bold text-slate-100">Revenue Volume</h3>
              <p className="text-xs text-slate-400">Processed volume over time</p>
            </div>
            <span className="text-xs font-semibold text-blue-400 bg-blue-500/10 border border-blue-500/20 px-2.5 py-1 rounded-full">
              Weekly Overview
            </span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={chartData}>
                <defs>
                  <linearGradient id="colorRev" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3B82F6" stopOpacity={0.4}/>
                    <stop offset="95%" stopColor="#3B82F6" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <XAxis dataKey="name" stroke="#64748b" fontSize={12} tickLine={false} />
                <YAxis stroke="#64748b" fontSize={12} tickLine={false} axisLine={false} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '0.75rem', color: '#f8fafc' }}
                  formatter={(value) => [`₹${value.toFixed(2)}`, 'Revenue']}
                />
                <Area type="monotone" dataKey="revenue" stroke="#3B82F6" strokeWidth={3} fillOpacity={1} fill="url(#colorRev)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Payments Count Chart */}
        <div className="p-6 rounded-3xl bg-slate-900/80 border border-slate-800 shadow-xl">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h3 className="text-base font-bold text-slate-100">Payments Per Day</h3>
              <p className="text-xs text-slate-400">Total payment request count</p>
            </div>
            <span className="text-xs font-semibold text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 px-2.5 py-1 rounded-full">
              Transaction Frequency
            </span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData}>
                <XAxis dataKey="name" stroke="#64748b" fontSize={12} tickLine={false} />
                <YAxis stroke="#64748b" fontSize={12} tickLine={false} axisLine={false} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155', borderRadius: '0.75rem', color: '#f8fafc' }}
                  formatter={(value) => [value, 'Payments']}
                />
                <Bar dataKey="payments" fill="#10B981" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Recent Payments Table */}
      <div className="p-6 rounded-3xl bg-slate-900/80 border border-slate-800 shadow-xl">
        <div className="flex items-center justify-between mb-5">
          <div>
            <h3 className="text-lg font-bold text-slate-100">Recent Payment Transactions</h3>
            <p className="text-xs text-slate-400">Latest activity across your account</p>
          </div>
          <Link
            to="/payments"
            className="text-xs font-semibold text-blue-400 hover:text-blue-300 flex items-center space-x-1"
          >
            <span>View All Payments</span>
            <ArrowUpRight className="w-4 h-4" />
          </Link>
        </div>

        {loading ? (
          <div className="py-12 text-center text-slate-500 text-sm">Loading recent payments...</div>
        ) : payments.length === 0 ? (
          <div className="py-12 text-center text-slate-500 text-sm">
            No payments found. <Link to="/payments/create" className="text-blue-400 underline">Create one now</Link>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-slate-800 text-xs font-semibold uppercase tracking-wider text-slate-400">
                  <th className="pb-3 px-3">Reference</th>
                  <th className="pb-3 px-3">Order ID</th>
                  <th className="pb-3 px-3">Customer</th>
                  <th className="pb-3 px-3">Amount</th>
                  <th className="pb-3 px-3">Status</th>
                  <th className="pb-3 px-3">Created</th>
                  <th className="pb-3 px-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {payments.slice(0, 5).map((p) => (
                  <tr key={p.id} className="hover:bg-slate-800/40 transition-colors">
                    <td className="py-3 px-3 font-mono text-xs font-semibold text-blue-400">
                      {p.paymentId || p.paymentReference}
                    </td>
                    <td className="py-3 px-3 font-mono text-xs text-slate-400">{p.orderId || 'N/A'}</td>
                    <td className="py-3 px-3 font-medium text-slate-200">
                      {p.customerName || 'N/A'}
                      <span className="block text-[11px] text-slate-400">{p.customerEmail}</span>
                    </td>
                    <td className="py-3 px-3 font-bold text-slate-100">
                      {formatCurrency(p.amount, p.currency)}
                    </td>
                    <td className="py-3 px-3">
                      <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${getStatusBadgeClass(p.status)}`}>
                        {p.status}
                      </span>
                    </td>
                    <td className="py-3 px-3 text-xs text-slate-400">{formatDate(p.createdAt)}</td>
                    <td className="py-3 px-3 text-right">
                      <Link
                        to={`/payments/${p.paymentId || p.paymentReference}`}
                        className="p-1.5 inline-flex items-center text-slate-400 hover:text-blue-400 hover:bg-blue-500/10 rounded-lg transition-colors"
                        title="View Details"
                      >
                        <Eye className="w-4 h-4" />
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Dashboard;
