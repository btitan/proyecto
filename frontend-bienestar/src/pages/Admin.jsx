import React, { useEffect, useState } from "react";
import { readAuth, authHeaders } from "../api";

export default function Admin() {
  const auth = readAuth();
  if (!auth || auth.rol !== "ADMIN") {
    window.location.replace("/");
    return null;
  }

  const [servicios, setServicios] = useState([]);
  const [usuarios, setUsuarios] = useState([]);

  const [nuevoServicio, setNuevoServicio] = useState({
    clave: "",
    nombrePublico: "",
    precioQ: "",
    activo: true,
  });

  const [nuevoUsuario, setNuevoUsuario] = useState({
    nombreCompleto: "",
    email: "",
    telefono: "",
    dpi: "",
    fechaNacimiento: "",
    password: "",
    rol: "RECEPCIONISTA",
  });

  const [editingId, setEditingId] = useState(null);
  const [editUser, setEditUser] = useState(null);

  const [msg, setMsg] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    cargarServicios();
    cargarUsuarios();
  }, []);

  async function cargarServicios() {
    try {
      const res = await fetch("/api/servicios", { headers: authHeaders() });
      const data = await res.json();
      setServicios(Array.isArray(data) ? data : []);
    } catch {
      setServicios([]);
    }
  }

  async function cargarUsuarios() {
    try {
      const res = await fetch("/api/admin/usuarios", { headers: authHeaders() });
      const data = await res.json();
      setUsuarios(Array.isArray(data) ? data : []);
    } catch {
      setUsuarios([]);
    }
  }

  async function crearServicio(e) {
    e.preventDefault();
    setMsg(null); setError(null);
    try {
      const res = await fetch("/api/servicios", {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify(nuevoServicio),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || "Error al crear servicio");
      setMsg("Servicio creado");
      setNuevoServicio({ clave: "", nombrePublico: "", precioQ: "", activo: true });
      cargarServicios();
    } catch (err) {
      setError(err.message);
    }
  }

  async function crearUsuario(e) {
    e.preventDefault();
    setMsg(null); setError(null);
    try {
      const res = await fetch("/api/admin/usuarios", {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify(nuevoUsuario),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || "Error al crear usuario");
      setMsg(`Usuario ${nuevoUsuario.rol} creado`);
      setNuevoUsuario({
        nombreCompleto: "",
        email: "",
        telefono: "",
        dpi: "",
        fechaNacimiento: "",
        password: "",
        rol: "RECEPCIONISTA",
      });
      cargarUsuarios();
    } catch (err) {
      setError(err.message);
    }
  }

  function startEdit(u) {
    setEditingId(u.id);
    setEditUser({
      id: u.id,
      nombreCompleto: u.nombreCompleto || "",
      email: u.email || "",
      telefono: u.telefono || "",
      dpi: u.dpi || "",
      fechaNacimiento: u.fechaNacimiento || "",
      rol: u.rol || "CLIENTE",
      password: "",
    });
  }

  function cancelEdit() {
    setEditingId(null);
    setEditUser(null);
  }

  async function saveEdit() {
    if (!editingId || !editUser) return;
    setMsg(null); setError(null);
    const payload = { ...editUser };
    if (!payload.password) delete payload.password;
    try {
      const res = await fetch(`/api/admin/usuarios/${editingId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify(payload),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || "Error al guardar cambios");
      setMsg("Usuario actualizado");
      cancelEdit();
      cargarUsuarios();
    } catch (err) {
      setError(err.message);
    }
  }
  

  async function eliminarUsuario(id) {
    if (!window.confirm("¿Eliminar usuario? Esta acción no se puede deshacer.")) return;
    setMsg(null); setError(null);
    try {
      const res = await fetch(`/api/admin/usuarios/${id}`, {
        method: "DELETE",
        headers: authHeaders(),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || "Error al eliminar");
      setMsg("Usuario eliminado");
      if (editingId === id) cancelEdit();
      cargarUsuarios();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div style={{ maxWidth: 1100, margin: "20px auto", fontFamily: "sans-serif" }}>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <h2>Panel de Administración</h2>
        <button onClick={() => window.location.assign("/app")}>← Volver</button>
      </div>

      {msg && <p style={{ color: "green" }}>{msg}</p>}
      {error && <p style={{ color: "crimson" }}>{error}</p>}

      {/* ======== SERVICIOS ======== */}
      <section style={{ marginBottom: 32 }}>
        <h3>Servicios</h3>
        <form onSubmit={crearServicio} style={{ display: "flex", gap: 10, flexWrap: "wrap", alignItems: "end" }}>
          <div>
            <label>Clave</label><br />
            <input
              placeholder="DENTISTA"
              value={nuevoServicio.clave}
              onChange={(e) => setNuevoServicio({ ...nuevoServicio, clave: e.target.value.toUpperCase() })}
              required
            />
          </div>
          <div>
            <label>Nombre</label><br />
            <input
              placeholder="Dentista"
              value={nuevoServicio.nombrePublico}
              onChange={(e) => setNuevoServicio({ ...nuevoServicio, nombrePublico: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Precio Q</label><br />
            <input
              type="number"
              step="0.01"
              placeholder="250.00"
              value={nuevoServicio.precioQ}
              onChange={(e) => setNuevoServicio({ ...nuevoServicio, precioQ: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Activo</label><br />
            <input
              type="checkbox"
              checked={nuevoServicio.activo}
              onChange={(e) => setNuevoServicio({ ...nuevoServicio, activo: e.target.checked })}
            />
          </div>
          <button type="submit">Agregar servicio</button>
        </form>

        <table style={{ width: "100%", marginTop: 10, borderCollapse: "collapse" }}>
          <thead>
            <tr>
              <th style={th}>ID</th>
              <th style={th}>Clave</th>
              <th style={th}>Nombre</th>
              <th style={th}>Precio Q</th>
              <th style={th}>Activo</th>
            </tr>
          </thead>
          <tbody>
            {servicios.length === 0 ? (
              <tr><td colSpan="5" style={td}>Sin servicios</td></tr>
            ) : servicios.map((s) => (
              <tr key={s.id}>
                <td style={td}>{s.id}</td>
                <td style={td}>{s.clave}</td>
                <td style={td}>{s.nombrePublico}</td>
                <td style={td}>Q {Number(s.precioQ ?? 0).toFixed(2)}</td>
                <td style={td}>{s.activo ? "✅" : "❌"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {/* ======== USUARIOS ======== */}
      <section>
        <h3>Usuarios</h3>
        <form onSubmit={crearUsuario} style={{ display: "grid", gridTemplateColumns: "repeat(8, 1fr)", gap: 10, alignItems: "end" }}>
          <div>
            <label>Nombre</label><br />
            <input
              value={nuevoUsuario.nombreCompleto}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, nombreCompleto: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Email</label><br />
            <input
              type="email"
              value={nuevoUsuario.email}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, email: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Teléfono</label><br />
            <input
              value={nuevoUsuario.telefono}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, telefono: e.target.value })}
              required
            />
          </div>
          <div>
            <label>DPI</label><br />
            <input
              value={nuevoUsuario.dpi}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, dpi: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Nacimiento</label><br />
            <input
              type="date"
              value={nuevoUsuario.fechaNacimiento}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, fechaNacimiento: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Contraseña</label><br />
            <input
              type="password"
              value={nuevoUsuario.password}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, password: e.target.value })}
              required
            />
          </div>
          <div>
            <label>Rol</label><br />
            <select
              value={nuevoUsuario.rol}
              onChange={(e) => setNuevoUsuario({ ...nuevoUsuario, rol: e.target.value })}
            >
              <option value="CLIENTE">CLIENTE</option>
              <option value="RECEPCIONISTA">RECEPCIONISTA</option>
            </select>
          </div>
          <div style={{ gridColumn: "1 / -1" }}>
            <button type="submit">Crear usuario</button>
          </div>
        </form>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
  <h2>Panel de Administración</h2>
  <div>
    <button onClick={() => window.location.assign("/facturacion")}>💰 Facturación</button>
    <button onClick={() => window.location.assign("/app")}>← Volver</button>
  </div>
</div>


        <table style={{ width: "100%", marginTop: 10, borderCollapse: "collapse" }}>
          <thead>
            <tr>
              <th style={th}>ID</th>
              <th style={th}>Nombre</th>
              <th style={th}>Email</th>
              <th style={th}>Teléfono</th>
              <th style={th}>DPI</th>
              <th style={th}>Nacimiento</th>
              <th style={th}>Rol</th>
              <th style={th}>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {usuarios.length === 0 ? (
              <tr><td colSpan="8" style={td}>Sin usuarios</td></tr>
            ) : usuarios.map((u) => (
              <tr key={u.id}>
                <td style={td}>{u.id}</td>
                <td style={td}>{u.nombreCompleto}</td>
                <td style={td}>{u.email}</td>
                <td style={td}>{u.telefono}</td>
                <td style={td}>{u.dpi}</td>
                <td style={td}>{u.fechaNacimiento}</td>
                <td style={td}>{u.rol}</td>
                <td style={td}>
                  <button onClick={() => startEdit(u)}>Editar</button>
                  <button onClick={() => eliminarUsuario(u.id)}>Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}

const th = { textAlign: "left", borderBottom: "1px solid #ddd", padding: "8px 10px" };
const td = { padding: "8px 10px", borderBottom: "1px solid #f0f0f0" };
