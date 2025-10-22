package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.dto.ClienteRegistroDTO;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin
public class ClienteController {

  private final ClienteRepository repo;

  public ClienteController(ClienteRepository repo) {
    this.repo = repo;
  }

  /* ===================== Registrar cliente (público) ===================== */
  @PostMapping("/registro")   // <-- FALTABA ESTA ANOTACIÓN
  public ResponseEntity<?> registrar(@Valid @RequestBody ClienteRegistroDTO body) {
    if (repo.findByEmailIgnoreCase(body.getEmail()).isPresent()) {
      return ResponseEntity.badRequest().body(Map.of("error", "El email ya está registrado"));
    }
    if (repo.findByDpi(body.getDpi()).isPresent()) {
      return ResponseEntity.badRequest().body(Map.of("error", "El DPI ya está registrado"));
    }

    Cliente c = new Cliente();
    c.setNombreCompleto(body.getNombreCompleto());
    c.setEmail(body.getEmail());
    c.setTelefono(body.getTelefono());
    c.setFechaNacimiento(body.getFechaNacimiento());
    c.setDpi(body.getDpi());
    c.setPassword(BCrypt.hashpw(body.getPassword(), BCrypt.gensalt()));
    // Rol por defecto CLIENTE (si en DTO viene otro válido, lo usamos)
    if (body.getRol() != null && !body.getRol().isBlank()) {
      try {
        c.setRol(Cliente.Rol.valueOf(body.getRol().toUpperCase()));
      } catch (IllegalArgumentException ignored) {
        c.setRol(Cliente.Rol.CLIENTE);
      }
    } else {
      c.setRol(Cliente.Rol.CLIENTE);
    }

    repo.save(c);
    return ResponseEntity.ok(Map.of(
        "mensaje", "Cliente creado",
        "id", c.getId()
    ));
  }

  /* ===================== Listar clientes (solo RECEPCIONISTA/ADMIN) ===================== */
  public record ClienteDTO(Long id, String nombreCompleto, String email, String telefono,
                           String dpi, String fechaNacimiento, String rol) {
    public static ClienteDTO of(Cliente c) {
      return new ClienteDTO(
          c.getId(),
          c.getNombreCompleto(),
          c.getEmail(),
          c.getTelefono(),
          c.getDpi(),
          c.getFechaNacimiento(),
          c.getRol() == null ? null : c.getRol().name()
      );
    }
  }

  @GetMapping
  public ResponseEntity<?> listar(HttpServletRequest request) {
    AuthInfo ai = AuthUtil.from(request);
    if (ai == null || (!ai.isRecep() && !ai.isAdmin())) {
      return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
    }
    List<ClienteDTO> out = repo.findAll().stream().map(ClienteDTO::of).toList();
    return ResponseEntity.ok(out);
  }

  /* ===================== Obtener mis datos ===================== */
  @GetMapping("/me")
  public ResponseEntity<?> me(HttpServletRequest request) {
    AuthInfo ai = AuthUtil.from(request);
    if (ai == null || ai.userId() == null) {
      return ResponseEntity.status(401).body(Map.of("error", "No autenticado"));
    }
    return repo.findById(ai.userId())
        .<ResponseEntity<?>>map(c -> ResponseEntity.ok(ClienteDTO.of(c)))
        .orElse(ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado")));
  }

  /* ===================== Obtener por id (recep/admin) ===================== */
  @GetMapping("/{id}")
  public ResponseEntity<?> byId(@PathVariable Long id, HttpServletRequest request) {
    AuthInfo ai = AuthUtil.from(request);
    if (ai == null || (!ai.isRecep() && !ai.isAdmin())) {
      return ResponseEntity.status(401).body(Map.of("error", "No autorizado"));
    }
    return repo.findById(id)
        .<ResponseEntity<?>>map(c -> ResponseEntity.ok(ClienteDTO.of(c)))
        .orElse(ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado")));
  }
}
