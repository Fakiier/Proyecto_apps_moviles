package cl.cloro.api.repository;

import cl.cloro.api.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {

    // WHERE abierta = ? ORDER BY fechaMillis DESC
    List<Alerta> findByAbiertaOrderByFechaMillisDesc(Boolean abierta);
}
