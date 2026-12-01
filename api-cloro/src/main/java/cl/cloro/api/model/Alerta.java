package cl.cloro.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

// Alerta por una medición fuera de rango. Mismos campos que AlertaEntity.kt de la app.
@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Integer puntoId;

    @NotNull
    private Long medicionId;

    @NotNull
    @Enumerated(EnumType.STRING)    // guarda el texto ("CRITICO") y no un número
    private EstadoCloro gravedad;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TipoDesviacion tipo;

    @NotNull
    private Long fechaMillis;

    private Boolean abierta = true;

    private Long cierreMillis;      // puede ser null mientras está abierta
    private String cerradaPor;      // puede ser null mientras está abierta

    public Alerta() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getPuntoId() { return puntoId; }
    public void setPuntoId(Integer puntoId) { this.puntoId = puntoId; }
    public Long getMedicionId() { return medicionId; }
    public void setMedicionId(Long medicionId) { this.medicionId = medicionId; }
    public EstadoCloro getGravedad() { return gravedad; }
    public void setGravedad(EstadoCloro gravedad) { this.gravedad = gravedad; }
    public TipoDesviacion getTipo() { return tipo; }
    public void setTipo(TipoDesviacion tipo) { this.tipo = tipo; }
    public Long getFechaMillis() { return fechaMillis; }
    public void setFechaMillis(Long fechaMillis) { this.fechaMillis = fechaMillis; }
    public Boolean getAbierta() { return abierta; }
    public void setAbierta(Boolean abierta) { this.abierta = abierta; }
    public Long getCierreMillis() { return cierreMillis; }
    public void setCierreMillis(Long cierreMillis) { this.cierreMillis = cierreMillis; }
    public String getCerradaPor() { return cerradaPor; }
    public void setCerradaPor(String cerradaPor) { this.cerradaPor = cerradaPor; }
}
