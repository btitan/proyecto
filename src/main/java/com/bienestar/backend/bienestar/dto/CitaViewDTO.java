package com.bienestar.backend.bienestar.dto;

public class CitaViewDTO {
  private Long id;
  private String servicio;
  private String fechaHora;   // como texto ISO
  private String estado;
  private Long clienteId;
  private String clienteNombre;

  public CitaViewDTO(Long id, String servicio, String fechaHora, String estado, Long clienteId, String clienteNombre) {
    this.id = id;
    this.servicio = servicio;
    this.fechaHora = fechaHora;
    this.estado = estado;
    this.clienteId = clienteId;
    this.clienteNombre = clienteNombre;
  }

  public Long getId() { return id; }
  public String getServicio() { return servicio; }
  public String getFechaHora() { return fechaHora; }
  public String getEstado() { return estado; }
  public Long getClienteId() { return clienteId; }
  public String getClienteNombre() { return clienteNombre; }
}
