package com.bienestar.backend.bienestar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class CitaRequestDTO {
  @NotNull private Long clienteId;
  @NotBlank private String servicio; // CLAVE de servicio (DENTISTA, ...)
  private BigDecimal precioQ;        // opcional: si no viene, el server lo calcula
  @NotNull private LocalDateTime fechaHora;
  private String notas;

  public Long getClienteId() { return clienteId; }
  public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }
  public java.math.BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(java.math.BigDecimal precioQ) { this.precioQ = precioQ; }
  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
  public String getNotas() { return notas; }
  public void setNotas(String notas) { this.notas = notas; }
}
