package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.model.Servicio;
import com.bienestar.backend.bienestar.repository.ServicioRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
@CrossOrigin(origins = "*")
public class ServicioController {

  private final ServicioRepository repo;

  public ServicioController(ServicioRepository repo) { this.repo = repo; }

  // Público: listado activos (para agenda)
  @GetMapping
  public ResponseEntity<?> listarActivos() {
    return ResponseEntity.ok(repo.findByActivoTrueOrderByNombrePublicoAsc());
  }

  // ADMIN: crear
  @PostMapping
  public ResponseEntity<?> crear(HttpServletRequest request, @RequestBody Servicio s) {
    AuthInfo ai = AuthUtil.from(request);
    if (!ai.isAdmin()) return ResponseEntity.status(401).body(Map.of("error","Solo ADMIN"));
    if (s.getClave()==null || s.getNombrePublico()==null || s.getPrecioQ()==null)
      return ResponseEntity.badRequest().body(Map.of("error","Datos incompletos"));
    repo.findByClaveIgnoreCase(s.getClave()).ifPresent(x -> {
      throw new IllegalArgumentException("Clave ya existe");
    });
    s.setActivo(true);
    return ResponseEntity.ok(repo.save(s));
  }

  // ADMIN: actualizar
  @PutMapping("/{id}")
  public ResponseEntity<?> actualizar(HttpServletRequest request, @PathVariable Long id, @RequestBody Servicio upd) {
    AuthInfo ai = AuthUtil.from(request);
    if (!ai.isAdmin()) return ResponseEntity.status(401).body(Map.of("error","Solo ADMIN"));
    var s = repo.findById(id).orElse(null);
    if (s==null) return ResponseEntity.notFound().build();
    if (upd.getNombrePublico()!=null) s.setNombrePublico(upd.getNombrePublico());
    if (upd.getPrecioQ()!=null) s.setPrecioQ(upd.getPrecioQ());
    s.setActivo(upd.isActivo());
    return ResponseEntity.ok(repo.save(s));
  }

  // ADMIN: eliminar
  @DeleteMapping("/{id}")
  public ResponseEntity<?> eliminar(HttpServletRequest request, @PathVariable Long id) {
    AuthInfo ai = AuthUtil.from(request);
    if (!ai.isAdmin()) return ResponseEntity.status(401).body(Map.of("error","Solo ADMIN"));
    if (!repo.existsById(id)) return ResponseEntity.notFound().build();
    repo.deleteById(id);
    return ResponseEntity.ok(Map.of("mensaje","Servicio eliminado"));
  }
}
