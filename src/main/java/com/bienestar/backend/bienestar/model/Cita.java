package com.bienestar.backend.bienestar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
public class Cita {

  public enum Estado {
    PENDIENTE,   // creada por cliente/recepcionista, espera revisión
    CONFIRMADA,  // aceptada por recepcionista
    RECHAZADA,   // rechazada por recepcionista (con motivo)
    CANCELADA,   // cancelada por cliente/recepcionista (con motivo)
    ATENDIDA,    // ya se brindó el servicio
    FACTURADA    // ya tiene factura
  }

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "cliente_id", nullable = false)
  private Cliente cliente;

  @Column(nullable = false, length = 40)
  private String servicio; // clave del servicio (p.ej. DENTISTA)

  @Column(name="fecha_hora", nullable = false)
  private LocalDateTime fechaHora;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 15)
  private Estado estado = Estado.PENDIENTE;

  @Column(precision = 10, scale = 2, name="precioq", nullable = false)
  private BigDecimal precioQ;

  @Column(length = 400)
  private String notas;

  // Motivos (persisten en BD)
  @Column(length = 400, name="motivo_rechazo")
  private String motivoRechazo;

  @Column(length = 400, name="motivo_cancelacion")
  private String motivoCancelacion;

  // Getters/Setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Cliente getCliente() { return cliente; }
  public void setCliente(Cliente cliente) { this.cliente = cliente; }

  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }

  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

  public Estado getEstado() { return estado; }
  public void setEstado(Estado estado) { this.estado = estado; }

  public BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(BigDecimal precioQ) { this.precioQ = precioQ; }

  public String getNotas() { return notas; }
  public void setNotas(String notas) { this.notas = notas; }

  public String getMotivoRechazo() { return motivoRechazo; }
  public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }

  public String getMotivoCancelacion() { return motivoCancelacion; }
  public void setMotivoCancelacion(String motivoCancelacion) { this.motivoCancelacion = motivoCancelacion; }
}
