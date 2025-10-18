package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.dto.CitaRequestDTO;
import com.bienestar.backend.bienestar.dto.CitaViewDTO;
import com.bienestar.backend.bienestar.model.Cita;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.CitaRepository;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "*")
public class CitaController {

  private final CitaRepository citaRepo;
  private final ClienteRepository clienteRepo;

  /** Cupo máximo por franja (±30 min). Se puede ajustar en runtime si lo deseas. */
  private int maxConcurrentes = 3;

  public CitaController(CitaRepository citaRepo, ClienteRepository clienteRepo) {
    this.citaRepo = citaRepo;
    this.clienteRepo = clienteRepo;
  }

  // ==========================================================================
  // LISTAR (DTO) — Cliente ve solo las suyas; Recepcionista ve todas o filtra
  // ==========================================================================
  @GetMapping
  public ResponseEntity<?> listar(
      HttpServletRequest request,
      @RequestParam(required = false) Long clienteId
  ) {
    AuthInfo ai = AuthUtil.from(request);

    // Mapeo entidad -> DTO de vista (texto ISO para fecha)
    Function<Cita, CitaViewDTO> map = c -> new CitaViewDTO(
        c.getId(),
        c.getServicio(),
        c.getFechaHora().toString(),
        c.getEstado().name(),
        c.getCliente().getId(),
        c.getCliente().getNombreCompleto()
    );

    if (ai.isCliente()) {
      if (ai.userId() == null)
        return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
      var cli = clienteRepo.findById(ai.userId()).orElse(null);
      if (cli == null)
        return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));

      var list = citaRepo
          .findByClienteAndEstadoIn(cli, List.of(Cita.Estado.PENDIENTE, Cita.Estado.CONFIRMADA))
          .stream().map(map).toList();

      return ResponseEntity.ok(list);
    }

    if (ai.isRecep()) {
      List<Cita> base;
      if (clienteId != null) {
        var cli = clienteRepo.findById(clienteId).orElse(null);
        if (cli == null)
          return ResponseEntity.badRequest().body(Map.of("error", "Cliente inválido"));
        base = citaRepo.findByClienteAndEstadoIn(
            cli, List.of(Cita.Estado.PENDIENTE, Cita.Estado.CONFIRMADA)
        );
      } else {
        base = citaRepo.findAll();
      }
      var list = base.stream().map(map).toList();
      return ResponseEntity.ok(list);
    }

    return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
  }

  // ==========================================================================
  // CREAR — Cliente solo para sí mismo; Recepcionista para cualquiera
  // ==========================================================================
  @PostMapping("/nueva")
  public ResponseEntity<?> crearCita(
      HttpServletRequest request,
      @RequestBody CitaRequestDTO dto
  ) {
    AuthInfo ai = AuthUtil.from(request);

    // Si es cliente, forzamos su propio ID (ignora lo que venga en el body)
    if (ai.isCliente()) {
      if (ai.userId() == null)
        return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
      dto.setClienteId(ai.userId());
    }

    // Validar cliente
    Optional<Cliente> optCliente = clienteRepo.findById(dto.getClienteId());
    if (optCliente.isEmpty())
      return ResponseEntity.badRequest().body(Map.of("error", "Cliente inválido"));
    Cliente cliente = optCliente.get();

    // Reglas de negocio
    LocalDateTime ahora = LocalDateTime.now();
    LocalDateTime fechaHora = dto.getFechaHora();
    if (fechaHora.isBefore(ahora.plusHours(2)))
      return ResponseEntity.badRequest().body(Map.of("error",
          "No se permiten citas con menos de 2 horas de antelación."));

    var pendientes = citaRepo.findByClienteAndEstadoIn(
        cliente, List.of(Cita.Estado.PENDIENTE, Cita.Estado.CONFIRMADA)
    );
    if (pendientes.size() >= 3)
      return ResponseEntity.badRequest().body(Map.of("error",
          "El cliente ya tiene 3 citas pendientes."));

    // Cupo por franja ±30 min para el mismo servicio
    LocalDateTime inicioFranja = fechaHora.minusMinutes(30);
    LocalDateTime finFranja = fechaHora.plusMinutes(30);
    var existentes = citaRepo.findCitasPorServicioYFranja(dto.getServicio(), inicioFranja, finFranja);
    if (existentes.size() >= maxConcurrentes)
      return ResponseEntity.badRequest().body(Map.of("error",
          "Cupo completo para este servicio en el horario seleccionado."));

    // Horario laboral 08:00–18:00
    int h = fechaHora.getHour();
    if (h < 8 || h >= 18)
      return ResponseEntity.badRequest().body(Map.of("error",
          "Horario fuera de atención. Elige otra fecha."));

    // Crear cita
    Cita cita = new Cita();
    cita.setCliente(cliente);
    cita.setServicio(dto.getServicio());
    cita.setFechaHora(fechaHora);
    cita.setNotas(dto.getNotas());
    cita.setEstado(Cita.Estado.CONFIRMADA);

    citaRepo.save(cita);

    return ResponseEntity.ok(Map.of("mensaje",
        "Cita programada con éxito para " + fechaHora));
  }

  // ==========================================================================
  // CANCELAR — Cliente solo las suyas; Recepcionista cualquiera
  // ==========================================================================
  @PostMapping("/{id}/cancelar")
  public ResponseEntity<?> cancelar(
      HttpServletRequest request,
      @PathVariable Long id
  ) {
    AuthInfo ai = AuthUtil.from(request);
    var cita = citaRepo.findById(id).orElse(null);
    if (cita == null) return ResponseEntity.notFound().build();

    if (ai.isCliente()) {
      if (ai.userId() == null || !Objects.equals(cita.getCliente().getId(), ai.userId()))
        return ResponseEntity.status(403).body(Map.of("error", "No puedes cancelar esta cita."));
    } else if (!ai.isRecep()) {
      return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
    }

    if (cita.getEstado() == Cita.Estado.CANCELADA)
      return ResponseEntity.badRequest().body(Map.of("error", "La cita ya está cancelada."));

    cita.setEstado(Cita.Estado.CANCELADA);
    citaRepo.save(cita);
    return ResponseEntity.ok(Map.of("mensaje", "Cita cancelada"));
  }

  // ==========================================================================
  // REPROGRAMAR — Solo recepcionista
  // ==========================================================================
  public static record ReprogReq(LocalDateTime fechaHora, String notas) {}

  @PostMapping("/{id}/reprogramar")
  public ResponseEntity<?> reprogramar(
      HttpServletRequest request,
      @PathVariable Long id,
      @RequestBody ReprogReq req
  ) {
    AuthInfo ai = AuthUtil.from(request);
    if (!ai.isRecep())
      return ResponseEntity.status(401).body(Map.of("error", "Solo recepcionista puede reprogramar."));

    var cita = citaRepo.findById(id).orElse(null);
    if (cita == null) return ResponseEntity.notFound().build();

    LocalDateTime nueva = req.fechaHora();
    if (nueva == null)
      return ResponseEntity.badRequest().body(Map.of("error", "Fecha/hora inválida."));

    if (nueva.isBefore(LocalDateTime.now().plusHours(2)))
      return ResponseEntity.badRequest().body(Map.of("error",
          "No se permiten citas con menos de 2 horas de antelación."));

    // Validación de cupo por franja y horario laboral
    LocalDateTime inicio = nueva.minusMinutes(30);
    LocalDateTime fin = nueva.plusMinutes(30);
    var existentes = citaRepo.findCitasPorServicioYFranja(cita.getServicio(), inicio, fin);
    // no contarse a sí misma
    existentes.removeIf(c -> Objects.equals(c.getId(), cita.getId()));
    if (existentes.size() >= maxConcurrentes)
      return ResponseEntity.badRequest().body(Map.of("error", "Cupo completo en la nueva hora."));

    int h = nueva.getHour();
    if (h < 8 || h >= 18)
      return ResponseEntity.badRequest().body(Map.of("error", "Horario fuera de atención."));

    // Aplicar cambios
    cita.setFechaHora(nueva);
    if (req.notas() != null) cita.setNotas(req.notas());
    citaRepo.save(cita);

    return ResponseEntity.ok(Map.of("mensaje", "Cita reprogramada a " + nueva));
  }
}
