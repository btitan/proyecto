import React, { useState } from 'react'

export default function RegisterForm() {
  const [form, setForm] = useState({
    nombreCompleto: '',
    email: '',
    telefono: '',
    fechaNacimiento: '',
    password: ''
  })

  const [mensaje, setMensaje] = useState(null)
  const [loading, setLoading] = useState(false)

  // Actualizar valores del formulario
  const handleChange = (e) => {
    const { name, value } = e.target
    setForm(prev => ({ ...prev, [name]: value }))
  }

  // Registrar cliente en backend
  const handleSubmit = async (e) => {
    e.preventDefault()
    setMensaje(null)
    setLoading(true)

    try {
      const res = await fetch('/api/clientes/registro', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form)
      })

      if (!res.ok) {
        const err = await res.json()
        throw new Error(err.error || `Error ${res.status}`)
      }

      setMensaje('✅ Cliente registrado correctamente')
      setForm({ nombreCompleto:'', email:'', telefono:'', fechaNacimiento:'', password:'' })
    } catch (err) {
      setMensaje(`❌ ${err.message}`)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{ border:'1px solid #ccc', padding:20, borderRadius:8 }}>
      <h2>Registrar Cliente</h2>
      <form onSubmit={handleSubmit}>
        <div>
          <label>Nombre completo</label><br/>
          <input name="nombreCompleto" value={form.nombreCompleto} onChange={handleChange} required/>
        </div>
        <div>
          <label>Email</label><br/>
          <input type="email" name="email" value={form.email} onChange={handleChange} required/>
        </div>
        <div>
          <label>Teléfono</label><br/>
          <input name="telefono" value={form.telefono} onChange={handleChange} required/>
        </div>
        <div>
          <label>Fecha de nacimiento</label><br/>
          <input type="date" name="fechaNacimiento" value={form.fechaNacimiento} onChange={handleChange} required/>
        </div>
        <div>
          <label>Contraseña</label><br/>
          <input type="password" name="password" value={form.password} onChange={handleChange} required/>
        </div>

        <button type="submit" disabled={loading} style={{ marginTop:10 }}>
          {loading ? 'Registrando...' : 'Registrar'}
        </button>
      </form>

      {mensaje && <p style={{ marginTop:10 }}>{mensaje}</p>}
    </div>
  )
}
