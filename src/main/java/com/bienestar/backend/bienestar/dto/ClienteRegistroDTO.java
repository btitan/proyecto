package com.bienestar.backend.bienestar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class ClienteRegistroDTO {
  @NotBlank
  private String nombreCompleto;
  @NotBlank @Email
  private String email;
  @NotBlank
  private String telefono;
  @NotBlank
  private String fechaNacimiento;
  @NotBlank
  private String password;

  // opcional: permitir especificar rol en registro (sino queda CLIENTE)
  private String rol; // "CLIENTE" o "RECEPCIONISTA"

  // getters/setters
  public String getNombreCompleto() { return nombreCompleto; }
  public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }

  public String getTelefono() { return telefono; }
  public void setTelefono(String telefono) { this.telefono = telefono; }

  public String getFechaNacimiento() { return fechaNacimiento; }
  public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public String getRol() { return rol; }
  public void setRol(String rol) { this.rol = rol; }
}
