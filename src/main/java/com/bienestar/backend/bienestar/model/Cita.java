package com.bienestar.backend.bienestar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
public class Cita {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Cliente cliente;

  @Column(nullable = false)
  private String servicio;

  @Column(nullable = false)
  private LocalDateTime fechaHora;

  @Column(length = 255)
  private String notas;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Estado estado;

  public enum Estado { PENDIENTE, CONFIRMADA, CANCELADA }

  // Getters y setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Cliente getCliente() { return cliente; }
  public void setCliente(Cliente cliente) { this.cliente = cliente; }

  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }

  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

  public String getNotas() { return notas; }
  public void setNotas(String notas) { this.notas = notas; }

  public Estado getEstado() { return estado; }
  public void setEstado(Estado estado) { this.estado = estado; }
}
