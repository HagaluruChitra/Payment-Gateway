import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/layout/ProtectedRoute';
import MainLayout from './components/layout/MainLayout';

import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import Dashboard from './pages/dashboard/Dashboard';
import PaymentList from './pages/payments/PaymentList';
import CreatePayment from './pages/payments/CreatePayment';
import PaymentDetails from './pages/payments/PaymentDetails';
import TransactionList from './pages/transactions/TransactionList';
import RefundList from './pages/refunds/RefundList';
import ApiKeyManager from './pages/apikey/ApiKeyManager';
import Profile from './pages/profile/Profile';
import NotFound from './pages/NotFound';

export const App = () => {
  return (
    <AuthProvider>
      <Router>
        {/* Global Toast Configuration */}
        <Toaster
          position="top-right"
          toastOptions={{
            duration: 4000,
            style: {
              background: '#0f172a',
              color: '#f8fafc',
              border: '1px solid rgba(255, 255, 255, 0.1)',
              borderRadius: '0.75rem',
              boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.5)',
              fontSize: '0.875rem',
            },
            success: {
              iconTheme: {
                primary: '#10B981',
                secondary: '#0f172a',
              },
            },
            error: {
              iconTheme: {
                primary: '#EF4444',
                secondary: '#0f172a',
              },
            },
          }}
        />

        <Routes>
          {/* Public Auth Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Protected Dashboard Routes */}
          <Route element={<ProtectedRoute />}>
            <Route element={<MainLayout />}>
              <Route path="/" element={<Dashboard />} />
              <Route path="/payments" element={<PaymentList />} />
              <Route path="/payments/create" element={<CreatePayment />} />
              <Route path="/payments/:reference" element={<PaymentDetails />} />
              <Route path="/transactions" element={<TransactionList />} />
              <Route path="/refunds" element={<RefundList />} />
              <Route path="/apikeys" element={<ApiKeyManager />} />
              <Route path="/profile" element={<Profile />} />
            </Route>
          </Route>

          {/* Catch-all 404 Route */}
          <Route path="/404" element={<NotFound />} />
          <Route path="*" element={<Navigate to="/404" replace />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
};

export default App;
