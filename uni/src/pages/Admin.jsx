import { useState } from 'react';
import { useAuth } from '../AuthContext';

export default function Admin() {
  const { authFetch } = useAuth();
  const [login, setLogin] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();

    const response = await authFetch(`/auth/change-role/${login}`, {
      method: 'PUT',
      body: login,
    });

    if (response.status === 204) {
      setLogin('');
      alert('Пользователь назначен админом');
    } else {
      alert('Пользователь НЕ назначен админом');
    }
  };

  return (
    <div>
      <h1>Управление</h1>
      <div className="auth-container">
        <p>Введите логин пользователя для назначения администратором</p>
        <form onSubmit={handleSubmit} className="auth-form">
          <input
            value={login}
            onChange={(e) => setLogin(e.target.value)}
            placeholder="Логин пользователя"
            required
            className="auth-input"
          />
          <button
            type="submit"
            className="save-button"
          >
            Назначить
          </button>
        </form>
      </div>
    </div>
  );
}
