package cl.cloro.api.service;

import cl.cloro.api.model.Alerta;
import cl.cloro.api.repository.AlertaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AlertaService {

    private final AlertaRepository repo;
    private final PuntoService puntoService;

    public AlertaService(AlertaRepository repo, PuntoService puntoService) {
        this.repo = repo;
        this.puntoService = puntoService;
    }

    // abierta == null -> todas; true -> solo abiertas; false -> solo cerradas
    public List<Alerta> listar(Boolean abierta) {
        if (abierta == null) {
            return repo.findAll();
        }
        return repo.findByAbiertaOrderByFechaMillisDesc(abierta);
    }

    public Alerta buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta no encontrada"));
    }

    public Alerta crear(Alerta alerta) {
        if (!puntoService.existe(alerta.getPuntoId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El punto no existe");
        }
        alerta.setId(null);
        if (alerta.getAbierta() == null) {
            alerta.setAbierta(true);
        }
        return repo.save(alerta);
    }

    public Alerta actualizar(Long id, Alerta datos) {
        Alerta a = buscar(id);
        a.setPuntoId(datos.getPuntoId());
        a.setMedicionId(datos.getMedicionId());
        a.setGravedad(datos.getGravedad());
        a.setTipo(datos.getTipo());
        a.setFechaMillis(datos.getFechaMillis());
        a.setAbierta(datos.getAbierta());
        a.setCierreMillis(datos.getCierreMillis());
        a.setCerradaPor(datos.getCerradaPor());
        return repo.save(a);
    }

    // Cierra la alerta guardando quién y cuándo
    public Alerta cerrar(Long id, String cerradaPor) {
        Alerta a = buscar(id);
        a.setAbierta(false);
        a.setCerradaPor(cerradaPor);
        a.setCierreMillis(System.currentTimeMillis());
        return repo.save(a);
    }

    public void eliminar(Long id) {
        buscar(id);
        repo.deleteById(id);
    }
}
