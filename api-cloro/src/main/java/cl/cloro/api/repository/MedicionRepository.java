package cl.cloro.api.repository;

import cl.cloro.api.model.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {

    // WHERE fechaMillis > ? ORDER BY fechaMillis ASC
    List<Medicion> findByFechaMillisGreaterThanOrderByFechaMillisAsc(Long desde);

    // La medición más reciente de un punto: WHERE puntoId = ? ORDER BY fechaMillis DESC LIMIT 1
    Optional<Medicion> findFirstByPuntoIdOrderByFechaMillisDesc(Integer puntoId);

    // Para no duplicar una medición si la app reintenta el envío
    Optional<Medicion> findFirstByPuntoIdAndFechaMillisAndRegistradoPor(
            Integer puntoId, Long fechaMillis, String registradoPor);

    // Todas las mediciones de un punto, de la más nueva a la más antigua
    List<Medicion> findByPuntoIdOrderByFechaMillisDesc(Integer puntoId);
}
