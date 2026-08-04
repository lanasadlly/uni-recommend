import { useState } from 'react';

const API_BASE_URL = 'http://localhost:8080';

export default function Register() {
  const [credentials, setCredentials] = useState({
    login: '',
    password: ''
  });
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsLoading(true);

    try {
      const response = await fetch(`${API_BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(credentials)
      });

      if (response.ok || response.status === 204) {
        alert('Регистрация выполнена');
        setCredentials({ login: '', password: '' });
      } else {
        alert('Регистрация НЕ выполнена');
      }
    } catch (err) {
      alert('Регистрация НЕ выполнена');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div>
      <h1>Регистрация</h1>
      <div className="auth-container">
        <p>Введите данные для регистрации</p>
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
            {isLoading ? 'Регистрация...' : 'Зарегистрироваться'}
          </button>
        </form>
      </div>
    </div>
  );
}
