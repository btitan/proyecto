import React, { useState } from 'react';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      });

      const data = await res.json().catch(() => ({}));

      if (!res.ok) throw new Error(data.error || 'Error al iniciar sesión');

      // Guardar los datos del usuario en localStorage
      localStorage.setItem('auth', JSON.stringify(data));

      // Redirigir según el rol
      if (data.rol === 'ADMIN') window.location.assign('/admin');
      else window.location.assign('/app');

    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 400, margin: 'auto', textAlign: 'center', paddingTop: 60 }}>
      <h1>Bienestar — Iniciar sesión</h1>
      <form onSubmit={handleLogin} style={{ display: 'grid', gap: 10 }}>
        <label>Email</label>
        <input
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <label>Contraseña</label>
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Entrando...' : 'Entrar'}
        </button>
      </form>

      {error && <p style={{ color: 'crimson' }}>{error}</p>}

      <hr />
      <button onClick={() => window.location.assign('/register')}>
        Crear usuario
      </button>
    </div>
  );
}
