import api from './api';

export const authService = {
  login: async (email, password) => {
    const response = await api.post('/api/auth/login', { email, password });
    return response.data;
  },

  register: async (merchantData) => {
    const response = await api.post('/api/merchants', merchantData);
    return response.data;
  },

  getMerchantById: async (id) => {
    const response = await api.get(`/api/merchants/${id}`);
    return response.data;
  },

  getMerchantByEmail: async (email) => {
    const response = await api.get(`/api/merchants/email/${email}`);
    return response.data;
  },

  updateMerchant: async (id, merchantData) => {
    const response = await api.put(`/api/merchants/${id}`, merchantData);
    return response.data;
  },

  activateMerchant: async (id) => {
    const response = await api.put(`/api/merchants/${id}/activate`);
    return response.data;
  },

  deactivateMerchant: async (id) => {
    const response = await api.put(`/api/merchants/${id}/deactivate`);
    return response.data;
  },
};

export default authService;
