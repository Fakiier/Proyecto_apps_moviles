package cl.cloro.api.config;

import cl.cloro.api.model.Punto;
import cl.cloro.api.repository.PuntoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Se ejecuta una vez al iniciar. Si la tabla "puntos" está vacía, carga los 12 puntos.
@Component
public class DatosIniciales implements CommandLineRunner {

    private final PuntoRepository repo;

    public DatosIniciales(PuntoRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) {
            return;     // ya hay datos, no se repiten
        }
        repo.saveAll(List.of(
                new Punto("GN-01", "Granja Norte", "Galpón 1", "Bebedero"),
                new Punto("GN-02", "Granja Norte", "Galpón 2", "Bebedero"),
                new Punto("GN-03", "Granja Norte", "Tanque principal", "Tanque"),
                new Punto("GN-04", "Granja Norte", "Línea de distribución", "Línea"),
                new Punto("GS-01", "Granja Sur", "Galpón 1", "Bebedero"),
                new Punto("GS-02", "Granja Sur", "Galpón 2", "Bebedero"),
                new Punto("GS-03", "Granja Sur", "Tanque principal", "Tanque"),
                new Punto("GS-04", "Granja Sur", "Línea de distribución", "Línea"),
                new Punto("GC-01", "Granja Centro", "Galpón 1", "Bebedero"),
                new Punto("GC-02", "Granja Centro", "Galpón 2", "Bebedero"),
                new Punto("GC-03", "Granja Centro", "Tanque principal", "Tanque"),
                new Punto("GC-04", "Granja Centro", "Línea de distribución", "Línea")
        ));
    }
}
