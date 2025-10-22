import React, { useState } from "react";

export default function RegisterForm() {
  const [form, setForm] = useState({
    nombreCompleto: "",
    email: "",
    telefono: "",
    fechaNacimiento: "",
    dpi: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);
  const [msg, setMsg] = useState(null);
  const [err, setErr] = useState(null);

  const onChange = (e) => {
    const { name, value } = e.target;
    setForm((f) => ({ ...f, [name]: value }));
  };

  const submit = async (e) => {
    e.preventDefault();
    setMsg(null); setErr(null); setLoading(true);
    try {
      const res = await fetch("/api/clientes/registro", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(form),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
      setMsg(data.mensaje || "Cliente registrado correctamente");
      // limpia el formulario
      setForm({
        nombreCompleto: "",
        email: "",
        telefono: "",
        fechaNacimiento: "",
        dpi: "",
        password: "",
      });
    } catch (e2) {
      setErr(e2.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 520 }}>
      <h2>Registrar Cliente</h2>
      <form onSubmit={submit} style={{ display: "grid", gap: 10 }}>
        <div>
          <label>Nombre completo</label><br />
          <input
            name="nombreCompleto"
            value={form.nombreCompleto}
            onChange={onChange}
            required
            style={{ width: "100%" }}
          />
        </div>
        <div>
          <label>Email</label><br />
          <input
            type="email"
            name="email"
            value={form.email}
            onChange={onChange}
            required
            style={{ width: "100%" }}
          />
        </div>
        <div>
          <label>Teléfono</label><br />
          <input
            name="telefono"
            value={form.telefono}
            onChange={onChange}
            required
            style={{ width: "100%" }}
          />
        </div>
        <div>
          <label>Fecha de nacimiento</label><br />
          <input
            type="date"
            name="fechaNacimiento"
            value={form.fechaNacimiento}
            onChange={onChange}
            required
            style={{ width: "100%" }}
          />
        </div>
        <div>
          <label>DPI</label><br />
          <input
            name="dpi"
            value={form.dpi}
            onChange={onChange}
            placeholder="0000000000000"
            required
            style={{ width: "100%" }}
          />
        </div>
        <div>
          <label>Contraseña</label><br />
          <input
            type="password"
            name="password"
            value={form.password}
            onChange={onChange}
            required
            style={{ width: "100%" }}
          />
        </div>

        <button type="submit" disabled={loading}>
          {loading ? "Registrando..." : "Registrar"}
        </button>
      </form>

      {msg && <p style={{ color: "green" }}>{msg}</p>}
      {err && <p style={{ color: "crimson" }}>✖ {err}</p>}
    </div>
  );
}
