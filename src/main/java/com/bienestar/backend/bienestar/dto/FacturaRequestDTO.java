package com.bienestar.backend.bienestar.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FacturaRequestDTO {

  @NotNull
  private Long clienteId;

  // Si viene de una cita atendida, enviar citaId; si no, dejar null
  private Long citaId;

  @NotNull
  private String servicio; // clave del servicio (p.ej. DENTISTA)

  @NotNull
  private LocalDateTime fecha;

  @NotNull
  private BigDecimal precioQ;

  @NotNull
  private Integer duracionMin;

  private String observaciones;

  // getters/setters
  public Long getClienteId() { return clienteId; }
  public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

  public Long getCitaId() { return citaId; }
  public void setCitaId(Long citaId) { this.citaId = citaId; }

  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }

  public LocalDateTime getFecha() { return fecha; }
  public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

  public java.math.BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(java.math.BigDecimal precioQ) { this.precioQ = precioQ; }

  public Integer getDuracionMin() { return duracionMin; }
  public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }

  public String getObservaciones() { return observaciones; }
  public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
