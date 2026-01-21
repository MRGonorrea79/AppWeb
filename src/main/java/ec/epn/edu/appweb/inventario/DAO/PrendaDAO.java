package ec.epn.edu.appweb.inventario.DAO;

import ec.epn.edu.appweb.inventario.modelo.Prenda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrendaDAO extends JpaRepository<Prenda, Long> {

    /* =========================
       MÉTODOS DERIVADOS JPA
       ========================= */

    List<Prenda> findByTipoPrendaId(Long tipoPrendaId);

    List<Prenda> findByNombreContainingIgnoreCase(String nombre);

    List<Prenda> findByTalla(String talla);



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

