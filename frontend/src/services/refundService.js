import api from './api';

export const refundService = {
  createRefund: async (refundData) => {
    const response = await api.post('/api/refunds', refundData);
    return response.data;
  },

  getRefundById: async (id) => {
    const response = await api.get(`/api/refunds/${id}`);
    return response.data;
  },

  getRefundByReference: async (reference) => {
    const response = await api.get(`/api/refunds/reference/${reference}`);
    return response.data;
  },

  getAllRefunds: async () => {
    const response = await api.get('/api/refunds');
    return response.data;
  },

  getRefundsByPayment: async (paymentId) => {
    const response = await api.get(`/api/refunds/payment/${paymentId}`);
    return response.data;
  },

  getRefundsByPaymentAndStatus: async (paymentId, status) => {
    const response = await api.get(`/api/refunds/payment/${paymentId}/status`, {
      params: { status }
    });
    return response.data;
  },

  updateRefundStatus: async (refundReference, status) => {
    const response = await api.put(`/api/refunds/reference/${refundReference}/status`, null, {
      params: { status }
    });
    return response.data;
  },
};

export default refundService;
