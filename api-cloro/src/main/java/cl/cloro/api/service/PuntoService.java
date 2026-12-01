package cl.cloro.api.service;

import cl.cloro.api.model.Punto;
import cl.cloro.api.repository.PuntoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// El Service tiene la lógica: valida, busca y guarda usando el Repository.
@Service
public class PuntoService {

    private final PuntoRepository repo;

    public PuntoService(PuntoRepository repo) {
        this.repo = repo;
    }

    public List<Punto> listar() {
        return repo.findAll();
    }

    public Punto buscar(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Punto no encontrado"));
    }

    public boolean existe(Integer id) {
        return id != null && repo.existsById(id);
    }

    public Punto crear(Punto punto) {
        if (repo.existsByCodigo(punto.getCodigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un punto con ese código");
        }
        punto.setId(null);          // el id lo pone MySQL
        return repo.save(punto);
    }

    public Punto actualizar(Integer id, Punto datos) {
        Punto punto = buscar(id);   // si no existe, lanza 404
        punto.setCodigo(datos.getCodigo());
        punto.setGranja(datos.getGranja());
        punto.setNombre(datos.getNombre());
        punto.setTipo(datos.getTipo());
        return repo.save(punto);
    }

    public void eliminar(Integer id) {
        buscar(id);
        repo.deleteById(id);
    }
}
