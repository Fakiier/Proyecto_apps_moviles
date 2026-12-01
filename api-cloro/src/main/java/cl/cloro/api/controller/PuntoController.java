package cl.cloro.api.controller;

import cl.cloro.api.model.Punto;
import cl.cloro.api.service.PuntoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// El Controller recibe las peticiones HTTP y llama al Service.
@RestController
@RequestMapping("/api/puntos")
public class PuntoController {

    private final PuntoService service;

    public PuntoController(PuntoService service) {
        this.service = service;
    }

    @GetMapping                                     // GET /api/puntos
    public List<Punto> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")                            // GET /api/puntos/3
    public Punto buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping                                    // POST /api/puntos
    @ResponseStatus(HttpStatus.CREATED)
    public Punto crear(@Valid @RequestBody Punto punto) {
        return service.crear(punto);
    }

    @PutMapping("/{id}")                            // PUT /api/puntos/3
    public Punto actualizar(@PathVariable Integer id, @Valid @RequestBody Punto punto) {
        return service.actualizar(id, punto);
    }

    @DeleteMapping("/{id}")                         // DELETE /api/puntos/3
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
