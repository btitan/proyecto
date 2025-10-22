import React from 'react'
import ReactDOM from 'react-dom/client'

import App from './App'
import LoginPage from './pages/LoginPage'
import Agenda from './pages/Agenda'
import CitasList from './pages/CitasList'
import Admin from './pages/Admin'
import RegisterForm from './components/RegisterForm'
import Facturacion from './pages/Facturacion'  // 👈 nuevo import

const path = window.location.pathname

function Root() {
  if (path === '/app') return <App />
  if (path === '/agenda') return <Agenda />
  if (path === '/citas') return <CitasList />
  if (path === '/admin') return <Admin />
  if (path === '/register') return <RegisterForm />
  if (path === '/facturacion') return <Facturacion />  // 👈 nueva ruta
  return <LoginPage /> // default
}

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <Root />
  </React.StrictMode>
)
