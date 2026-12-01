package cl.cloro.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Acción que se hizo para corregir una alerta. Mismos campos que AccionEntity.kt de la app.
@Entity
@Table(name = "acciones")
public class AccionCorrectiva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Long alertaId;

    @NotNull
    private Integer puntoId;

    @NotNull
    private Long medicionId;

    @NotBlank
    @Size(min = 10, max = 300)   // igual que ValidadorAccion.kt
    private String descripcion;

    @NotBlank
    private String responsable;

    @NotBlank
    private String fecha;           // texto "dd-MM-yyyy HH:mm", igual que la app

    @Enumerated(EnumType.STRING)
    private EstadoResolucion estado = EstadoResolucion.PENDIENTE;

    private String fotoUri;         // opcional

    public AccionCorrectiva() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAlertaId() { return alertaId; }
    public void setAlertaId(Long alertaId) { this.alertaId = alertaId; }
    public Integer getPuntoId() { return puntoId; }
    public void setPuntoId(Integer puntoId) { this.puntoId = puntoId; }
    public Long getMedicionId() { return medicionId; }
    public void setMedicionId(Long medicionId) { this.medicionId = medicionId; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public EstadoResolucion getEstado() { return estado; }
    public void setEstado(EstadoResolucion estado) { this.estado = estado; }
    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }
}
