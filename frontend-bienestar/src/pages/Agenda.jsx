import React, { useEffect, useState } from 'react'
import { authHeaders } from '../api'

export default function Agenda() {
  const [auth, setAuth] = useState(null)
  const [clientes, setClientes] = useState([])
  const [form, setForm] = useState({ clienteId:'', servicio:'', fechaHora:'', notas:'' })
  const [msg, setMsg] = useState('')

  useEffect(() => {
    const raw = localStorage.getItem('auth')
    if (!raw) { window.location.href = '/'; return }
    const a = JSON.parse(raw)
    setAuth(a)

    if (a.rol === 'CLIENTE') {
      setForm(f => ({ ...f, clienteId: a.id }))
    } else if (a.rol === 'RECEPCIONISTA') {
      fetch('/api/clientes').then(r => r.json()).then(setClientes)
    }
  }, [])

  const submit = async e => {
    e.preventDefault()
    const body = {
      clienteId: auth.rol === 'CLIENTE' ? auth.id : Number(form.clienteId),
      servicio: form.servicio,
      fechaHora: form.fechaHora,
      notas: form.notas
    }
    const res = await fetch('/api/citas/nueva', {
      method:'POST',
      headers:{ 'Content-Type':'application/json', ...authHeaders() },
      body: JSON.stringify(body)
    })
    const data = await res.json()
    setMsg(data.mensaje || data.error)
  }

  if (!auth) return null

  return (
    <div style={{ padding:20 }}>
      <h2>Nueva Cita</h2>

      {auth.rol === 'RECEPCIONISTA' ? (
        <select value={form.clienteId} onChange={e=>setForm({...form,clienteId:e.target.value})}>
          <option value="">-- Selecciona cliente --</option>
          {clientes.map(c => <option key={c.id} value={c.id}>{c.nombreCompleto}</option>)}
        </select>
      ) : (
        <p><b>Cliente:</b> {auth.nombre}</p>
      )}

      <form onSubmit={submit}>
        <input name="servicio" placeholder="Servicio" value={form.servicio}
          onChange={e=>setForm({...form,servicio:e.target.value})} required/>
        <input type="datetime-local" name="fechaHora" value={form.fechaHora}
          onChange={e=>setForm({...form,fechaHora:e.target.value})} required/>
        <textarea name="notas" placeholder="Notas" value={form.notas}
          onChange={e=>setForm({...form,notas:e.target.value})}></textarea>
        <button>Programar</button>
      </form>

      {msg && <p>{msg}</p>}
    </div>
  )
}
