package com.bienestar.backend.bienestar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "facturas", uniqueConstraints = {
    @UniqueConstraint(name="uk_facturas_numero", columnNames = "numero")
})
public class Factura {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 40)
  private String numero;   // identificador único no reutilizable

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private Cliente cliente;

  @Column(nullable = false, length = 40)
  private String servicio; // clave del servicio (p.ej. DENTISTA)

  @NotNull
  private LocalDateTime fecha; // fecha/hora de la factura

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal precioQ;

  @Column(nullable = false)
  private Integer duracionMin; // > 0

  @Column(length = 500)
  private String observaciones;

  @OneToOne(fetch = FetchType.LAZY)
  private Cita cita; // opcional, si proviene de una sesión atendida

  private LocalDateTime creadaEn = LocalDateTime.now();

  // getters & setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getNumero() { return numero; }
  public void setNumero(String numero) { this.numero = numero; }

  public Cliente getCliente() { return cliente; }
  public void setCliente(Cliente cliente) { this.cliente = cliente; }

  public String getServicio() { return servicio; }
  public void setServicio(String servicio) { this.servicio = servicio; }

  public LocalDateTime getFecha() { return fecha; }
  public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

  public BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(BigDecimal precioQ) { this.precioQ = precioQ; }

  public Integer getDuracionMin() { return duracionMin; }
  public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }

  public String getObservaciones() { return observaciones; }
  public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

  public Cita getCita() { return cita; }
  public void setCita(Cita cita) { this.cita = cita; }

  public LocalDateTime getCreadaEn() { return creadaEn; }
  public void setCreadaEn(LocalDateTime creadaEn) { this.creadaEn = creadaEn; }
}
