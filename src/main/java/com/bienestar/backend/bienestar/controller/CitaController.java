package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.model.Cita;
import com.bienestar.backend.bienestar.model.Cita.Estado;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.model.Servicio;
import com.bienestar.backend.bienestar.repository.CitaRepository;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import com.bienestar.backend.bienestar.repository.ServicioRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin
public class CitaController {

  private final CitaRepository repo;
  private final ClienteRepository clientes;
  private final ServicioRepository servicios;

  public CitaController(CitaRepository repo, ClienteRepository clientes, ServicioRepository servicios) {
    this.repo = repo;
    this.clientes = clientes;
    this.servicios = servicios;
  }

  /* Horario de atención 08:00–17:00 y antelación mínima 2h */
  private static final Duration ANTELACION_MIN = Duration.ofHours(2);
  private static final LocalTime HORA_INICIO = LocalTime.of(8, 0);
  private static final LocalTime HORA_FIN = LocalTime.of(17, 0);

  /* ===== DTOs ===== */
  public static class NuevaCitaReq {
    public Long clienteId;        // opcional si CLIENTE (se toma de auth)
    public String servicio;       // clave
    public String fechaHora;      // ISO_LOCAL_DATE_TIME
    public String notas;
  }
  public static class ReprogramarReq { public String nuevaFechaHora; }
  public static class RechazoReq { public String motivo; }

  public record CitaView(
      Long id, Long clienteId, String clienteNombre,
      String servicio, String estado, String fechaHora, String notas, BigDecimal precioQ
  ) {
    public static CitaView of(Cita c) {
      return new CitaView(
          c.getId(),
          c.getCliente() != null ? c.getCliente().getId() : null,
          c.getCliente() != null ? c.getCliente().getNombreCompleto() : null,
          c.getServicio(),
          c.getEstado() == null ? null : c.getEstado().name(),
          c.getFechaHora() == null ? null : c.getFechaHora().toString(),
          c.getNotas(),
          c.getPrecioQ()
      );
    }
  }

  /* ===== Listar ===== */
  @GetMapping
  public ResponseEntity<?> listar(HttpServletRequest req) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).body(Map.of("error", "No autenticado"));

    List<Cita> lista = (ai.isAdmin() || ai.isRecep())
        ? repo.findAllByOrderByFechaHoraAsc()
        : repo.findByClienteIdOrderByFechaHoraAsc(ai.userId());

    return ResponseEntity.ok(lista.stream().map(CitaView::of).toList());
  }

  /* ===== Crear (cliente -> PENDIENTE; recep/admin -> CONFIRMADA) ===== */
  @PostMapping
  public ResponseEntity<?> crear(HttpServletRequest req, @Valid @RequestBody NuevaCitaReq body) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).body(Map.of("error", "No autenticado"));

    Long clienteId = (body.clienteId != null) ? body.clienteId : ai.userId();
    Cliente cli = clientes.findById(clienteId).orElse(null);
    if (cli == null) return ResponseEntity.badRequest().body(Map.of("error", "Cliente inválido"));

    if (body.servicio == null || body.servicio.isBlank())
      return ResponseEntity.badRequest().body(Map.of("error", "Servicio requerido"));
    Servicio serv = servicios.findByClaveIgnoreCase(body.servicio).orElse(null);
    if (serv == null || !serv.isActivo())
      return ResponseEntity.badRequest().body(Map.of("error", "Servicio inválido"));

    LocalDateTime fh = parseFecha(body.fechaHora);
    if (fh == null) return ResponseEntity.badRequest().body(Map.of("error", "Fecha inválida"));

    String viol = validarReglasCreacion(cli.getId(), serv, fh, null); // excluirId = null (es nueva)
    if (viol != null) return ResponseEntity.badRequest().body(Map.of("error", viol));

    Cita c = new Cita();
    c.setCliente(cli);
    c.setServicio(serv.getClave());
    c.setFechaHora(fh);
    c.setNotas(body.notas);
    // precio desde el servicio (si tu Cita.precioQ es BigDecimal y Servicio.precioQ también)
    if (serv.getPrecioQ() != null) c.setPrecioQ(serv.getPrecioQ());

    c.setEstado(ai.isAdmin() || ai.isRecep() ? Estado.CONFIRMADA : Estado.PENDIENTE);

    repo.save(c);
    return ResponseEntity.ok(CitaView.of(c));
  }

  /* ===== Aceptar (Recep/Admin) ===== */
  @PostMapping("/{id}/aceptar")
  public ResponseEntity<?> aceptar(HttpServletRequest req, @PathVariable Long id) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null || !(ai.isAdmin() || ai.isRecep()))
      return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));

    Cita c = repo.findById(id).orElse(null);
    if (c == null) return ResponseEntity.status(404).body(Map.of("error", "Cita no encontrada"));
    if (c.getEstado() != Estado.PENDIENTE)
      return ResponseEntity.badRequest().body(Map.of("error", "Solo PENDIENTE puede aceptarse"));

    Servicio serv = servicios.findByClaveIgnoreCase(c.getServicio()).orElse(null);
    String viol = validarReglasCreacion(c.getCliente().getId(), serv, c.getFechaHora(), c.getId());
    if (viol != null) return ResponseEntity.badRequest().body(Map.of("error", viol));

    c.setEstado(Estado.CONFIRMADA);
    repo.save(c);
    return ResponseEntity.ok(CitaView.of(c));
  }

  /* ===== Rechazar (Recep/Admin) ===== */
  @PostMapping("/{id}/rechazar")
  public ResponseEntity<?> rechazar(HttpServletRequest req, @PathVariable Long id, @RequestBody RechazoReq body) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null || !(ai.isAdmin() || ai.isRecep()))
      return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));

    Cita c = repo.findById(id).orElse(null);
    if (c == null) return ResponseEntity.status(404).body(Map.of("error", "Cita no encontrada"));
    if (c.getEstado() != Estado.PENDIENTE)
      return ResponseEntity.badRequest().body(Map.of("error", "Solo PENDIENTE puede rechazarse"));

    c.setEstado(Estado.RECHAZADA);
    // si tienes campo motivo en Cita, setéalo aquí (ej. c.setMotivoRechazo(...))
    repo.save(c);
    return ResponseEntity.ok(CitaView.of(c));
  }

  /* ===== Cancelar (cliente propia o recep/admin) ===== */
  @PutMapping("/{id}/cancelar")
  public ResponseEntity<?> cancelar(HttpServletRequest req, @PathVariable Long id) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null) return ResponseEntity.status(401).body(Map.of("error", "No autenticado"));

    Cita c = repo.findById(id).orElse(null);
    if (c == null) return ResponseEntity.status(404).body(Map.of("error", "Cita no encontrada"));

    boolean esPropia = c.getCliente() != null && c.getCliente().getId().equals(ai.userId());
    if (!(ai.isAdmin() || ai.isRecep() || esPropia))
      return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));

    if (c.getEstado() == Estado.CONFIRMADA || c.getEstado() == Estado.FACTURADA)
      return ResponseEntity.badRequest().body(Map.of("error", "No se puede cancelar una cita atendida o facturada"));

    c.setEstado(Estado.CANCELADA);
    repo.save(c);
    return ResponseEntity.ok(CitaView.of(c));
  }

  /* ===== Reprogramar (Recep/Admin) ===== */
  @PutMapping("/{id}/reprogramar")
  public ResponseEntity<?> reprogramar(HttpServletRequest req, @PathVariable Long id, @RequestBody ReprogramarReq body) {
    AuthInfo ai = AuthUtil.from(req);
    if (ai == null || !(ai.isAdmin() || ai.isRecep()))
      return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));

    Cita c = repo.findById(id).orElse(null);
    if (c == null) return ResponseEntity.status(404).body(Map.of("error", "Cita no encontrada"));

    // Estados que NO permites reprogramar (ajústalo a tu lógica)
    if (c.getEstado() == Estado.CANCELADA || c.getEstado() == Estado.RECHAZADA || c.getEstado() == Estado.FACTURADA)
      return ResponseEntity.badRequest().body(Map.of("error", "No se puede reprogramar en el estado actual"));

    LocalDateTime nueva = parseFecha(body.nuevaFechaHora);
    if (nueva == null) return ResponseEntity.badRequest().body(Map.of("error", "Fecha inválida"));

    Servicio serv = servicios.findByClaveIgnoreCase(c.getServicio()).orElse(null);
    String viol = validarReglasCreacion(c.getCliente().getId(), serv, nueva, c.getId()); // excluir su propio id
    if (viol != null) return ResponseEntity.badRequest().body(Map.of("error", viol));

    c.setFechaHora(nueva);
    repo.save(c);
    return ResponseEntity.ok(CitaView.of(c));
  }

  /* ===== Util ===== */
  private LocalDateTime parseFecha(String s) {
    if (s == null) return null;
    try {
      return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * Valida reglas para crear/reprogramar/aceptar.
   * @param excluirCitaId si no es null, ignora ese id al comprobar solapamiento (para aceptar/reprogramar).
   */
  private String validarReglasCreacion(Long clienteId, Servicio serv, LocalDateTime fechaHora, Long excluirCitaId) {
    if (serv == null || !serv.isActivo()) return "Servicio inválido";

    // Antelación mínima
    if (Duration.between(LocalDateTime.now(), fechaHora).compareTo(ANTELACION_MIN) < 0)
      return "No se permiten citas con menos de 2 horas de antelación.";

    // Horario
    LocalTime t = fechaHora.toLocalTime();
    if (t.isBefore(HORA_INICIO) || t.isAfter(HORA_FIN))
      return "Horario fuera de atención. Elige otra fecha.";

    // Máximo 3 PENDIENTES (sólo relevante al CREAR; dejarlo aquí no afecta aceptar/reprogramar)
    int pendientes = repo.countByClienteIdAndEstado(clienteId, Estado.PENDIENTE);
    if (pendientes >= 3) return "Límite de solicitudes simultáneas alcanzado (máx. 3 pendientes).";

    // Cupo por franja (CONFIRMADA o ATENDIDA)
    int ocupadas = repo.countEnFranjaEstados(serv.getClave(), fechaHora, Estado.CONFIRMADA, Estado.ATENDIDA);
    int max = 1;
    if (serv.getMaxConcurrentes() != null && serv.getMaxConcurrentes() > 0) max = serv.getMaxConcurrentes();
    if (ocupadas >= max) return "Cupo completo para este servicio en el horario seleccionado. Elige otro horario.";

    // Solapamiento del MISMO cliente en el MISMO minuto (excluyendo la MISMA cita si corresponde)
    boolean solapa = repo.existeSolapamientoExcepto(
        clienteId, fechaHora, Estado.CANCELADA, Estado.RECHAZADA, excluirCitaId
    );
    if (solapa) return "El horario no está disponible. Por favor elige otra hora.";

    return null;
  }
}
