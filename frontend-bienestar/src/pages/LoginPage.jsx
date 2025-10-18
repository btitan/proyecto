import { useState } from 'react'

export default function LoginPage() {
  const [showForm, setShowForm] = useState(true)  // login visible al entrar
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const goToRegister = () => { window.location.href = '/register' }

  const doLogin = async (e) => {
    e.preventDefault()
    setError(null); setLoading(true)
    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type':'application/json' },
        body: JSON.stringify({ email, password })
      })
      const ct = res.headers.get('content-type') || ''
      const data = ct.includes('application/json') ? await res.json() : await res.text()
      if (!res.ok) throw new Error(typeof data==='string' ? data : (data.error || `HTTP ${res.status}`))

      // Guarda sesión simple y redirige al "app"
      localStorage.setItem('auth', JSON.stringify(data))
      window.location.href = '/app'
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{ maxWidth: 420, margin: '40px auto', fontFamily: 'sans-serif' }}>
      <h1 style={{ marginBottom: 16 }}>Sistema Bienestar</h1>

      {/* Botonera superior */}
      <div style={{ display:'flex', gap: 8, marginBottom: 16 }}>
        <button onClick={() => setShowForm(true)}>Iniciar sesión</button>
        <button onClick={goToRegister}>Crear usuario</button>
      </div>

      {/* Login form (visible por defecto) */}
      {showForm && (
        <div style={{ border:'1px solid #ddd', borderRadius:8, padding:16 }}>
          <h2>Iniciar sesión</h2>
          <form onSubmit={doLogin}>
            <div style={{ marginBottom: 8 }}>
              <label>Email</label><br/>
              <input type="email" value={email} onChange={e=>setEmail(e.target.value)} required style={{ width:'100%' }}/>
            </div>
            <div style={{ marginBottom: 8 }}>
              <label>Contraseña</label><br/>
              <input type="password" value={password} onChange={e=>setPassword(e.target.value)} required style={{ width:'100%' }}/>
            </div>
            {error && <p style={{ color:'crimson' }}>{error}</p>}
            <button type="submit" disabled={loading}>{loading ? 'Ingresando...' : 'Entrar'}</button>
          </form>
        </div>
      )}
    </div>
  )
}
