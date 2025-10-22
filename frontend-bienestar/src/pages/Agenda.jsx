import React, { useEffect, useState } from "react";
import { readAuth, authHeaders } from "../api";

export default function Agenda() {
  const auth = readAuth();
  if (!auth) {
    window.location.replace("/");
    return null;
  }
  const isRecep = auth.rol === "RECEPCIONISTA";

  const [servicios, setServicios] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [form, setForm] = useState({
    clienteId: isRecep ? "" : auth.id,
    servicio: "",
    precioQ: 0,
    fechaHora: "",
    notas: "",
  });
  const [msg, setMsg] = useState(null);
  const [err, setErr] = useState(null);
  const [loading, setLoading] = useState(false);

  // Cargar servicios (catálogo activo) y, si recep, clientes
  useEffect(() => {
    (async () => {
      try {
        const rs = await fetch("/api/servicios"); // públicos/activos
        const data = await rs.json();
        setServicios(Array.isArray(data) ? data : []);
      } catch {
        setServicios([
          { id: 1, clave: "DENTISTA", nombrePublico: "Dentista", precioQ: 250, activo: true },
          { id: 2, clave: "PEDIATRA", nombrePublico: "Pediatra", precioQ: 300, activo: true },
          { id: 3, clave: "SPA", nombrePublico: "Spa", precioQ: 200, activo: true },
          { id: 4, clave: "BARBERIA", nombrePublico: "Barbería", precioQ: 80, activo: true },
        ]);
      }
      if (isRecep) {
        try {
          const rc = await fetch("/api/clientes", { headers: authHeaders() });
          const dc = await rc.json();
          setClientes(Array.isArray(dc) ? dc : []);
        } catch {
          setClientes([]);
        }
      }
    })();
  }, [isRecep]);

  const onServicioChange = (clave) => {
    const s = servicios.find((x) => x.clave === clave);
    setForm((f) => ({ ...f, servicio: clave, precioQ: s ? Number(s.precioQ) : 0 }));
  };

  const submit = async (e) => {
    e.preventDefault();
    setMsg(null);
    setErr(null);
    if (isRecep && !form.clienteId) {
      setErr("Selecciona un cliente.");
      return;
    }
    setLoading(true);
    try {
      const res = await fetch("/api/citas", {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({
          clienteId: Number(isRecep ? form.clienteId : auth.id),
          servicio: form.servicio,
          precioQ: Number(form.precioQ),
          fechaHora: form.fechaHora,
          notas: form.notas,
        }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
      setMsg(data.mensaje || "Cita creada");
      setForm({
        clienteId: isRecep ? "" : auth.id,
        servicio: "",
        precioQ: 0,
        fechaHora: "",
        notas: "",
      });
    } catch (e2) {
      setErr(e2.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 560, margin: "24px auto", fontFamily: "sans-serif" }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <h2>Nueva Cita</h2>
        <button onClick={() => window.location.assign("/app")}>← Volver</button>
      </div>

      {isRecep ? (
        <div style={{ margin: "8px 0" }}>
          <label>Cliente</label>
          <select
            value={form.clienteId}
            onChange={(e) => setForm((f) => ({ ...f, clienteId: e.target.value }))}
            style={{ width: "100%", padding: 8 }}
            required
          >
            <option value="">-- Selecciona cliente --</option>
            {clientes.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nombreCompleto} ({c.email})
              </option>
            ))}
          </select>
        </div>
      ) : (
        <div style={{ margin: "8px 0", background: "#f7f7f7", padding: 8, borderRadius: 6 }}>
          <div>
            <b>Cliente:</b> {auth.nombre}
          </div>
          <div>
            <b>Email:</b> {auth.email}
          </div>
        </div>
      )}

      <form onSubmit={submit} style={{ display: "grid", gap: 10 }}>
        <div>
          <label>Servicio</label>
          <select
            value={form.servicio}
            onChange={(e) => onServicioChange(e.target.value)}
            style={{ width: "100%", padding: 8 }}
            required
          >
            <option value="">-- Selecciona servicio --</option>
            {servicios.map((s) => (
              <option key={s.id ?? s.clave} value={s.clave}>
                {s.nombrePublico} — Q {Number(s.precioQ).toFixed(2)}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label>Precio (Q)</label>
          <input value={form.precioQ} readOnly style={{ width: "100%", padding: 8, background: "#f2f2f2" }} />
        </div>

        <div>
          <label>Fecha y hora</label>
          <input
            type="datetime-local"
            value={form.fechaHora}
            onChange={(e) => setForm((f) => ({ ...f, fechaHora: e.target.value }))}
            style={{ width: "100%", padding: 8 }}
            required
          />
        </div>

        <div>
          <label>Notas (opcional)</label>
          <textarea
            rows={2}
            value={form.notas}
            onChange={(e) => setForm((f) => ({ ...f, notas: e.target.value }))}
            style={{ width: "100%", padding: 8 }}
          />
        </div>

        <button type="submit" disabled={loading}>
          {loading ? "Guardando…" : "Programar"}
        </button>
      </form>

      {msg && <p style={{ color: "green", marginTop: 8 }}>{msg}</p>}
      {err && <p style={{ color: "crimson", marginTop: 8 }}>{err}</p>}
    </div>
  );
  async function aceptarCita(id) {
  await fetch(`/api/citas/${id}/aceptar`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
  });
  await cargarCitas(); // refresca lista
}

async function rechazarCita(id, motivo) {
  await fetch(`/api/citas/${id}/rechazar`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ motivo }),
  });
  await cargarCitas();
}

async function cancelarCita(id, motivo) {
  await fetch(`/api/citas/${id}/cancelar`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ motivo }),
  });
  await cargarCitas();
}

async function reprogramarCita(id, nuevaFechaHora) {
  await fetch(`/api/citas/${id}/reprogramar`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ nuevaFechaHora }),
  });
  await cargarCitas();
}

}
