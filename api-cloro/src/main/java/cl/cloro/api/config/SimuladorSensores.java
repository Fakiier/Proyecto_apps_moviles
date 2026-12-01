package cl.cloro.api.config;

import cl.cloro.api.model.Medicion;
import cl.cloro.api.model.Punto;
import cl.cloro.api.repository.MedicionRepository;
import cl.cloro.api.repository.PuntoRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

// Simula sensores: cada "cloro.intervalo-ms" guarda una medición nueva por punto en MySQL.
// Se apaga con cloro.simulador.activo=false en application.properties.
@Component
@ConditionalOnProperty(name = "cloro.simulador.activo", havingValue = "true")
public class SimuladorSensores {

    private final PuntoRepository puntos;
    private final MedicionRepository mediciones;

    public SimuladorSensores(PuntoRepository puntos, MedicionRepository mediciones) {
        this.puntos = puntos;
        this.mediciones = mediciones;
    }

    @Scheduled(fixedRateString = "${cloro.intervalo-ms:60000}", initialDelay = 5000)
    public void generarCiclo() {
        long ahora = System.currentTimeMillis();
        ThreadLocalRandom azar = ThreadLocalRandom.current();
        for (Punto p : puntos.findAll()) {
            double nivel = 4.0 + azar.nextDouble(-1.5, 1.5);   // normalmente entre 2,5 y 5,5
            if (azar.nextInt(10) == 0) {
                nivel += azar.nextBoolean() ? 2.5 : -2.5;      // desviación ocasional
            }
            nivel = Math.round(Math.max(0.1, Math.min(9.9, nivel)) * 100.0) / 100.0;
            mediciones.save(new Medicion(p.getId(), nivel, ahora, "Sensor simulado"));
        }
    }
}
