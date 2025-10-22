package com.bienestar.backend.bienestar.repository;

import com.bienestar.backend.bienestar.model.Cita;
import com.bienestar.backend.bienestar.model.Cita.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

  /* Listados */
  List<Cita> findAllByOrderByFechaHoraAsc();
  List<Cita> findByClienteIdOrderByFechaHoraAsc(Long clienteId);

  /* Contar pendientes del cliente */
  int countByClienteIdAndEstado(Long clienteId, Estado estado);

  /* Cupo por franja (misma hora) de un servicio */
  @Query("""
      select count(c)
      from Cita c
      where c.servicio = :servicio
        and function('date_trunc','hour', c.fechaHora) =
            function('date_trunc','hour', cast(:fh as timestamp))
        and c.estado in (:e1, :e2)
      """)
  int countEnFranjaEstados(@Param("servicio") String servicio,
                           @Param("fh") LocalDateTime fechaHora,
                           @Param("e1") Estado e1,
                           @Param("e2") Estado e2);

  /* Solapamiento exacto en el mismo minuto para cliente (excluyendo estados y EXCLUYENDO un id) */
  @Query("""
      select (count(c) > 0)
      from Cita c
      where c.cliente.id = :clienteId
        and function('date_trunc','minute', c.fechaHora) =
            function('date_trunc','minute', cast(:fh as timestamp))
        and c.estado not in (:ex1, :ex2)
        and (:excluirId is null or c.id <> :excluirId)
      """)
  boolean existeSolapamientoExcepto(@Param("clienteId") Long clienteId,
                                    @Param("fh") LocalDateTime fechaHora,
                                    @Param("ex1") Estado excluir1,
                                    @Param("ex2") Estado excluir2,
                                    @Param("excluirId") Long excluirId);

  /* Citas aceptadas del cliente para facturación */
  @Query("""
      select c
      from Cita c
      where c.cliente.id = :clienteId
        and c.estado in :estados
        and (
              :incluirFuturas = true
              or c.fechaHora <= :ahora
            )
      order by c.fechaHora desc
      """)
  List<Cita> findCitasClienteParaFacturacion(@Param("clienteId") Long clienteId,
                                             @Param("estados") List<Estado> estados,
                                             @Param("incluirFuturas") boolean incluirFuturas,
                                             @Param("ahora") LocalDateTime ahora);
}
