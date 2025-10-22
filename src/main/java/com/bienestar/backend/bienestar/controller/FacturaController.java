package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.dto.FacturaRequestDTO;
import com.bienestar.backend.bienestar.model.Cita;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.model.Factura;
import com.bienestar.backend.bienestar.repository.CitaRepository;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import com.bienestar.backend.bienestar.repository.FacturaRepository;
import com.bienestar.backend.bienestar.repository.ServicioRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/facturas")
@CrossOrigin
public class FacturaController {

  private final FacturaRepository facturas;
  private final ClienteRepository clientes;
  private final CitaRepository citas;
  private final ServicioRepository servicios;

  public FacturaController(FacturaRepository facturas, ClienteRepository clientes,
                           CitaRepository citas, ServicioRepository servicios) {
    this.facturas = facturas;
    this.clientes = clientes;
    this.citas = citas;
    this.servicios = servicios;
  }

  /* ---------- Listar ----------- */
  @GetMapping
  public ResponseEntity<?> listar(HttpServletRequest req, @RequestParam(required=false) Long clienteId) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).body(Map.of("error","No autenticado"));

    // Admin ve todo; cliente solo sus facturas
    if (ai.isAdmin()) {
      List<Factura> all = (clienteId==null) ? facturas.findAllByOrderByFechaDesc()
                                            : facturas.findByClienteIdOrderByFechaDesc(clienteId);
      return ResponseEntity.ok(all);
    } else {
      return ResponseEntity.ok(facturas.findByClienteIdOrderByFechaDesc(ai.userId()));
    }
  }

  /* ---------- Nueva factura (ADMIN) ----------- */
  @PostMapping("/nueva")
  public ResponseEntity<?> crear(HttpServletRequest req, @Valid @RequestBody FacturaRequestDTO body) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null || !ai.isAdmin()) {
      return ResponseEntity.status(403).body(Map.of("error","Solo administrador"));
    }

    var cli = clientes.findById(body.getClienteId()).orElse(null);
    if (cli == null) return ResponseEntity.badRequest().body(Map.of("error","Cliente/Servicio inválido"));

    var serv = servicios.findByClaveIgnoreCase(body.getServicio()).orElse(null);
    if (serv == null || !serv.isActivo()) return ResponseEntity.badRequest().body(Map.of("error","Cliente/Servicio inválido"));

    if (body.getPrecioQ() == null || body.getDuracionMin() == null
        || body.getPrecioQ().signum() <= 0 || body.getDuracionMin() <= 0) {
      return ResponseEntity.badRequest().body(Map.of("error","El precio y duración deben ser válidos.")); // FA1
    }

    Cita cita = null;
    if (body.getCitaId() != null) {
      cita = citas.findById(body.getCitaId()).orElse(null);
      if (cita == null) return ResponseEntity.badRequest().body(Map.of("error","Sesión no encontrada"));
      if (cita.getEstado() != Cita.Estado.CONFIRMADA)
        return ResponseEntity.badRequest().body(Map.of("error","Solo se pueden facturar sesiones atendidas.")); // FA2
      if (facturas.existsByCitaId(cita.getId()))
        return ResponseEntity.badRequest().body(Map.of("error","Esta sesión ya fue facturada.")); // FA3
    }

    // Genera identificador único de factura
    String numero = "F-" + LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0,8);

    var f = new Factura();
    f.setNumero(numero);
    f.setCliente(cli);
    f.setServicio(serv.getClave());
    f.setFecha(body.getFecha());
    f.setPrecioQ(body.getPrecioQ());
    f.setDuracionMin(body.getDuracionMin());
    f.setObservaciones(body.getObservaciones());
    f.setCita(cita);

    var saved = facturas.save(f);

    // Si tiene cita => actualizar estado a FACTURADA
    if (cita != null) {
      cita.setEstado(Cita.Estado.FACTURADA);
      citas.save(cita);
    }

    return ResponseEntity.ok(Map.of(
      "mensaje", "Factura generada exitosamente con ID " + saved.getNumero(),
      "id", saved.getId(),
      "numero", saved.getNumero()
    ));
  }

  /* ---------- Exportación simple (XML / HTML) ----------- */
  @GetMapping(value="/{id}/export/xml", produces = MediaType.APPLICATION_XML_VALUE)
  public ResponseEntity<String> exportXml(HttpServletRequest req, @PathVariable Long id) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).build();

    var f = facturas.findById(id).orElse(null);
    if (f == null) return ResponseEntity.notFound().build();

    // Si no es admin, solo el dueño (cliente) puede ver su factura
    if (!ai.isAdmin() && !f.getCliente().getId().equals(ai.userId()))
      return ResponseEntity.status(403).build();

    String xml = """
      <factura>
        <id>%d</id>
        <numero>%s</numero>
        <clienteId>%d</clienteId>
        <servicio>%s</servicio>
        <fecha>%s</fecha>
        <precioQ>%s</precioQ>
        <duracionMin>%d</duracionMin>
        <observaciones>%s</observaciones>
      </factura>
      """.formatted(
        f.getId(), f.getNumero(), f.getCliente().getId(), f.getServicio(),
        f.getFecha(), f.getPrecioQ(), f.getDuracionMin(),
        f.getObservaciones()==null? "": f.getObservaciones().replace("&","&amp;")
      );
    return ResponseEntity.ok(xml);
  }

  @GetMapping(value="/{id}/export/html", produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> exportHtml(HttpServletRequest req, @PathVariable Long id) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).build();

    var f = facturas.findById(id).orElse(null);
    if (f == null) return ResponseEntity.notFound().build();
    if (!ai.isAdmin() && !f.getCliente().getId().equals(ai.userId()))
      return ResponseEntity.status(403).build();

    String html = """
      <!doctype html>
      <html><head><meta charset="utf-8"><title>Factura %s</title></head>
      <body>
        <h2>Factura %s</h2>
        <p><b>Cliente:</b> %s (ID %d)</p>
        <p><b>Servicio:</b> %s</p>
        <p><b>Fecha:</b> %s</p>
        <p><b>Precio:</b> Q %s</p>
        <p><b>Duración:</b> %d min</p>
        <p><b>Observaciones:</b> %s</p>
      </body></html>
      """.formatted(
        f.getNumero(), f.getNumero(),
        f.getCliente().getNombreCompleto(), f.getCliente().getId(),
        f.getServicio(), f.getFecha(), f.getPrecioQ(), f.getDuracionMin(),
        f.getObservaciones()==null? "": f.getObservaciones()
      );
    return ResponseEntity.ok(html);
  }
}
