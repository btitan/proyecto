package com.bienestar.backend.bienestar.repository;

import com.bienestar.backend.bienestar.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
  Optional<Servicio> findByClaveIgnoreCase(String clave);
  List<Servicio> findByActivoTrueOrderByNombrePublicoAsc();
  
}
