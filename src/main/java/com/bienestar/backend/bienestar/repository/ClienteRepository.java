package com.bienestar.backend.bienestar.repository;

import com.bienestar.backend.bienestar.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
  Optional<Cliente> findByEmail(String email);
  Optional<Cliente> findByEmailIgnoreCase(String email);
  boolean existsByEmail(String email);
   Optional<Cliente> findByDpi(String dpi);
}
