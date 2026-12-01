package cl.cloro.api.service;

import cl.cloro.api.model.AccionCorrectiva;
import cl.cloro.api.repository.AccionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AccionService {

    private final AccionRepository repo;
    private final AlertaService alertaService;

    public AccionService(AccionRepository repo, AlertaService alertaService) {
        this.repo = repo;
        this.alertaService = alertaService;
    }

    // alertaId == null -> todas; si viene, solo las de esa alerta
    public List<AccionCorrectiva> listar(Long alertaId) {
        if (alertaId == null) {
            return repo.findAll();
        }
        return repo.findByAlertaId(alertaId);
    }

    public AccionCorrectiva buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Acción no encontrada"));
    }

    public AccionCorrectiva crear(AccionCorrectiva accion) {
        alertaService.buscar(accion.getAlertaId());     // la alerta debe existir (si no, 404)
        accion.setId(null);
        return repo.save(accion);
    }

    public AccionCorrectiva actualizar(Long id, AccionCorrectiva datos) {
        AccionCorrectiva a = buscar(id);
        a.setAlertaId(datos.getAlertaId());
        a.setPuntoId(datos.getPuntoId());
        a.setMedicionId(datos.getMedicionId());
        a.setDescripcion(datos.getDescripcion());
        a.setResponsable(datos.getResponsable());
        a.setFecha(datos.getFecha());
        a.setEstado(datos.getEstado());
        a.setFotoUri(datos.getFotoUri());
        return repo.save(a);
    }

    public void eliminar(Long id) {
        buscar(id);
        repo.deleteById(id);
    }
}
