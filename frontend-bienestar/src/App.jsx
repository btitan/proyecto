import React from 'react'
import { readAuth } from './api'

export default function App() {
  const auth = readAuth()              // <-- lectura síncrona
  if (!auth) {                         // <-- si no hay sesión, redirige
    window.location.replace('/')
    return null
  }

  return (
    <div style={{ padding:20, fontFamily:'sans-serif' }}>
      <header style={{ display:'flex', justifyContent:'space-between', alignItems:'center' }}>
        <h1>Bienestar — Panel</h1>
        <div style={{ display:'flex', gap:8 }}>
          <span>👋 {auth.nombre} ({auth.rol})</span>
          <button onClick={()=>window.location.assign('/agenda')}>Nueva Cita</button>
          <button onClick={()=>window.location.assign('/citas')}>Ver Citas</button>
          {auth.rol === 'ADMIN' && (
            <button onClick={()=>window.location.assign('/admin')}>Admin</button>
          )}
          <button onClick={()=>{
            localStorage.removeItem('auth')
            window.location.replace('/')
          }}>Salir</button>
        </div>
      </header>

      <div style={{ marginTop:40, textAlign:'center' }}>
        <h2>Bienvenido</h2>
        <p>Usa el menú para navegar.</p>
      </div>
    </div>
  )
}
