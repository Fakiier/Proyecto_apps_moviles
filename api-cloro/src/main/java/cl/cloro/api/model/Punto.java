package cl.cloro.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

// se guarda como una tabla en MySQL.
@Entity
@Table(name = "puntos")
public class Punto {

    @Id                                                   // llave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT de MySQL
    private Integer id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String codigo;

    @NotBlank
    private String granja;

    @NotBlank
    private String nombre;

    @NotBlank
    private String tipo;


    public Punto() {}

    public Punto(String codigo, String granja, String nombre, String tipo) {
        this.codigo = codigo;
        this.granja = granja;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getGranja() { return granja; }
    public void setGranja(String granja) { this.granja = granja; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
