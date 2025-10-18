package com.bienestar.backend.bienestar.repository;

import com.bienestar.backend.bienestar.model.Cita;
import com.bienestar.backend.bienestar.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

  List<Cita> findByClienteAndEstadoIn(Cliente cliente, List<Cita.Estado> estados);

  @Query("SELECT c FROM Cita c WHERE c.servicio = :servicio AND c.fechaHora BETWEEN :inicio AND :fin")
  List<Cita> findCitasPorServicioYFranja(String servicio, LocalDateTime inicio, LocalDateTime fin);
}
