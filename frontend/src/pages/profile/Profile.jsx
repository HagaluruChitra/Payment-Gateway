import React, { useEffect, useState } from 'react';
import { User, Building2, Mail, Phone, ShieldCheck, CheckCircle2, AlertOctagon, RefreshCw } from 'lucide-react';
import authService from '../../services/authService';
import useAuth from '../../hooks/useAuth';
import { formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const Profile = () => {
  const { merchant, setMerchant } = useAuth();
  const [profileData, setProfileData] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchProfile = async () => {
    if (!merchant?.id) return;
    setLoading(true);
    try {
      const data = await authService.getMerchantById(merchant.id);
      setProfileData(data);
    } catch {
      toast.error('Failed to load merchant profile');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProfile();
  }, [merchant?.id]);

  const handleToggleStatus = async (action) => {
    if (!merchant?.id) return;
    try {
      let updated;
      if (action === 'activate') {
        updated = await authService.activateMerchant(merchant.id);
        toast.success('Merchant account activated');
      } else {
        updated = await authService.deactivateMerchant(merchant.id);
        toast.success('Merchant account deactivated');
      }
      setProfileData(updated);
      setMerchant(prev => ({ ...prev, status: updated.status }));
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to update merchant status');
    }
  };

  if (loading) {
    return <div className="py-24 text-center text-slate-400 text-sm">Loading profile information...</div>;
  }

  const data = profileData || merchant;

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      {/* Header */}
      <div>
        <h2 className="text-2xl font-extrabold text-slate-100 flex items-center space-x-3">
          <User className="w-7 h-7 text-blue-500" />
          <span>Merchant Profile</span>
        </h2>
        <p className="text-sm text-slate-400">Account overview and merchant status settings.</p>
      </div>

      {/* Main Profile Card */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl p-8 shadow-2xl space-y-8">
        {/* Avatar & Business Header */}
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 border-b border-slate-800 pb-6">
          <div className="flex items-center space-x-4">
            <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-blue-600 to-indigo-600 flex items-center justify-center text-white font-extrabold text-2xl shadow-xl">
              {data?.businessName ? data.businessName.charAt(0).toUpperCase() : 'M'}
            </div>
            <div>
              <h3 className="text-xl font-bold text-slate-100">{data?.businessName || 'Merchant'}</h3>
              <p className="text-xs text-slate-400">Merchant Account ID #{data?.id}</p>
            </div>
          </div>

          <span className={`px-3.5 py-1 rounded-full text-xs font-bold uppercase border ${getStatusBadgeClass(data?.status)}`}>
            {data?.status || 'ACTIVE'}
          </span>
        </div>

        {/* Info Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div className="p-5 rounded-2xl bg-slate-950/60 border border-slate-800 space-y-2">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400 block mb-1">Business Details</span>
            <div className="flex items-center space-x-3 text-slate-200 text-sm">
              <Building2 className="w-4 h-4 text-blue-400" />
              <span>{data?.businessName || 'N/A'}</span>
            </div>
            <div className="flex items-center space-x-3 text-slate-300 text-xs">
              <Mail className="w-4 h-4 text-blue-400" />
              <span>{data?.email || 'N/A'}</span>
            </div>
            <div className="flex items-center space-x-3 text-slate-300 text-xs">
              <Phone className="w-4 h-4 text-blue-400" />
              <span>{data?.phone || 'N/A'}</span>
            </div>
          </div>

          <div className="p-5 rounded-2xl bg-slate-950/60 border border-slate-800 space-y-2">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400 block mb-1">Security & System</span>
            <div className="flex items-center space-x-3 text-slate-200 text-xs">
              <ShieldCheck className="w-4 h-4 text-emerald-400" />
              <span>JWT Stateless Security Enabled</span>
            </div>
            <div className="flex items-center space-x-3 text-slate-300 text-xs">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              <span>BCrypt Password Encryption Active</span>
            </div>
            <div className="text-xs text-slate-400 pt-2 border-t border-slate-800">
              Registered Date: {formatDate(data?.createdAt)}
            </div>
          </div>
        </div>

        {/* Status Control Actions */}
        <div className="p-5 rounded-2xl bg-slate-950 border border-slate-800 space-y-3">
          <h4 className="text-xs font-bold uppercase text-slate-400 tracking-wider">Account Controls</h4>
          <div className="flex items-center space-x-3">
            {data?.status === 'INACTIVE' ? (
              <button
                onClick={() => handleToggleStatus('activate')}
                className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white font-semibold text-xs rounded-xl transition-all cursor-pointer"
              >
                Activate Account
              </button>
            ) : (
              <button
                onClick={() => handleToggleStatus('deactivate')}
                className="px-4 py-2 bg-amber-600/20 hover:bg-amber-600/30 text-amber-400 font-semibold text-xs rounded-xl border border-amber-500/20 transition-all cursor-pointer"
              >
                Deactivate Account
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
