// src/api.js
export function authHeaders() {
  const raw = localStorage.getItem('auth')
  if (!raw) return {}
  try {
    const a = JSON.parse(raw)
    return {
      'X-Role': a.rol,
      'X-UserId': String(a.id)
    }
  } catch {
    return {}
  }
  
}
