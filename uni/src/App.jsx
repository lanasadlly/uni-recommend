import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useState, useEffect, createContext } from 'react';
import { AuthContext } from './AuthContext';
import coverImage from './images/cover.jpg';
import Home from './pages/Home';
import Profile from './pages/Profile';
import CreateUniversity from './pages/CreateUniversity';
import UpdateUniversity from './pages/UpdateUniversity';
import ViewUniversity from './pages/ViewUniversity';
import Priorities from './pages/Priorities';
import Catalog from './pages/Catalog';
import Admin from './pages/Admin';
import PageNavigate from './components/PageNavigate';
import Login from './pages/Login';
import Register from './pages/Register';
import "./styles/style.css";

const API_BASE_URL = 'http://localhost:8080';

export default function App() {
  const [isSidebarOpen, setIsSidebarOpen] = useState(true);
  const [user, setUser] = useState(null);

  useEffect(() => {
    const savedUser = localStorage.getItem('user');
    if (savedUser) {
      try {
        setUser(JSON.parse(savedUser));
      } catch {
        localStorage.removeItem('user');
      }
    }
  }, []);

  const authFetch = async (url, options = {}) => {
    const currentUser = JSON.parse(localStorage.getItem('user'));
    if (!currentUser?.token) {
      throw new Error('Требуется авторизация');
    }

    const headers = {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${currentUser.token}`,
      ...options.headers
    };

    const response = await fetch(`${API_BASE_URL}${url}`, {
      ...options,
      headers
    });

    if (response.status === 401) {
      logout();
      throw new Error('Сессия истекла');
    }

    return response;
  };

  const login = async (credentials) => {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials)
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || 'Ошибка входа');
    }

    const userData = await response.json();
    const completeUser = {
      ...userData,
      token: userData.token,
      role: userData.role
    };

    localStorage.setItem('user', JSON.stringify(completeUser));
    setUser(completeUser);
    return completeUser;
  };

  const logout = () => {
    localStorage.removeItem('user');
    setUser(null);
    window.location.href = '/login';
  };

  const ProtectedRoute = ({ children, roles }) => {
    if (!user) return <Navigate to="/login" replace />;
    if (roles && !roles.includes(user.role)) return <Navigate to="/" replace />;
    return children;
  };

  return (
    <AuthContext.Provider value={{ user, login, logout, authFetch }}>
      <BrowserRouter>
        <div className="app-container">
          <PageNavigate
            isSidebarOpen={isSidebarOpen}
            toggleSidebar={() => setIsSidebarOpen(!isSidebarOpen)}
          />
          <main className="content-area" style={{ '--sidebar-width': isSidebarOpen ? '170px' : '30px' }}>
            <div className="header-image">
              <img src={coverImage} className="header-img" alt="Header" />
            </div>
            <div className="centered-page">
              <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />
                <Route path="/catalog" element={<Catalog />} />
                <Route path="/testnew" element={<CreateUniversity />} />
                <Route path="/testupd" element={<UpdateUniversity />} />
                <Route path="/testview" element={<ViewUniversity />} />
                <Route path="/profile" element={<ProtectedRoute roles={['ORD', 'ADMIN']}><Profile /></ProtectedRoute>} />
                <Route path="/priorities" element={<ProtectedRoute roles={['ORD', 'ADMIN']}><Priorities /></ProtectedRoute>} />
                <Route path="/admin" element={<ProtectedRoute roles={['ADMIN']}><Admin /></ProtectedRoute>} />
              </Routes>
            </div>
          </main>
        </div>
      </BrowserRouter>
    </AuthContext.Provider>
  );
}
