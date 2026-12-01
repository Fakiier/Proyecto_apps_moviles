package cl.cloro.api.controller;

import cl.cloro.api.model.AccionCorrectiva;
import cl.cloro.api.service.AccionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/acciones")
public class AccionController {

    private final AccionService service;

    public AccionController(AccionService service) {
        this.service = service;
    }

    // GET /api/acciones            -> todas
    // GET /api/acciones?alertaId=4 -> solo las de esa alerta
    @GetMapping
    public List<AccionCorrectiva> listar(@RequestParam(required = false) Long alertaId) {
        return service.listar(alertaId);
    }

    @GetMapping("/{id}")
    public AccionCorrectiva buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccionCorrectiva crear(@Valid @RequestBody AccionCorrectiva accion) {
        return service.crear(accion);
    }

    @PutMapping("/{id}")
    public AccionCorrectiva actualizar(@PathVariable Long id, @Valid @RequestBody AccionCorrectiva accion) {
        return service.actualizar(id, accion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
