package cl.cloro.api.service;

import cl.cloro.api.model.Medicion;
import cl.cloro.api.model.Punto;
import cl.cloro.api.repository.MedicionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class MedicionService {

    private final MedicionRepository repo;
    private final PuntoService puntoService;

    public MedicionService(MedicionRepository repo, PuntoService puntoService) {
        this.repo = repo;
        this.puntoService = puntoService;
    }

    // Mediciones posteriores a "desde" (en milisegundos). Con 0 devuelve todas.
    public List<Medicion> desde(long desde) {
        return repo.findByFechaMillisGreaterThanOrderByFechaMillisAsc(desde);
    }

    // La última medición de cada punto
    public List<Medicion> ultimas() {
        List<Medicion> resultado = new ArrayList<>();
        for (Punto p : puntoService.listar()) {
            repo.findFirstByPuntoIdOrderByFechaMillisDesc(p.getId()).ifPresent(resultado::add);
        }
        return resultado;
    }

    public List<Medicion> porPunto(Integer puntoId) {
        puntoService.buscar(puntoId);
        return repo.findByPuntoIdOrderByFechaMillisDesc(puntoId);
    }

    public Medicion buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medición no encontrada"));
    }

    // Guarda la lista que sube la app. Si un reintento repite una medición, devuelve la que ya estaba.
    // @Transactional: si una falla, no se guarda ninguna.
    @Transactional
    public List<Medicion> registrar(List<Medicion> nuevas) {
        List<Medicion> resultado = new ArrayList<>();
        for (Medicion n : nuevas) {
            validar(n);
            Medicion guardada = repo.findFirstByPuntoIdAndFechaMillisAndRegistradoPor(
                            n.getPuntoId(), n.getFechaMillis(), n.getRegistradoPor())
                    .orElseGet(() -> {
                        n.setId(null);
                        return repo.save(n);
                    });
            resultado.add(guardada);
        }
        return resultado;
    }

    public Medicion actualizar(Long id, Medicion datos) {
        validar(datos);
        Medicion m = buscar(id);
        m.setPuntoId(datos.getPuntoId());
        m.setNivelCloro(datos.getNivelCloro());
        m.setFechaMillis(datos.getFechaMillis());
        m.setRegistradoPor(datos.getRegistradoPor());
        return repo.save(m);
    }

    public void eliminar(Long id) {
        buscar(id);
        repo.deleteById(id);
    }

    // Reglas de negocio: el punto debe existir y el nivel debe estar entre 0 y 10 ppm
    private void validar(Medicion m) {
        if (!puntoService.existe(m.getPuntoId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El punto no existe");
        }
        if (m.getNivelCloro() == null || m.getNivelCloro() < 0 || m.getNivelCloro() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel de cloro fuera de 0 a 10");
        }
        if (m.getFechaMillis() == null || m.getRegistradoPor() == null || m.getRegistradoPor().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Faltan datos de la medición");
        }
    }
}
