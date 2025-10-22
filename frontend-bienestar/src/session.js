// Devuelve el objeto de sesión { id, nombre, email, rol, token } o null si no existe.
// NUNCA borra ni redirige: eso lo decide el componente que lo usa.
export function readAuth() {
  const raw = localStorage.getItem('auth')
  if (!raw) return null
  try {
    const a = JSON.parse(raw)
    if (!a || !a.id || !a.rol) return null
    return a
  } catch {
    return null
  }
}
