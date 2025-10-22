import React, { useEffect, useState } from 'react';

export default function ClientList() {
  const [clientes, setClientes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchClientes = async () => {
    setLoading(true); setError(null);
    try {
      const res = await fetch('/api/clientes/registro');
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      setClientes(await res.json());
    } catch (err) { setError(err.message) }
    finally { setLoading(false) }
  };

  useEffect(()=>{ fetchClientes() }, []);

  return (
    <div style={{ maxWidth: 900 }}>
      <h2>Clientes</h2>
      <button onClick={fetchClientes}>Actualizar</button>
      {loading && <p>Cargando...</p>}
      {error && <p style={{ color:'crimson' }}>{error}</p>}
      <table style={{ width:'100%', marginTop:8 }}>
        <thead>
          <tr><th>ID</th><th>Nombre</th><th>Email</th><th>Teléfono</th></tr>
        </thead>
        <tbody>
          {clientes.length===0
            ? <tr><td colSpan={4}>No hay clientes</td></tr>
            : clientes.map(c=>(
                <tr key={c.id}>
                  <td>{c.id}</td><td>{c.nombreCompleto}</td><td>{c.email}</td><td>{c.telefono}</td>
                </tr>
              ))
          }
        </tbody>
      </table>
    </div>
  )
}
