import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App'
import RegisterForm from './components/RegisterForm'
import LoginPage from './pages/LoginPage'
import Agenda from './pages/Agenda'  //

const path = window.location.pathname

function Root() {
  if (path === '/register') return <RegisterForm />
  if (path === '/app') return <App />
  if (path === '/agenda') return <Agenda />
  return <LoginPage />  // default: login
}

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <Root />
  </React.StrictMode>
)
