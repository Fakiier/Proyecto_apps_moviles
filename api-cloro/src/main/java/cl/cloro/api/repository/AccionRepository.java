package cl.cloro.api.repository;

import cl.cloro.api.model.AccionCorrectiva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccionRepository extends JpaRepository<AccionCorrectiva, Long> {

    // Acciones de una alerta: WHERE alertaId = ?
    List<AccionCorrectiva> findByAlertaId(Long alertaId);
}
