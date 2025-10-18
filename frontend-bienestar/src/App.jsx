import React, { useEffect, useState } from 'react'

export default function App(){
  const [auth, setAuth] = useState(null)

  useEffect(() => {
    const raw = localStorage.getItem('auth')
    if (!raw) { window.location.href = '/'; return }
    setAuth(JSON.parse(raw))
  }, [])

  if (!auth) return null

  return (
    <div style={{ padding:20 }}>
      <h1>Bienvenido, {auth.nombre}</h1>
      <p>Rol: <b>{auth.rol}</b></p>

      <button onClick={()=>window.location.href='/agenda'}>Agendar Cita</button>
      <button onClick={()=>window.location.href='/citas'}>Ver Citas</button>

      {auth.rol === 'RECEPCIONISTA' && (
        <button onClick={()=>window.location.href='/register'}>Registrar Cliente</button>
      )}

      <button onClick={()=>{
        localStorage.removeItem('auth')
        window.location.href='/'
      }}>Cerrar Sesión</button>
    </div>
  )
}
