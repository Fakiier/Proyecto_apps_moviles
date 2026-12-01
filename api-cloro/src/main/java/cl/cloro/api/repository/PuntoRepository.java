package cl.cloro.api.repository;

import cl.cloro.api.model.Punto;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository<Clase, TipoDelId> ya trae: findAll, findById, save, deleteById, existsById, count...
public interface PuntoRepository extends JpaRepository<Punto, Integer> {

    // Spring arma el SQL leyendo el nombre del método: WHERE codigo = ?
    boolean existsByCodigo(String codigo);
}
