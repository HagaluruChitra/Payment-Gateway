import api from './api';

export const paymentService = {
  createPayment: async (secretKey, idempotencyKey, paymentData) => {
    const headers = {
      'X-API-KEY': secretKey,
    };
    if (idempotencyKey) {
      headers['Idempotency-Key'] = idempotencyKey;
    }

    const response = await api.post('/api/payments', paymentData, { headers });
    return response.data;
  },

  getAllPayments: async () => {
    const response = await api.get('/api/payments');
    return response.data;
  },

  getPaymentById: async (id) => {
    const response = await api.get(`/api/payments/id/${id}`);
    return response.data;
  },

  getPaymentByReference: async (reference) => {
    const response = await api.get(`/api/payments/reference/${reference}`);
    return response.data;
  },

  getPaymentByOrderId: async (orderId) => {
    const response = await api.get(`/api/payments/order/${orderId}`);
    return response.data;
  },

  getPaymentsByMerchant: async (merchantId) => {
    const response = await api.get(`/api/payments/merchant/${merchantId}`);
    return response.data;
  },

  getPaymentsByMerchantAndStatus: async (merchantId, status) => {
    const response = await api.get(`/api/payments/merchant/${merchantId}/status`, {
      params: { status }
    });
    return response.data;
  },

  updatePaymentStatus: async (paymentReference, status) => {
    const response = await api.put(`/api/payments/reference/${paymentReference}/status`, null, {
      params: { status }
    });
    return response.data;
  },

  cancelPayment: async (paymentReference) => {
    const response = await api.put(`/api/payments/reference/${paymentReference}/cancel`);
    return response.data;
  },
};

export default paymentService;
