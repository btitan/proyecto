import React, { useEffect, useState } from 'react'
import { authHeaders } from '../api'

export default function CitasList() {
  const [auth, setAuth] = useState(null)
  const [citas, setCitas] = useState([])
  const [clientes, setClientes] = useState([])
  const [clienteId, setClienteId] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [mensaje, setMensaje] = useState(null)

  const fmt = (s) => (typeof s === 'string' ? s.replace('T',' ').slice(0,16) : s)
  const isRecep = auth?.rol === 'RECEPCIONISTA'

  useEffect(() => {
    const raw = localStorage.getItem('auth')
    if (!raw) { window.location.href = '/'; return }
    try {
      const a = JSON.parse(raw)
      setAuth(a)
      if (a.rol === 'RECEPCIONISTA') {
        fetch('/api/clientes').then(r=>r.json()).then(setClientes).catch(()=>{})
      }
    } catch { localStorage.removeItem('auth'); window.location.href = '/' }
  }, [])

  const cargar = async (filtroId) => {
    if (!auth) return
    setLoading(true); setError(null); setMensaje(null)
    try {
      const url = (isRecep && filtroId) ? `/api/citas?clienteId=${filtroId}` : '/api/citas'
      const res = await fetch(url, { headers: authHeaders() })
      const data = await res.json()
      if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`)
      setCitas(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(err.message); setCitas([])
    } finally { setLoading(false) }
  }

  useEffect(() => { if (auth) cargar(clienteId) }, [auth])
  useEffect(() => { if (isRecep) cargar(clienteId) }, [clienteId]) // filtro

  const cancelar = async (id) => {
    if (!confirm('¿Cancelar esta cita?')) return
    const res = await fetch(`/api/citas/${id}/cancelar`, { method:'POST', headers: authHeaders() })
    const data = await res.json().catch(()=>({}))
    if (!res.ok) { alert(data.error || 'No se pudo cancelar'); return }
    setMensaje(data.mensaje || 'Cita cancelada'); cargar(clienteId)
  }

  const reprogramar = async (id) => {
    const nueva = prompt('Nueva fecha/hora (YYYY-MM-DDTHH:mm):')
    if (!nueva) return
    const res = await fetch(`/api/citas/${id}/reprogramar`, {
      method:'POST',
      headers: { 'Content-Type':'application/json', ...authHeaders() },
      body: JSON.stringify({ fechaHora: nueva, notas: 'Reprogramada desde panel' })
    })
    const data = await res.json().catch(()=>({}))
    if (!res.ok) { alert(data.error || 'No se pudo reprogramar'); return }
    setMensaje(data.mensaje || 'Cita reprogramada'); cargar(clienteId)
  }

  if (!auth) return null

  return (
    <div style={{ maxWidth: 1000, margin:'24px auto', fontFamily:'sans-serif' }}>
      <div style={{ display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:12 }}>
        <div style={{ display:'flex', gap:8, alignItems:'center' }}>
          <button onClick={()=>window.location.href='/app'}>← Volver</button>
          <h2 style={{ margin:0 }}>{isRecep ? 'Citas (todas)' : 'Mis Citas'}</h2>
        </div>
        <div style={{ display:'flex', gap:8 }}>
          <button onClick={()=>cargar(clienteId)}>Actualizar</button>
          <button onClick={()=>window.location.href='/agenda'}>Nueva Cita</button>
        </div>
      </div>

      {isRecep && (
        <div style={{ margin:'8px 0 16px' }}>
          <label style={{ marginRight:8 }}>Filtrar por cliente: </label>
          <select value={clienteId} onChange={e=>setClienteId(e.target.value)}>
            <option value="">(Todos)</option>
            {clientes.map(c => <option key={c.id} value={c.id}>{c.nombreCompleto}</option>)}
          </select>
        </div>
      )}

      {loading && <p>Cargando…</p>}
      {mensaje && <p style={{ color:'green' }}>{mensaje}</p>}
      {error && <p style={{ color:'crimson' }}>{error}</p>}

      <table style={{ width:'100%', borderCollapse:'collapse' }}>
        <thead>
          <tr>
            <th style={th}>ID</th>
            {isRecep && <th style={th}>Cliente</th>}
            <th style={th}>Servicio</th>
            <th style={th}>Fecha/Hora</th>
            <th style={th}>Estado</th>
            <th style={th}>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {citas.length === 0 ? (
            <tr><td colSpan={isRecep ? 6 : 5} style={{ padding:10 }}>Sin citas</td></tr>
          ) : citas.map(c => (
            <tr key={c.id}>
              <td style={td}>{c.id}</td>
              {isRecep && <td style={td}>{c.clienteNombre}</td>}
              <td style={td}>{c.servicio}</td>
              <td style={td}>{fmt(c.fechaHora)}</td>
              <td style={td}>{c.estado}</td>
              <td style={{ ...td, display:'flex', gap:6 }}>
                <button onClick={()=>cancelar(c.id)}>Cancelar</button>
                {isRecep && <button onClick={()=>reprogramar(c.id)}>Reprogramar</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

const th = { textAlign:'left', borderBottom:'1px solid #ddd', padding:'8px 10px' }
const td = { padding:'8px 10px', borderBottom:'1px solid #f0f0f0' }
