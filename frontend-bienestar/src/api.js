// src/api.js
export function readAuth() {
  try {
    const a = JSON.parse(localStorage.getItem('auth') || 'null')
    if (a && a.id && a.rol) return a
  } catch {}
  return null
}

export function authHeaders(extra = {}) {
  const a = readAuth()
  return a ? { ...extra, 'X-Role': a.rol, 'X-UserId': String(a.id) } : { ...extra }
}

