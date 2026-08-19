import React, { createContext, useState, useEffect } from 'react';
import authService from '../services/authService';

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(localStorage.getItem('token') || null);
  const [merchant, setMerchant] = useState(() => {
    const saved = localStorage.getItem('merchant');
    return saved ? JSON.parse(saved) : null;
  });
  const [activeApiKey, setActiveApiKey] = useState(localStorage.getItem('activeApiKey') || null);
  const [loading, setLoading] = useState(false);

  const login = async (email, password) => {
    setLoading(true);
    try {
      const data = await authService.login(email, password);
      // Expected LoginResponse: { token, merchantId, email, businessName, status, ... }
      const tokenValue = data.token;
      const merchantObj = {
        id: data.merchantId || data.id,
        email: data.email,
        businessName: data.businessName,
        status: data.status,
      };

      setToken(tokenValue);
      setMerchant(merchantObj);

      localStorage.setItem('token', tokenValue);
      localStorage.setItem('merchant', JSON.stringify(merchantObj));
      return { success: true, data };
    } catch (error) {
      const message = error.response?.data?.message || 'Login failed. Please check your credentials.';
      return { success: false, message };
    } finally {
      setLoading(false);
    }
  };

  const register = async (merchantData) => {
    setLoading(true);
    try {
      const data = await authService.register(merchantData);
      return { success: true, data };
    } catch (error) {
      const message = error.response?.data?.message || 'Registration failed. Email or Business Name may already exist.';
      return { success: false, message };
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    setToken(null);
    setMerchant(null);
    setActiveApiKey(null);
    localStorage.removeItem('token');
    localStorage.removeItem('merchant');
    localStorage.removeItem('activeApiKey');
  };

  const saveActiveApiKey = (key) => {
    setActiveApiKey(key);
    if (key) {
      localStorage.setItem('activeApiKey', key);
    } else {
      localStorage.removeItem('activeApiKey');
    }
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        merchant,
        activeApiKey,
        loading,
        isAuthenticated: !!token,
        login,
        register,
        logout,
        saveActiveApiKey,
        setMerchant,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};
