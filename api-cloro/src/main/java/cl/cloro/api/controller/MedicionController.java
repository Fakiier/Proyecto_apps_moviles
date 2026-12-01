package cl.cloro.api.controller;

import cl.cloro.api.model.Medicion;
import cl.cloro.api.service.MedicionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mediciones")
public class MedicionController {

    private final MedicionService service;

    public MedicionController(MedicionService service) {
        this.service = service;
    }

    // GET /api/mediciones?desde=0   (lo usa la app para sincronizar; 0 = todas)
    @GetMapping
    public List<Medicion> desde(@RequestParam(defaultValue = "0") long desde) {
        return service.desde(desde);
    }

    // GET /api/mediciones/ultimas   (última medición de cada punto)
    @GetMapping("/ultimas")
    public List<Medicion> ultimas() {
        return service.ultimas();
    }

    // GET /api/mediciones/punto/3   (historial de un punto)
    @GetMapping("/punto/{puntoId}")
    public List<Medicion> porPunto(@PathVariable Integer puntoId) {
        return service.porPunto(puntoId);
    }

    // GET /api/mediciones/15
    @GetMapping("/{id}")
    public Medicion buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    // POST /api/mediciones   (recibe una LISTA, así la app sube varias pendientes de una vez)
    @PostMapping
    public List<Medicion> registrar(@RequestBody List<Medicion> nuevas) {
        return service.registrar(nuevas);
    }

    // PUT /api/mediciones/15
    @PutMapping("/{id}")
    public Medicion actualizar(@PathVariable Long id, @Valid @RequestBody Medicion medicion) {
        return service.actualizar(id, medicion);
    }

    // DELETE /api/mediciones/15
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
