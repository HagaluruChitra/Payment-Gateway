import api from './api';

export const transactionService = {
  createTransaction: async (transactionData) => {
    const response = await api.post('/api/transactions', transactionData);
    return response.data;
  },

  getTransactionById: async (id) => {
    const response = await api.get(`/api/transactions/${id}`);
    return response.data;
  },

  getTransactionByReference: async (reference) => {
    const response = await api.get(`/api/transactions/reference/${reference}`);
    return response.data;
  },

  getAllTransactions: async () => {
    const response = await api.get('/api/transactions');
    return response.data;
  },

  getTransactionsByPayment: async (paymentId) => {
    const response = await api.get(`/api/transactions/payment/${paymentId}`);
    return response.data;
  },

  getTransactionsByPaymentAndStatus: async (paymentId, status) => {
    const response = await api.get(`/api/transactions/payment/${paymentId}/status`, {
      params: { status }
    });
    return response.data;
  },

  updateTransactionStatus: async (transactionReference, status, gatewayResponse) => {
    const response = await api.put(`/api/transactions/reference/${transactionReference}/status`, null, {
      params: { status, gatewayResponse }
    });
    return response.data;
  },
};

export default transactionService;
