package cl.cloro.api.controller;

import cl.cloro.api.model.Alerta;
import cl.cloro.api.service.AlertaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    // GET /api/alertas            -> todas
    // GET /api/alertas?abierta=true -> solo abiertas
    @GetMapping
    public List<Alerta> listar(@RequestParam(required = false) Boolean abierta) {
        return service.listar(abierta);
    }

    @GetMapping("/{id}")
    public Alerta buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Alerta crear(@Valid @RequestBody Alerta alerta) {
        return service.crear(alerta);
    }

    @PutMapping("/{id}")
    public Alerta actualizar(@PathVariable Long id, @Valid @RequestBody Alerta alerta) {
        return service.actualizar(id, alerta);
    }

    // PUT /api/alertas/4/cerrar?por=Catalina
    @PutMapping("/{id}/cerrar")
    public Alerta cerrar(@PathVariable Long id, @RequestParam String por) {
        return service.cerrar(id, por);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
