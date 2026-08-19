export const formatCurrency = (amount, currency = 'INR') => {
  if (amount === undefined || amount === null) return '₹0.00';
  const num = typeof amount === 'string' ? parseFloat(amount) : amount;
  
  try {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: currency || 'INR',
      maximumFractionDigits: 2,
    }).format(num);
  } catch {
    return `${currency} ${num.toFixed(2)}`;
  }
};

export const formatDate = (timestamp) => {
  if (!timestamp) return 'N/A';
  const date = new Date(timestamp);
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
  }).format(date);
};

export const formatRelativeTime = (timestamp) => {
  if (!timestamp) return 'N/A';
  const date = new Date(timestamp);
  const now = new Date();
  const diffInSeconds = Math.floor((now - date) / 1000);

  if (diffInSeconds < 60) return 'Just now';
  if (diffInSeconds < 3600) return `${Math.floor(diffInSeconds / 60)}m ago`;
  if (diffInSeconds < 86400) return `${Math.floor(diffInSeconds / 3600)}h ago`;
  return `${Math.floor(diffInSeconds / 86400)}d ago`;
};

export const truncateString = (str, length = 16) => {
  if (!str) return '';
  if (str.length <= length) return str;
  return `${str.substring(0, length)}...`;
};

export const getStatusBadgeClass = (status) => {
  if (!status) return 'bg-slate-800 text-slate-400 border-slate-700';
  
  const upperStatus = status.toUpperCase();
  switch (upperStatus) {
    case 'SUCCESS':
    case 'COMPLETED':
    case 'ACTIVE':
    case 'PROCESSED':
      return 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20';
    case 'CREATED':
    case 'PENDING':
    case 'PROCESSING':
    case 'INITIATED':
      return 'bg-amber-500/10 text-amber-400 border-amber-500/20';
    case 'CANCELLED':
    case 'FAILED':
    case 'REVOKED':
    case 'INACTIVE':
    case 'REJECTED':
      return 'bg-rose-500/10 text-rose-400 border-rose-500/20';
    case 'REFUNDED':
    case 'PARTIALLY_REFUNDED':
      return 'bg-blue-500/10 text-blue-400 border-blue-500/20';
    default:
      return 'bg-slate-800 text-slate-300 border-slate-700';
  }
};
