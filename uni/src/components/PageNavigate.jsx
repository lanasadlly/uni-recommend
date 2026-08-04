import { Link } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function PageNavigate({ isSidebarOpen, toggleSidebar }) {
  const { user, logout } = useAuth();

  return (
    <div className={isSidebarOpen ? "nav" : "nav nav-closed"}>
      <div className="header">
        {isSidebarOpen && <h5>uni-recommend</h5>}
        <button className="close-button" onClick={toggleSidebar}>
          {isSidebarOpen ? '<<' : '>>'}
        </button>
      </div>
      <nav className={isSidebarOpen ? "navbar" : "navbar navbar-closed"}>
        <Link to="/" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Основная</Link>

        {user ? (
          <>
            <Link to="/profile" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Профиль</Link>
            <Link to="/priorities" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Приоритеты</Link>
            <Link to="/catalog" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Каталог</Link>
            {user.role === 'ADMIN' && (
              <Link to="/admin" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Управление</Link>
            )}
            <button className={isSidebarOpen ? "nav-button" : "nav-button-closed"} onClick={logout}>
              Выйти
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Вход</Link>
            <Link to="/register" className={isSidebarOpen ? "nav-button" : "nav-button-closed"}>Регистрация</Link>
          </>
        )}
      </nav>
    </div>
  );
}
