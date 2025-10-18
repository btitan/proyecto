package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.dto.ClienteRegistroDTO;
import com.bienestar.backend.bienestar.dto.ClienteResponseDTO;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

  private final ClienteRepository repo;
  private final PasswordEncoder passwordEncoder;

  public ClienteController(ClienteRepository repo, PasswordEncoder pe) {
    this.repo = repo;
    this.passwordEncoder = pe;
  }

  @GetMapping
  public List<ClienteResponseDTO> listar() {
    return repo.findAll().stream()
        .map(c -> new ClienteResponseDTO(
            c.getId(), c.getNombreCompleto(), c.getEmail(), c.getTelefono(), c.getFechaNacimiento(), c.getRol().name()))
        .toList();
  }

  @PostMapping("/registro")
  public ResponseEntity<?> registrar(@Valid @RequestBody ClienteRegistroDTO dto) {
    if (repo.existsByEmail(dto.getEmail())) {
      return ResponseEntity.status(409).body(java.util.Map.of("error", "Email ya registrado"));
    }

    Cliente c = new Cliente();
    c.setNombreCompleto(dto.getNombreCompleto());
    c.setEmail(dto.getEmail());
    c.setTelefono(dto.getTelefono());
    c.setFechaNacimiento(dto.getFechaNacimiento());
    c.setPassword(passwordEncoder.encode(dto.getPassword()));
    if (dto.getRol() != null) {
      c.setRol(Cliente.Rol.valueOf(dto.getRol()));
    }

    Cliente guardado = repo.save(c);
    var res = new ClienteResponseDTO(
        guardado.getId(), guardado.getNombreCompleto(), guardado.getEmail(),
        guardado.getTelefono(), guardado.getFechaNacimiento(), guardado.getRol().name()
    );
    return ResponseEntity.created(URI.create("/api/clientes/" + guardado.getId())).body(res);
  }
}
