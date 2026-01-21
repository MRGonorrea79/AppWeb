package ec.epn.edu.appweb.inventario.DAO;

import ec.epn.edu.appweb.inventario.modelo.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProveedorDAO extends JpaRepository<Proveedor, Long> {

    /* =========================
       MÉTODOS DERIVADOS JPA
       ========================= */

    // Buscar proveedores por nombre (búsqueda parcial, no case sensitive)
    List<Proveedor> findByNombreContainingIgnoreCase(String nombre);

    /* =========================
       CONSULTAS JPQL PERSONALIZADAS
       ========================= */

    // Buscar proveedores que proveen un tipo específico de prenda usando JOIN en la relación Many-to-Many
    @Query("SELECT DISTINCT p FROM Proveedor p JOIN p.tiposPrenda t WHERE LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :tipo, '%'))")
    List<Proveedor> findByTipoPrenda(@Param("tipo") String tipo);

    /* =========================
       MÉTODOS POR DEFECTO
       ========================= */

    default void eliminarProveedor(Proveedor proveedor) {
        delete(proveedor);
    }

    default List<Proveedor> obtenerProveedoresPorNombre(String nombre) {
        return findByNombreContainingIgnoreCase(nombre);
    }

    default List<Proveedor> obtenerProveedoresPorTipoPrenda(String tipo) {
        return findByTipoPrenda(tipo);
    }
}
