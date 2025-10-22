package com.bienestar.backend.bienestar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "servicios",
    uniqueConstraints = @UniqueConstraint(name = "uk_servicios_clave", columnNames = "clave")
)
public class Servicio {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false, unique = true, length = 50)
  private String clave;                       // p.ej. "DENTISTA", "SPA"

  @NotBlank
  @Column(nullable = false, length = 120)
  private String nombrePublico;               // nombre visible

  @NotNull
  @DecimalMin(value = "0.01")                 // precio > 0
  @Column(name = "precioq", nullable = false, precision = 10, scale = 2)
  private BigDecimal precioQ;                 // <-- BigDecimal

  @Column(nullable = false)
  private boolean activo = true;

  @NotNull
  @Min(1)
  @Column(nullable = false)
  private Integer maxConcurrentes = 1;        // cupo por franja

  @Min(0)
  private Integer duracionMin;                // minutos (opcional)

  // ===== Getters / Setters =====
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getClave() { return clave; }
  public void setClave(String clave) { this.clave = clave; }

  public String getNombrePublico() { return nombrePublico; }
  public void setNombrePublico(String nombrePublico) { this.nombrePublico = nombrePublico; }

  public BigDecimal getPrecioQ() { return precioQ; }
  public void setPrecioQ(BigDecimal precioQ) { this.precioQ = precioQ; }

  public boolean isActivo() { return activo; }
  public void setActivo(boolean activo) { this.activo = activo; }

  public Integer getMaxConcurrentes() { return maxConcurrentes; }
  public void setMaxConcurrentes(Integer maxConcurrentes) { this.maxConcurrentes = maxConcurrentes; }

  public Integer getDuracionMin() { return duracionMin; }
  public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }
}
