package ec.epn.edu.appweb.recursos;

import ec.epn.edu.appweb.inventario.DAO.ProveedorDAO;
import ec.epn.edu.appweb.inventario.DAO.TipoPrendaDAO;
import ec.epn.edu.appweb.inventario.modelo.Proveedor;
import ec.epn.edu.appweb.inventario.modelo.TipoPrenda;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * REST Controller para operaciones CRUD de Proveedores
 * Expone endpoints RESTful para consumo de servicios externos o aplicaciones frontend
 *
 * Base URL: /api/proveedores
 */
@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*")
public class ProveedorRestController {

    private final ProveedorDAO proveedorDAO;
    private final TipoPrendaDAO tipoPrendaDAO;

    public ProveedorRestController(ProveedorDAO proveedorDAO, TipoPrendaDAO tipoPrendaDAO) {
        this.proveedorDAO = proveedorDAO;
        this.tipoPrendaDAO = tipoPrendaDAO;
    }

    /**
     * GET /api/proveedores
     * Obtiene todos los proveedores
     */
    @GetMapping
    public ResponseEntity<List<Proveedor>> listarTodos() {
        List<Proveedor> proveedores = proveedorDAO.findAll();
        return ResponseEntity.ok(proveedores);
    }

    /**
     * GET /api/proveedores/{id}
     * Obtiene un proveedor por su ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Proveedor> obtenerPorId(@PathVariable Long id) {
        Optional<Proveedor> proveedor = proveedorDAO.findById(id);
        return proveedor
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/proveedores/buscar/nombre?nombre={nombre}
     * Busca proveedores por nombre (búsqueda parcial, case-insensitive)
     */
    @GetMapping("/buscar/nombre")
    public ResponseEntity<List<Proveedor>> buscarPorNombre(@RequestParam String nombre) {
        List<Proveedor> proveedores = proveedorDAO.findByNombreContainingIgnoreCase(nombre);
        return ResponseEntity.ok(proveedores);
    }

    /**
     * GET /api/proveedores/buscar/tipo?tipo={tipo}
     * Busca proveedores por tipo de prenda que proveen
     */
    @GetMapping("/buscar/tipo")
    public ResponseEntity<List<Proveedor>> buscarPorTipo(@RequestParam String tipo) {
        List<Proveedor> proveedores = proveedorDAO.findByTipoPrenda(tipo);
        return ResponseEntity.ok(proveedores);
    }

    /**
     * POST /api/proveedores
     * Crea un nuevo proveedor
     *
     * Body JSON ejemplo:
     * {
     *   "nombre": "Proveedor Nuevo",
     *   "contacto": "nuevo@email.com",
     *   "tiposPrendaIds": [1, 2]
     * }
     */
    @PostMapping
    public ResponseEntity<Proveedor> crear(@RequestBody ProveedorRequest request) {
        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(request.getNombre());
        proveedor.setContacto(request.getContacto());

        // Procesar los tipos de prenda
        if (request.getTiposPrendaIds() != null && !request.getTiposPrendaIds().isEmpty()) {
            for (Long tipoPrendaId : request.getTiposPrendaIds()) {
                tipoPrendaDAO.findById(tipoPrendaId).ifPresent(proveedor::addTipoPrenda);
            }
        }

        Proveedor nuevoProveedor = proveedorDAO.save(proveedor);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProveedor);
    }

    /**
     * PUT /api/proveedores/{id}
     * Actualiza un proveedor existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Proveedor> actualizar(@PathVariable Long id, @RequestBody ProveedorRequest request) {
        if (!proveedorDAO.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        Proveedor proveedor = proveedorDAO.findById(id).get();
        proveedor.setNombre(request.getNombre());
        proveedor.setContacto(request.getContacto());

        // Limpiar y actualizar tipos de prenda
        proveedor.getTiposPrenda().clear();
        if (request.getTiposPrendaIds() != null && !request.getTiposPrendaIds().isEmpty()) {
            for (Long tipoPrendaId : request.getTiposPrendaIds()) {
                tipoPrendaDAO.findById(tipoPrendaId).ifPresent(proveedor::addTipoPrenda);
            }
        }

        Proveedor proveedorActualizado = proveedorDAO.save(proveedor);
        return ResponseEntity.ok(proveedorActualizado);
    }

    /**
     * DELETE /api/proveedores/{id}
     * Elimina un proveedor por su ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Optional<Proveedor> proveedor = proveedorDAO.findById(id);
        if (proveedor.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        proveedorDAO.eliminarProveedor(proveedor.get());
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/proveedores/count
     * Obtiene el número total de proveedores
     */
    @GetMapping("/count")
    public ResponseEntity<Long> contarProveedores() {
        long count = proveedorDAO.count();
        return ResponseEntity.ok(count);
    }

    /**
     * Clase interna para recibir peticiones POST/PUT
     */
    public static class ProveedorRequest {
        private String nombre;
        private String contacto;
        private List<Long> tiposPrendaIds;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getContacto() { return contacto; }
        public void setContacto(String contacto) { this.contacto = contacto; }

        public List<Long> getTiposPrendaIds() { return tiposPrendaIds; }
        public void setTiposPrendaIds(List<Long> tiposPrendaIds) { this.tiposPrendaIds = tiposPrendaIds; }
    }
}
