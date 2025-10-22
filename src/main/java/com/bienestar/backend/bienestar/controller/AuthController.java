package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

  private final ClienteRepository repo;
  public AuthController(ClienteRepository repo){ this.repo = repo; }

  public static class LoginReq { public String email; public String password; }

  // >>> ESTA ES LA RUTA QUE TU FRONT ESTÁ LLAMANDO <<<
  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginReq body) {
    if (body == null || body.email == null || body.password == null)
      return ResponseEntity.badRequest().body(Map.of("error","Credenciales inválidas"));

    var opt = repo.findByEmailIgnoreCase(body.email);
    if (opt.isEmpty() || !BCrypt.checkpw(body.password, opt.get().getPassword()))
      return ResponseEntity.status(401).body(Map.of("error","Email o contraseña incorrectos"));

    Cliente c = opt.get();
    return ResponseEntity.ok(Map.of(
      "id", c.getId(),
      "nombre", c.getNombreCompleto(),
      "email", c.getEmail(),
      "rol", c.getRol().name()
    ));
  }
}
