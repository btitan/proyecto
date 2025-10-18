import { useState } from 'react'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)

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
      if (!res.ok) throw new Error(typeof data==='string' ? data : (data.error || 'Login failed'))
      // Guardar token y usuario, si quieres:
      localStorage.setItem('auth', JSON.stringify(data))

      // Informar al padre y cerrar:
      window.opener?.postMessage({ type: 'LOGIN_OK', user: data }, window.location.origin)
      window.close()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{ maxWidth: 360, margin:'32px auto', fontFamily:'sans-serif' }}>
      <h2>Login</h2>
      <form onSubmit={doLogin}>
        <div style={{ marginBottom: 8 }}>
          <label>Email</label><br/>
          <input value={email} onChange={e=>setEmail(e.target.value)} required style={{ width:'100%' }}/>
        </div>
        <div style={{ marginBottom: 8 }}>
          <label>Contraseña</label><br/>
          <input type="password" value={password} onChange={e=>setPassword(e.target.value)} required style={{ width:'100%' }}/>
        </div>
        {error && <p style={{ color:'crimson' }}>{error}</p>}
        <button type="submit" disabled={loading}>{loading ? 'Ingresando...' : 'Ingresar'}</button>
      </form>
    </div>
  )
}
