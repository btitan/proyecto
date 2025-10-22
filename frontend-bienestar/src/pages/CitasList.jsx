import React, { useEffect, useState } from "react";
import { readAuth, authHeaders } from "../api";

export default function CitasList() {
  const auth = readAuth();
  if (!auth) { window.location.assign("/"); return null; }

  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState(null);

  async function load() {
    setLoading(true); setErr(null);
    try {
      const res = await fetch("/api/citas", { headers: authHeaders() });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || "Error");
      setItems(Array.isArray(data) ? data : []);
    } catch (e) { setErr(e.message); }
    finally { setLoading(false); }
  }

  useEffect(() => { load(); }, []);

  async function aceptar(id) {
    if (!window.confirm("¿Aceptar esta cita?")) return;
    const res = await fetch(`/api/citas/${id}/aceptar`, { method:"POST", headers: authHeaders() });
    await handleResponse(res);
  }

  async function rechazar(id) {
    const motivo = window.prompt("Motivo de rechazo:");
    if (motivo === null) return;
    const res = await fetch(`/api/citas/${id}/rechazar`, {
      method:"POST",
      headers: { "Content-Type":"application/json", ...authHeaders() },
      body: JSON.stringify({ motivo })
    });
    await handleResponse(res);
  }

  async function cancelar(id) {
    const motivo = window.prompt("Motivo de cancelación (opcional):") ?? "";
    const res = await fetch(`/api/citas/${id}/cancelar`, {
      method:"PUT",
      headers: { "Content-Type":"application/json", ...authHeaders() },
      body: JSON.stringify({ motivo })
    });
    await handleResponse(res);
  }

  async function reprogramar(id) {
    const fh = window.prompt("Nueva fecha y hora (formato 2025-10-22T14:30)");
    if (!fh) return;
    const res = await fetch(`/api/citas/${id}/reprogramar`, {
      method:"PUT",
      headers: { "Content-Type":"application/json", ...authHeaders() },
      body: JSON.stringify({ nuevaFechaHora: fh })
    });
    await handleResponse(res);
  }

  async function handleResponse(res) {
    const data = await res.json().catch(()=> ({}));
    if (!res.ok) { alert(data.error || "Error"); return; }
    load();
  }

  const isRecep = auth.rol === "RECEPCIONISTA" || auth.rol === "ADMIN";

  return (
    <div style={{ maxWidth: 1100, margin: "20px auto" }}>
      <div style={{ display:"flex", justifyContent:"space-between", alignItems:"center" }}>
        <h2>Citas</h2>
        <div>
          <button onClick={() => window.location.assign("/agenda")}>Nueva cita</button>{" "}
          <button onClick={load}>Actualizar</button>{" "}
          <button onClick={() => window.location.assign("/app")}>← Volver</button>
        </div>
      </div>

      {loading && <p>Cargando...</p>}
      {err && <p style={{color:"crimson"}}>{err}</p>}

      <table style={{ width:"100%", borderCollapse:"collapse" }}>
        <thead>
          <tr>
            <th style={th}>ID</th>
            <th style={th}>Cliente</th>
            <th style={th}>Servicio</th>
            <th style={th}>Fecha/Hora</th>
            <th style={th}>Estado</th>
            <th style={th}>Precio</th>
            <th style={th}>Motivos</th>
            <th style={th}>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {items.length === 0 ? (
            <tr><td colSpan="8" style={td}>Sin citas</td></tr>
          ) : items.map(c => (
            <tr key={c.id}>
              <td style={td}>{c.id}</td>
              <td style={td}>{c.clienteNombre ?? c.clienteId}</td>
              <td style={td}>{c.servicio}</td>
              <td style={td}>{c.fechaHora.replace("T"," ")}</td>
              <td style={td}>{c.estado}</td>
              <td style={td}>Q {c.precioQ}</td>
              <td style={td}>
                {c.motivoRechazo && <div><b>Rechazo:</b> {c.motivoRechazo}</div>}
                {c.motivoCancelacion && <div><b>Cancelación:</b> {c.motivoCancelacion}</div>}
              </td>
              <td style={td}>
                {/* Botones según rol/estado */}
                {isRecep && c.estado === "PENDIENTE" && (
                  <>
                    <button onClick={() => aceptar(c.id)}>Aceptar</button>{" "}
                    <button onClick={() => rechazar(c.id)}>Rechazar</button>{" "}
                  </>
                )}
                {(isRecep || auth.id === c.clienteId) && c.estado !== "ATENDIDA" && c.estado !== "FACTURADA" && (
                  <button onClick={() => cancelar(c.id)}>Cancelar</button>
                )}{" "}
                {isRecep && ["PENDIENTE","CONFIRMADA","RECHAZADA","CANCELADA"].includes(c.estado) && (
                  <button onClick={() => reprogramar(c.id)}>Reprogramar</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <p style={{marginTop:10, fontSize:12, color:"#666"}}>
      
      </p>
    </div>
  );
}

const th = { textAlign:"left", borderBottom:"1px solid #ddd", padding:"8px 10px" };
const td = { padding:"8px 10px", borderBottom:"1px solid #f0f0f0" };
