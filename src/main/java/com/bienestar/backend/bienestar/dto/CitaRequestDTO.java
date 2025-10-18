package com.bienestar.backend.bienestar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CitaRequestDTO {
  @NotNull
  private Long clienteId;

  @NotBlank
  private String servicio;

  @NotNull
  private LocalDateTime fechaHora;

  private String notas;

  public Long getClienteId() { return clienteId; }
  public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }
  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
  public String getNotas() { return notas; }
  public void setNotas(String notas) { this.notas = notas; }
}
