package com.bienestar.backend.bienestar.repository;

import com.bienestar.backend.bienestar.model.Factura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
  Optional<Factura> findByNumero(String numero);
  boolean existsByCitaId(Long citaId);
  List<Factura> findByClienteIdOrderByFechaDesc(Long clienteId);
  List<Factura> findAllByOrderByFechaDesc();
}
