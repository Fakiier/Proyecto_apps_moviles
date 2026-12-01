package cl.cloro.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Una medición de cloro en un punto. El JSON que genera es el mismo que la app ya lee
// (MedicionRemota.kt): id, puntoId, nivelCloro, fechaMillis, registradoPor.
@Entity
@Table(name = "mediciones",
        // No se repite la misma medición (mismo punto, misma fecha, misma persona)
        uniqueConstraints = @UniqueConstraint(columnNames = {"puntoId", "fechaMillis", "registradoPor"}))
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Integer puntoId;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Double nivelCloro;      // ppm

    @NotNull
    private Long fechaMillis;       // fecha en milisegundos

    @NotBlank
    private String registradoPor;

    public Medicion() {}

    public Medicion(Integer puntoId, Double nivelCloro, Long fechaMillis, String registradoPor) {
        this.puntoId = puntoId;
        this.nivelCloro = nivelCloro;
        this.fechaMillis = fechaMillis;
        this.registradoPor = registradoPor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getPuntoId() { return puntoId; }
    public void setPuntoId(Integer puntoId) { this.puntoId = puntoId; }
    public Double getNivelCloro() { return nivelCloro; }
    public void setNivelCloro(Double nivelCloro) { this.nivelCloro = nivelCloro; }
    public Long getFechaMillis() { return fechaMillis; }
    public void setFechaMillis(Long fechaMillis) { this.fechaMillis = fechaMillis; }
    public String getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(String registradoPor) { this.registradoPor = registradoPor; }
}
