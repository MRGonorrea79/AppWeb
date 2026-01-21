package ec.epn.edu.appweb.inventario.DAO;

import ec.epn.edu.appweb.inventario.modelo.Prenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrendaDAO extends JpaRepository<Prenda, Long> {


    List<Prenda> findByNombreContainingIgnoreCase(String nombre);

    List<Prenda> findByTalla(String talla);

    List<Prenda> findByTipoPrendaId(Long tipoPrendaId);

    List<Prenda> findByNombreContainingIgnoreCaseAndTipoPrendaId(
            String nombre,
            Long tipoPrendaId
    );

    List<Prenda> findByTallaIgnoreCaseAndTipoPrendaId(
            String talla,
            Long tipoPrendaId
    );

    default List<Prenda> obtenerPrendasNombre(String nombre, Long tipoPrendaId) {
        return findByNombreContainingIgnoreCaseAndTipoPrendaId(nombre, tipoPrendaId);
    }

    default List<Prenda> obtenerPrendasTalla(String talla, Long tipoPrendaId) {
        return findByTallaIgnoreCaseAndTipoPrendaId(talla, tipoPrendaId);
    }

    default void eliminarPrenda(Prenda prenda) {
        delete(prenda);
    }

    default List<Prenda> obtenerPrendasNombre(String nombre) {
        return findByNombreContainingIgnoreCase(nombre);
    }

    default List<Prenda> obtenerPrendasTalla(String talla) {
        return findByTalla(talla);
    }
}

