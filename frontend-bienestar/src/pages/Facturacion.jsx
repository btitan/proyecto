import React, { useEffect, useState } from "react";
import { authHeaders, readAuth } from "../api";

export default function Facturacion() {
  const auth = readAuth();
  if (!auth || auth.rol !== "ADMIN") {
    window.location.replace("/");
    return null;
  }

  const [clientes, setClientes] = useState([]);
  const [servicios, setServicios] = useState([]);
  const [sesiones, setSesiones] = useState([]); // sesiones aceptadas del cliente
  const [incluirFuturas, setIncluirFuturas] = useState(true);

  const [form, setForm] = useState({
    clienteId: "",
    citaId: "",                 // si eliges ATENDIDA -> se setea; si CONFIRMADA -> vacío (prepago)
    servicio: "",
    fecha: new Date().toISOString().slice(0,16),
    precioQ: "",
    duracionMin: "",
    observaciones: ""
  });

  const [msg, setMsg] = useState(null);
  const [err, setErr] = useState(null);

  useEffect(() => {
    cargarClientes();
    cargarServicios();
  }, []);

  useEffect(() => {
    if (form.clienteId) cargarSesiones(form.clienteId, incluirFuturas);
    else setSesiones([]);
  }, [form.clienteId, incluirFuturas]);

  async function cargarClientes() {
    try {
      const res = await fetch("/api/admin/usuarios", { headers: authHeaders() });
      const data = await res.json();
      const soloClientes = Array.isArray(data) ? data.filter(u => u.rol === "CLIENTE") : [];
      setClientes(soloClientes);
    } catch {}
  }

  async function cargarServicios() {
    try {
      const res = await fetch("/api/servicios", { headers: authHeaders() });
      const data = await res.json();
      setServicios(Array.isArray(data) ? data.filter(s => s.activo) : []);
    } catch {}
  }

  async function cargarSesiones(clienteId, incFuturas) {
    try {
      const res = await fetch(`/api/citas/cliente/${clienteId}/aceptadas?incluirFuturas=${incFuturas}`, {
        headers: authHeaders()
      });
      const data = await res.json();
      setSesiones(Array.isArray(data) ? data : []);
    } catch {
      setSesiones([]);
    }
  }

  function onServicioChange(clave) {
    const s = servicios.find(x => x.clave === clave);
    setForm(f => ({
      ...f,
      servicio: clave,
      precioQ: s ? s.precioQ : "",
      duracionMin: s && s.duracionMin ? s.duracionMin : ""
    }));
  }

  function onSeleccionSesion(idStr) {
    const id = Number(idStr);
    if (!id) {
      // usuario limpió selección
      setForm(f => ({ ...f, citaId: "", servicio: "", fecha: f.fecha }));
      return;
    }
    const ses = sesiones.find(s => s.id === id);
    if (!ses) return;

    // Si es ATENDIDA -> factura ligada a cita
    if (ses.estado === "ATENDIDA") {
      setForm(f => ({
        ...f,
        citaId: String(ses.id),
        servicio: ses.servicio,
        fecha: ses.fechaHora.slice(0,16) // yyyy-MM-ddTHH:mm
      }));
      // precargar precio/duración desde catálogo
      onServicioChange(ses.servicio);
    } else {
      // Si es CONFIRMADA (futura) -> no ligar cita (prepago)
      setForm(f => ({
        ...f,
        citaId: "",
        servicio: ses.servicio,
        fecha: ses.fechaHora.slice(0,16)
      }));
      onServicioChange(ses.servicio);
    }
  }

  async function generarFactura(e) {
    e.preventDefault();
    setMsg(null); setErr(null);

    try {
      const fechaIso = form.fecha.length === 16 ? form.fecha + ":00" : form.fecha;
      const payload = {
        clienteId: Number(form.clienteId),
        citaId: form.citaId ? Number(form.citaId) : null,  // si ATENDIDA -> se manda; si CONFIRMADA -> null
        servicio: form.servicio,
        fecha: fechaIso,
        precioQ: Number(form.precioQ),
        duracionMin: Number(form.duracionMin),
        observaciones: form.observaciones || null
      };

      const res = await fetch("/api/facturas/nueva", {
        method: "POST",
        headers: { "Content-Type":"application/json", ...authHeaders() },
        body: JSON.stringify(payload)
      });
      const data = await res.json().catch(()=> ({}));
      if (!res.ok) throw new Error(data.error || "Error al generar la factura");
      setMsg(data.mensaje || "Factura generada");
    } catch (e) {
      setErr(e.message);
    }
  }

  return (
    <div style={{ maxWidth: 820, margin: "20px auto", fontFamily: "sans-serif" }}>
      <h2>Nueva Factura</h2>
      {msg && <p style={{ color:"green" }}>{msg}</p>}
      {err && <p style={{ color:"crimson" }}>{err}</p>}

      <form onSubmit={generarFactura} style={{ display:"grid", gap: 12 }}>
        <div>
          <label>Cliente</label><br />
          <select
            value={form.clienteId}
            onChange={e => setForm({ ...form, clienteId: e.target.value })}
            required
          >
            <option value="">-- Selecciona --</option>
            {clientes.map(c => <option key={c.id} value={c.id}>{c.nombreCompleto} (ID {c.id})</option>)}
          </select>
          {" "}
          <label style={{ marginLeft: 12 }}>
            <input
              type="checkbox"
              checked={incluirFuturas}
              onChange={e => setIncluirFuturas(e.target.checked)}
            />
            {" "}Incluir futuras (CONFIRMADAS)
          </label>
        </div>

        <div>
          <label>Sesiones del cliente (ATENDIDAS o CONFIRMADAS)</label><br />
          <select onChange={e => onSeleccionSesion(e.target.value)}>
            <option value="">-- (opcional) seleccionar sesión --</option>
            {sesiones.map(s => (
              <option key={s.id} value={s.id}>
                #{s.id} — {s.servicio} — {s.estado} — {s.fechaHora}
              </option>
            ))}
          </select>
          <div style={{ fontSize:12, color:"#666" }}>
            Si eliges una <b>ATENDIDA</b> se ligará la factura a la cita.  
            Si eliges una <b>CONFIRMADA</b> (futura), la factura será <i>prepago</i> (sin citaId).
          </div>
        </div>

        <div>
          <label>Servicio</label><br />
          <select value={form.servicio} onChange={e => onServicioChange(e.target.value)} required>
            <option value="">-- Selecciona --</option>
            {servicios.map(s => <option key={s.id} value={s.clave}>{s.nombrePublico}</option>)}
          </select>
        </div>

        <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap: 10 }}>
          <div>
            <label>Fecha</label><br />
            <input type="datetime-local" value={form.fecha} onChange={e => setForm({ ...form, fecha: e.target.value })} required />
          </div>
          <div>
            <label>Duración (min)</label><br />
            <input type="number" value={form.duracionMin} onChange={e => setForm({ ...form, duracionMin: e.target.value })} required />
          </div>
        </div>

        <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap: 10 }}>
          <div>
            <label>Precio (Q)</label><br />
            <input type="number" step="0.01" value={form.precioQ} onChange={e => setForm({ ...form, precioQ: e.target.value })} required />
          </div>
          <div>
            <label>Observaciones</label><br />
            <input value={form.observaciones} onChange={e => setForm({ ...form, observaciones: e.target.value })} />
          </div>
        </div>

        <button type="submit">Generar Factura</button>
      </form>

      <hr />
      <button onClick={()=> window.location.assign("/admin")}>← Volver</button>
    </div>
  );
}
