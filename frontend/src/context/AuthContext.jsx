import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('bc_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [unreadCount, setUnreadCount] = useState(0);

  const persistAuth = (authResponse) => {
    localStorage.setItem('bc_access_token', authResponse.accessToken);
    localStorage.setItem('bc_refresh_token', authResponse.refreshToken);
    localStorage.setItem('bc_user', JSON.stringify(authResponse.user));
    setUser(authResponse.user);
  };

  const login = async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    persistAuth(data);
    return data.user;
  };

  const register = async (payload) => {
    const { data } = await api.post('/auth/register', payload);
    persistAuth(data);
    return data.user;
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('bc_refresh_token');
    try {
      if (refreshToken) {
        await api.post('/auth/logout', { refreshToken });
      }
    } catch {
      // Ignore logout network issues
    } finally {
      localStorage.removeItem('bc_access_token');
      localStorage.removeItem('bc_refresh_token');
      localStorage.removeItem('bc_user');
      setUser(null);
      setUnreadCount(0);
    }
  };

  const refreshUnread = useCallback(async () => {
    if (!localStorage.getItem('bc_access_token')) return;
    try {
      const { data } = await api.get('/notifications/my/unread-count');
      setUnreadCount(data.unreadCount || 0);
    } catch {
      // notification service may be starting
    }
  }, []);

  useEffect(() => {
    if (user) {
      refreshUnread();
      const timer = setInterval(refreshUnread, 20000);
      return () => clearInterval(timer);
    }
  }, [user, refreshUnread]);

  return (
    <AuthContext.Provider value={{ user, login, register, logout, unreadCount, refreshUnread }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
