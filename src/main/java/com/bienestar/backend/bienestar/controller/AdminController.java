package com.bienestar.backend.bienestar.controller;

import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import com.bienestar.backend.bienestar.util.AuthInfo;
import com.bienestar.backend.bienestar.util.AuthUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    private final ClienteRepository repo;

    public AdminController(ClienteRepository repo) {
        this.repo = repo;
    }

    // ✅ Ver todos los usuarios
    @GetMapping("/usuarios")
    public ResponseEntity<?> listarUsuarios(HttpServletRequest req) {
        AuthInfo ai = AuthUtil.from(req);
        if (ai == null || !ai.isAdmin())
            return ResponseEntity.status(403).body(Map.of("error", "Acceso denegado"));

        return ResponseEntity.ok(repo.findAll());
    }

    // ✅ Crear usuario (cliente o recepcionista)
    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@RequestBody Cliente nuevo, HttpServletRequest req) {
        AuthInfo ai = AuthUtil.from(req);
        if (ai == null || !ai.isAdmin())
            return ResponseEntity.status(403).body(Map.of("error", "Acceso denegado"));

        if (repo.findByEmail(nuevo.getEmail()).isPresent())
            return ResponseEntity.badRequest().body(Map.of("error", "El correo ya existe"));

        if (nuevo.getRol() == null) nuevo.setRol(Cliente.Rol.CLIENTE);
        return ResponseEntity.ok(repo.save(nuevo));
    }

    // ✅ Editar usuario existente
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<?> editarUsuario(@PathVariable Long id, @RequestBody Cliente cambios, HttpServletRequest req) {
        AuthInfo ai = AuthUtil.from(req);
        if (ai == null || !ai.isAdmin())
            return ResponseEntity.status(403).body(Map.of("error", "Acceso denegado"));

        return repo.findById(id)
                .map(u -> {
                    if (cambios.getNombreCompleto() != null) u.setNombreCompleto(cambios.getNombreCompleto());
                    if (cambios.getEmail() != null) u.setEmail(cambios.getEmail());
                    if (cambios.getTelefono() != null) u.setTelefono(cambios.getTelefono());
                    if (cambios.getFechaNacimiento() != null) u.setFechaNacimiento(cambios.getFechaNacimiento());
                    if (cambios.getRol() != null) u.setRol(cambios.getRol());
                    return ResponseEntity.ok(repo.save(u));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Eliminar usuario
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id, HttpServletRequest req) {
        AuthInfo ai = AuthUtil.from(req);
        if (ai == null || !ai.isAdmin())
            return ResponseEntity.status(403).body(Map.of("error", "Acceso denegado"));

        if (!repo.existsById(id))
            return ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado"));

        repo.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Usuario eliminado"));
    }
}
