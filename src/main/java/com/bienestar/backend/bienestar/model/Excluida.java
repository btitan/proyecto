package com.bienestar.backend.bienestar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "excluidas")
public class Excluida {

  public enum Tipo { RECHAZADA, CANCELADA }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Long citaId;

  @Column(nullable = false)
  private Long clienteId;

  @Column(length = 150)
  private String clienteNombre;

  @Column(nullable = false, length = 50)
  private String servicio;

  @Column(nullable = false)
  private LocalDateTime fechaHora;

  @Column(length = 500)
  private String notas;

  @Column(precision = 12, scale = 2, nullable = false)
  private BigDecimal precioQ;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Tipo estado; // RECHAZADA o CANCELADA

  @Column(length = 300)
  private String motivo;

  @Column(nullable = false)
  private LocalDateTime creadaEn;

  // getters/setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getCitaId() { return citaId; }
  public void setCitaId(Long citaId) { this.citaId = citaId; }

  public Long getClienteId() { return clienteId; }
  public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

  public String getClienteNombre() { return clienteNombre; }
  public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }

  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

  public String getNotas() { return notas; }
  public void setNotas(String notas) { this.notas = notas; }

  public BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(BigDecimal precioQ) { this.precioQ = precioQ; }

  public Tipo getEstado() { return estado; }
  public void setEstado(Tipo estado) { this.estado = estado; }

  public String getMotivo() { return motivo; }
  public void setMotivo(String motivo) { this.motivo = motivo; }

  public LocalDateTime getCreadaEn() { return creadaEn; }
  public void setCreadaEn(LocalDateTime creadaEn) { this.creadaEn = creadaEn; }
}
