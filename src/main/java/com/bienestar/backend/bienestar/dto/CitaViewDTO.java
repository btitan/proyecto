package com.bienestar.backend.bienestar.dto;

import java.math.BigDecimal;

public class CitaViewDTO {
  private Long id;
  private String servicio;   // clave
  private BigDecimal precioQ;
  private String fechaHora;
  private String estado;
  private Long clienteId;
  private String clienteNombre;

  public CitaViewDTO() {}

  public CitaViewDTO(Long id, String servicio, BigDecimal precioQ, String fechaHora,
                     String estado, Long clienteId, String clienteNombre) {
    this.id = id; this.servicio = servicio; this.precioQ = precioQ;
    this.fechaHora = fechaHora; this.estado = estado;
    this.clienteId = clienteId; this.clienteNombre = clienteNombre;
  }

  // getters/setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }
  public BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(BigDecimal precioQ) { this.precioQ = precioQ; }
  public String getFechaHora() { return fechaHora; }
  public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }
  public String getEstado() { return estado; }
  public void setEstado(String estado) { this.estado = estado; }
  public Long getClienteId() { return clienteId; }
  public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
  public String getClienteNombre() { return clienteNombre; }
  public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
}
