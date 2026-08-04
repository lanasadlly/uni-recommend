import { useState } from 'react';
import { useAuth } from '../AuthContext';

export default function Login() {
  const { login } = useAuth();
  const [credentials, setCredentials] = useState({
    login: '',
    password: ''
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      await login(credentials);
      alert('Вход выполнен');
    } catch (err) {
      alert('Вход НЕ выполнен');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div>
      <h1>Вход</h1>
      <div className="auth-container">
        <p>Введите данные для входа в профиль</p>
        <form onSubmit={handleSubmit} className="auth-form">
          <input
            type="text"
            placeholder="Логин"
            value={credentials.login}
            onChange={(e) => setCredentials({...credentials, login: e.target.value})}
            required
            className="auth-input"
          />
          <input
            type="password"
            placeholder="Пароль"
            value={credentials.password}
            onChange={(e) => setCredentials({...credentials, password: e.target.value})}
            required
            className="auth-input"
          />
          <button
            type="submit"
            disabled={isLoading}
            className="auth-button"
          >
            {isLoading ? 'Вход...' : 'Войти'}
          </button>
        </form>
      </div>
    </div>
  );
}
