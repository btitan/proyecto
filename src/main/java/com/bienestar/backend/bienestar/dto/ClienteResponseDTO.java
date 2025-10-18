package com.bienestar.backend.bienestar.dto;

public class ClienteResponseDTO {
  private Long id;
  private String nombreCompleto;
  private String email;
  private String telefono;
  private String fechaNacimiento;
  private String rol;

  public ClienteResponseDTO(Long id, String nombreCompleto, String email, String telefono, String fechaNacimiento, String rol) {
    this.id = id;
    this.nombreCompleto = nombreCompleto;
    this.email = email;
    this.telefono = telefono;
    this.fechaNacimiento = fechaNacimiento;
    this.rol = rol;
  }

  public Long getId() { return id; }
  public String getNombreCompleto() { return nombreCompleto; }
  public String getEmail() { return email; }
  public String getTelefono() { return telefono; }
  public String getFechaNacimiento() { return fechaNacimiento; }
  public String getRol() { return rol; }
}
