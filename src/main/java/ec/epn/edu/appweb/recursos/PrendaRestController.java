package ec.epn.edu.appweb.recursos;

import ec.epn.edu.appweb.inventario.DAO.PrendaDAO;
import ec.epn.edu.appweb.inventario.DAO.TipoPrendaDAO;
import ec.epn.edu.appweb.inventario.modelo.Prenda;
import ec.epn.edu.appweb.inventario.modelo.TipoPrenda;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller para operaciones CRUD de Prendas
 * Expone endpoints RESTful para consumo de servicios externos o aplicaciones frontend
 *
 * Base URL: /api/prendas
 */
@RestController
@RequestMapping("/api/prendas")
@CrossOrigin(origins = "*")
public class PrendaRestController {

    private final PrendaDAO prendaDAO;
    private final TipoPrendaDAO tipoPrendaDAO;

    public PrendaRestController(PrendaDAO prendaDAO, TipoPrendaDAO tipoPrendaDAO) {
        this.prendaDAO = prendaDAO;
        this.tipoPrendaDAO = tipoPrendaDAO;
    }

    /**
     * GET /api/prendas
     * Obtiene todas las prendas
     */
    @GetMapping
    public ResponseEntity<List<Prenda>> listarTodas() {
        List<Prenda> prendas = prendaDAO.findAll();
        return ResponseEntity.ok(prendas);
    }

    /**
     * GET /api/prendas/{id}
     * Obtiene una prenda por su ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Prenda> obtenerPorId(@PathVariable Long id) {
        Optional<Prenda> prenda = prendaDAO.findById(id);
        return prenda
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/prendas/tipo/{tipoPrendaId}
     * Obtiene prendas por tipo de prenda
     */
    @GetMapping("/tipo/{tipoPrendaId}")
    public ResponseEntity<List<Prenda>> obtenerPorTipo(@PathVariable Long tipoPrendaId) {
        List<Prenda> prendas = prendaDAO.findByTipoPrendaId(tipoPrendaId);
        return ResponseEntity.ok(prendas);
    }

    /**
     * GET /api/prendas/buscar/nombre?nombre={nombre}
     * Busca prendas por nombre (búsqueda parcial, case-insensitive)
     */
    @GetMapping("/buscar/nombre")
    public ResponseEntity<List<Prenda>> buscarPorNombre(@RequestParam String nombre) {
        List<Prenda> prendas = prendaDAO.obtenerPrendasNombre(nombre);
        return ResponseEntity.ok(prendas);
    }

    /**
     * GET /api/prendas/buscar/talla?talla={talla}
     * Busca prendas por talla
     */
    @GetMapping("/buscar/talla")
    public ResponseEntity<List<Prenda>> buscarPorTalla(@RequestParam String talla) {
        List<Prenda> prendas = prendaDAO.obtenerPrendasTalla(talla);
        return ResponseEntity.ok(prendas);
    }

    /**
     * POST /api/prendas
     * Crea una nueva prenda
     *
     * Body JSON ejemplo:
     * {
     *   "nombre": "Camiseta Nueva",
     *   "talla": "M",
     *   "precio": 29.99,
     *   "stock": 10,
     *   "imagenUrl": "https://example.com/imagen.jpg",
     *   "tipoPrendaId": 1
     * }
     */
    @PostMapping
    public ResponseEntity<Prenda> crear(@RequestBody PrendaRequest request) {
        // Buscar el tipo de prenda
        Optional<TipoPrenda> tipoPrendaOpt = tipoPrendaDAO.findById(request.getTipoPrendaId());
        if (tipoPrendaOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Prenda prenda = new Prenda();
        prenda.setNombre(request.getNombre());
        prenda.setTalla(request.getTalla());
        prenda.setPrecio(request.getPrecio());
        prenda.setStock(request.getStock());
        prenda.setImagenUrl(request.getImagenUrl());
        prenda.setTipoPrenda(tipoPrendaOpt.get());

        Prenda nuevaPrenda = prendaDAO.save(prenda);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaPrenda);
    }

    /**
     * PUT /api/prendas/{id}
     * Actualiza una prenda existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Prenda> actualizar(@PathVariable Long id, @RequestBody PrendaRequest request) {
        if (!prendaDAO.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Buscar el tipo de prenda
        Optional<TipoPrenda> tipoPrendaOpt = tipoPrendaDAO.findById(request.getTipoPrendaId());
        if (tipoPrendaOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Prenda prenda = prendaDAO.findById(id).get();
        prenda.setNombre(request.getNombre());
        prenda.setTalla(request.getTalla());
        prenda.setPrecio(request.getPrecio());
        prenda.setStock(request.getStock());
        prenda.setImagenUrl(request.getImagenUrl());
        prenda.setTipoPrenda(tipoPrendaOpt.get());

        Prenda prendaActualizada = prendaDAO.save(prenda);
        return ResponseEntity.ok(prendaActualizada);
    }

    /**
     * DELETE /api/prendas/{id}
     * Elimina una prenda por su ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Optional<Prenda> prenda = prendaDAO.findById(id);
        if (prenda.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        prendaDAO.eliminarPrenda(prenda.get());
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/prendas/{id}/stock
     * Actualiza el stock de una prenda
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Prenda> actualizarStock(@PathVariable Long id, @RequestParam Integer stock) {
        Optional<Prenda> prendaOpt = prendaDAO.findById(id);
        if (prendaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Prenda prenda = prendaOpt.get();
        prenda.setStock(stock);
        Prenda prendaActualizada = prendaDAO.save(prenda);
        return ResponseEntity.ok(prendaActualizada);
    }

    /**
     * GET /api/prendas/count
     * Obtiene el número total de prendas
     */
    @GetMapping("/count")
    public ResponseEntity<Long> contarPrendas() {
        long count = prendaDAO.count();
        return ResponseEntity.ok(count);
    }

    /**
     * GET /api/prendas/count/tipo/{tipoPrendaId}
     * Obtiene el número de prendas por tipo
     */
    @GetMapping("/count/tipo/{tipoPrendaId}")
    public ResponseEntity<Long> contarPorTipo(@PathVariable Long tipoPrendaId) {
        List<Prenda> prendas = prendaDAO.findByTipoPrendaId(tipoPrendaId);
        return ResponseEntity.ok((long) prendas.size());
    }

    /**
     * Clase interna para recibir peticiones POST/PUT
     */
    public static class PrendaRequest {
        private String nombre;
        private String talla;
        private Double precio;
        private Integer stock;
        private String imagenUrl;
        private Long tipoPrendaId;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getTalla() { return talla; }
        public void setTalla(String talla) { this.talla = talla; }

        public Double getPrecio() { return precio; }
        public void setPrecio(Double precio) { this.precio = precio; }

        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }

        public String getImagenUrl() { return imagenUrl; }
        public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

        public Long getTipoPrendaId() { return tipoPrendaId; }
        public void setTipoPrendaId(Long tipoPrendaId) { this.tipoPrendaId = tipoPrendaId; }
    }
}
