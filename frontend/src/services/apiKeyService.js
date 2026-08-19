import api from './api';

export const apiKeyService = {
  generateApiKey: async (merchantId, keyType = 'LIVE') => {
    const response = await api.post(`/api/apikeys/merchant/${merchantId}`, { keyType });
    return response.data;
  },

  getApiKeyById: async (id) => {
    const response = await api.get(`/api/apikeys/${id}`);
    return response.data;
  },

  getAllApiKeys: async () => {
    const response = await api.get('/api/apikeys');
    return response.data;
  },

  getApiKeysByMerchant: async (merchantId) => {
    const response = await api.get(`/api/apikeys/merchant/${merchantId}`);
    return response.data;
  },

  rotateApiKey: async (id) => {
    const response = await api.put(`/api/apikeys/${id}/rotate`);
    return response.data;
  },

  activateApiKey: async (id) => {
    const response = await api.put(`/api/apikeys/${id}/activate`);
    return response.data;
  },

  revokeApiKey: async (id) => {
    const response = await api.put(`/api/apikeys/${id}/revoke`);
    return response.data;
  },

  validateSecretKey: async (secretKey) => {
    const response = await api.get('/api/apikeys/validate', {
      params: { secretKey }
    });
    return response.data;
  },
};

export default apiKeyService;
