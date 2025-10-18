package com.bienestar.backend.bienestar.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "clientes", uniqueConstraints = {
    @UniqueConstraint(name = "uk_clientes_email", columnNames = "email")
})
public class Cliente {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  private String nombreCompleto;

  @NotBlank @Email
  private String email;

  @NotBlank
  private String telefono;

  @NotBlank
  private String fechaNacimiento; // si prefieres LocalDate, puedes cambiar el tipo

  @JsonIgnore
  @Column(nullable = false, length = 80)
  private String password; // hash BCrypt

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Rol rol = Rol.CLIENTE; // por defecto

  public enum Rol { CLIENTE, RECEPCIONISTA }

  // Getters y setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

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

  public Rol getRol() { return rol; }
  public void setRol(Rol rol) { this.rol = rol; }
}
