package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.dto.LoginDTOs.LoginReq;
import com.bienestar.backend.bienestar.dto.LoginDTOs.LoginRes;
import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

  private final ClienteRepository repo;
  private final PasswordEncoder passwordEncoder;

  public AuthController(ClienteRepository repo, PasswordEncoder pe) {
    this.repo = repo; this.passwordEncoder = pe;
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginReq req) {
    Cliente c = repo.findByEmail(req.getEmail()).orElse(null);
    if (c == null) return ResponseEntity.status(401).body(Map.of("error","Credenciales inválidas"));
    if (!passwordEncoder.matches(req.getPassword(), c.getPassword()))
      return ResponseEntity.status(401).body(Map.of("error","Credenciales inválidas"));

    String token = UUID.randomUUID().toString(); // demo
    return ResponseEntity.ok(new LoginRes(true, c.getId(), c.getNombreCompleto(), c.getEmail(), token, c.getRol().name()));
  }
}
