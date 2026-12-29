import axios from 'axios';

// All frontend API requests go through the Spring Cloud API Gateway (http://localhost:8080/api)
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  },
  timeout: 15000
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('bc_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    if (error.response?.status === 401 && !originalRequest._retry) {
      const refreshToken = localStorage.getItem('bc_refresh_token');
      if (refreshToken && !originalRequest.url?.includes('/auth/')) {
        originalRequest._retry = true;
        try {
          const { data } = await axios.post(`${API_BASE_URL}/auth/refresh`, { refreshToken });
          localStorage.setItem('bc_access_token', data.accessToken);
          localStorage.setItem('bc_refresh_token', data.refreshToken);
          localStorage.setItem('bc_user', JSON.stringify(data.user));
          originalRequest.headers.Authorization = `Bearer ${data.accessToken}`;
          return api(originalRequest);
        } catch {
          localStorage.removeItem('bc_access_token');
          localStorage.removeItem('bc_refresh_token');
          localStorage.removeItem('bc_user');
        }
      }
    }
    return Promise.reject(error);
  }
);

export const extractErrorMessage = (err, fallback = 'Something went wrong. Please try again.') => {
  return err?.response?.data?.message || err?.response?.data?.error || err?.message || fallback;
};

export const formatCurrency = (val) => {
  const num = Number(val || 0);
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(num);
};

export const formatDuration = (mins) => {
  if (!mins) return '—';
  const h = Math.floor(mins / 60);
  const m = mins % 60;
  return m > 0 ? `${h}h ${m}m` : `${h}h`;
};

export const formatBusType = (type) => {
  const map = {
    VOLVO_MULTI_AXLE: 'Volvo Multi-Axle A/C',
    AC_SLEEPER: 'A/C Sleeper (2+1)',
    AC_SEATER: 'A/C Seater (2+2)',
    NON_AC_SLEEPER: 'Non-A/C Sleeper',
    NON_AC_SEATER: 'Non-A/C Seater'
  };
  return map[type] || type;
};

export default api;
