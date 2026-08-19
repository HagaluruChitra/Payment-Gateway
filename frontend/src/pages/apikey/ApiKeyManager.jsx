import React, { useEffect, useState } from 'react';
import { KeyRound, PlusCircle, Copy, Check, RotateCw, Trash2, ShieldCheck, AlertTriangle } from 'lucide-react';
import apiKeyService from '../../services/apiKeyService';
import useAuth from '../../hooks/useAuth';
import { formatDate, getStatusBadgeClass } from '../../utils/formatters';
import toast from 'react-hot-toast';

export const ApiKeyManager = () => {
  const { merchant, saveActiveApiKey } = useAuth();
  const [apiKeys, setApiKeys] = useState([]);
  const [loading, setLoading] = useState(true);
  const [keyType, setKeyType] = useState('LIVE');
  const [newlyCreatedKey, setNewlyCreatedKey] = useState(null);
  const [copiedId, setCopiedId] = useState(null);

  const fetchApiKeys = async () => {
    if (!merchant?.id) return;
    setLoading(true);
    try {
      const data = await apiKeyService.getApiKeysByMerchant(merchant.id);
      setApiKeys(Array.isArray(data) ? data : []);
    } catch {
      toast.error('Failed to load API keys');
      setApiKeys([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApiKeys();
  }, [merchant?.id]);

  const handleGenerateKey = async () => {
    if (!merchant?.id) {
      toast.error('Merchant ID missing. Please re-login.');
      return;
    }

    try {
      const result = await apiKeyService.generateApiKey(merchant.id, keyType);
      setNewlyCreatedKey(result);
      if (result.secretKey) {
        saveActiveApiKey(result.secretKey);
      }
      toast.success('New API Key generated successfully!');
      fetchApiKeys();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to generate API Key');
    }
  };

  const handleRotateKey = async (id) => {
    if (!window.confirm('Are you sure you want to rotate this API Key? The old key will be invalidated.')) return;
    try {
      const rotated = await apiKeyService.rotateApiKey(id);
      setNewlyCreatedKey(rotated);
      toast.success('API Key rotated successfully');
      fetchApiKeys();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to rotate API Key');
    }
  };

  const handleRevokeKey = async (id) => {
    if (!window.confirm('Are you sure you want to revoke this API Key? It will no longer process payments.')) return;
    try {
      await apiKeyService.revokeApiKey(id);
      toast.success('API Key revoked');
      fetchApiKeys();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to revoke API Key');
    }
  };

  const copyToClipboard = (text, id) => {
    navigator.clipboard.writeText(text);
    setCopiedId(id);
    toast.success('Secret key copied to clipboard');
    setTimeout(() => setCopiedId(null), 2000);
  };

  return (
    <div className="max-w-5xl mx-auto space-y-8">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-extrabold text-slate-100 flex items-center space-x-3">
            <KeyRound className="w-7 h-7 text-blue-500" />
            <span>API Key Management</span>
          </h2>
          <p className="text-sm text-slate-400">Generate, rotate, and manage your merchant secret API keys.</p>
        </div>

        {/* Generate Controls */}
        <div className="flex items-center space-x-3 w-full sm:w-auto">
          <select
            value={keyType}
            onChange={(e) => setKeyType(e.target.value)}
            className="px-3.5 py-2.5 bg-slate-900 border border-slate-800 rounded-xl text-slate-200 text-sm focus:outline-none focus:border-blue-500 cursor-pointer"
          >
            <option value="LIVE">LIVE KEY</option>
            <option value="TEST">TEST KEY</option>
          </select>

          <button
            onClick={handleGenerateKey}
            className="px-4 py-2.5 rounded-xl bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white font-semibold text-sm shadow-lg shadow-blue-600/20 flex items-center space-x-2 cursor-pointer"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Generate Key</span>
          </button>
        </div>
      </div>

      {/* Newly Created Secret Key Banner */}
      {newlyCreatedKey && newlyCreatedKey.secretKey && (
        <div className="p-6 rounded-3xl bg-amber-500/10 border border-amber-500/30 shadow-2xl space-y-4">
          <div className="flex items-center space-x-3">
            <AlertTriangle className="w-6 h-6 text-amber-400" />
            <div>
              <h3 className="text-base font-bold text-amber-300">Save Your Secret Key</h3>
              <p className="text-xs text-amber-400/80">Make sure to copy your secret key now. You will pass this in the X-API-KEY header.</p>
            </div>
          </div>

          <div className="p-3.5 rounded-xl bg-slate-950 border border-slate-800 flex items-center justify-between font-mono text-sm text-blue-400">
            <span className="truncate mr-4">{newlyCreatedKey.secretKey}</span>
            <button
              onClick={() => copyToClipboard(newlyCreatedKey.secretKey, 'NEW')}
              className="p-1.5 rounded-lg bg-slate-900 text-slate-300 hover:text-white flex items-center space-x-1.5 text-xs"
            >
              {copiedId === 'NEW' ? <Check className="w-4 h-4 text-emerald-400" /> : <Copy className="w-4 h-4" />}
              <span>Copy</span>
            </button>
          </div>
        </div>
      )}

      {/* API Keys Table */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl shadow-xl overflow-hidden">
        {loading ? (
          <div className="py-16 text-center text-slate-500 text-sm">Loading API keys...</div>
        ) : apiKeys.length === 0 ? (
          <div className="py-16 text-center space-y-3">
            <KeyRound className="w-12 h-12 text-slate-600 mx-auto" />
            <p className="text-slate-400 text-sm">No API keys generated yet. Click 'Generate Key' above.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-sm">
              <thead>
                <tr className="border-b border-slate-800 bg-slate-950/50 text-xs font-semibold uppercase tracking-wider text-slate-400">
                  <th className="py-3.5 px-4">Key ID</th>
                  <th className="py-3.5 px-4">Prefix</th>
                  <th className="py-3.5 px-4">Secret Key</th>
                  <th className="py-3.5 px-4">Status</th>
                  <th className="py-3.5 px-4">Created Date</th>
                  <th className="py-3.5 px-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {apiKeys.map((k) => (
                  <tr key={k.id} className="hover:bg-slate-800/40">
                    <td className="py-3.5 px-4 font-mono text-xs text-slate-400">#{k.id}</td>
                    <td className="py-3.5 px-4 font-mono text-xs font-bold text-slate-200">{k.keyPrefix || 'sk_live_'}</td>
                    <td className="py-3.5 px-4 font-mono text-xs text-slate-400">
                      {k.secretKey ? (
                        <div className="flex items-center space-x-2">
                          <span className="text-blue-400">{k.secretKey}</span>
                          <button onClick={() => copyToClipboard(k.secretKey, k.id)} className="text-slate-400 hover:text-white">
                            {copiedId === k.id ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                          </button>
                        </div>
                      ) : (
                        '••••••••••••••••••••••••'
                      )}
                    </td>
                    <td className="py-3.5 px-4">
                      <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${getStatusBadgeClass(k.status)}`}>
                        {k.status}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-xs text-slate-400">{formatDate(k.createdAt)}</td>
                    <td className="py-3.5 px-4 text-right space-x-2">
                      {k.status === 'ACTIVE' && (
                        <>
                          <button
                            onClick={() => handleRotateKey(k.id)}
                            className="p-2 inline-flex items-center text-slate-400 hover:text-amber-400 hover:bg-amber-500/10 rounded-xl transition-colors cursor-pointer"
                            title="Rotate Key"
                          >
                            <RotateCw className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => handleRevokeKey(k.id)}
                            className="p-2 inline-flex items-center text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 rounded-xl transition-colors cursor-pointer"
                            title="Revoke Key"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </>
                      )}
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

export default ApiKeyManager;
