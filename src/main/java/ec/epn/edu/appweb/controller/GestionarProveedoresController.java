package ec.epn.edu.appweb.controller;

import ec.epn.edu.appweb.inventario.DAO.ProveedorDAO;
import ec.epn.edu.appweb.inventario.DAO.TipoPrendaDAO;
import ec.epn.edu.appweb.inventario.modelo.Proveedor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/proveedores")
public class GestionarProveedoresController {

    private final ProveedorDAO proveedorDAO;
    private final TipoPrendaDAO tipoPrendaDAO;

    // Inyección de dependencias mediante constructor
    public GestionarProveedoresController(ProveedorDAO proveedorDAO, TipoPrendaDAO tipoPrendaDAO) {
        this.proveedorDAO = proveedorDAO;
        this.tipoPrendaDAO = tipoPrendaDAO;
    }

    /**
     * Lista todos los proveedores desde la base de datos
     * Mapeo: GET /proveedores
     */
    @GetMapping
    public String listarProveedores(Model model) {
        // Obtiene todos los proveedores de la base de datos usando el DAO
        model.addAttribute("proveedores", proveedorDAO.findAll());
        return "lista-proveedores";
    }

    /**
     * Muestra el formulario para agregar un nuevo proveedor
     * Mapeo: GET /proveedores/agregar
     */
    @GetMapping("/agregar")
    public String mostrarFormularioAgregar(Model model) {
        model.addAttribute("proveedor", new Proveedor());
        model.addAttribute("tiposPrenda", tipoPrendaDAO.findAll());
        return "agregar-proveedor";
    }

    /**
     * Guarda un nuevo proveedor en la base de datos
     * Mapeo: POST /proveedores
     */
    @PostMapping
    public String agregarProveedor(@ModelAttribute Proveedor proveedor,
                                    @RequestParam(value = "tiposPrendaIds", required = false) Long[] tiposPrendaIds) {
        // Limpiar la colección de tipos de prenda
        proveedor.getTiposPrenda().clear();

        // Agregar los tipos de prenda seleccionados usando ORM
        if (tiposPrendaIds != null) {
            for (Long tipoPrendaId : tiposPrendaIds) {
                tipoPrendaDAO.findById(tipoPrendaId).ifPresent(proveedor::addTipoPrenda);
            }
        }

        proveedorDAO.save(proveedor);
        return "redirect:/proveedores/confirmar?accion=crear&nombre=" + proveedor.getNombre();
    }

    /**
     * Muestra el formulario para editar un proveedor existente
     * Mapeo: GET /proveedores/editar/{id}
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Proveedor proveedor = proveedorDAO.findById(id).orElse(null);
        if (proveedor == null) {
            return "redirect:/proveedores";
        }
        model.addAttribute("proveedor", proveedor);
        model.addAttribute("tiposPrenda", tipoPrendaDAO.findAll());
        return "editar-proveedor";
    }

    /**
     * Actualiza los datos de un proveedor existente
     * Mapeo: POST /proveedores/actualizar/{id}
     */
    @PostMapping("/actualizar/{id}")
    public String editarDatos(@PathVariable Long id,
                               @ModelAttribute Proveedor proveedor,
                               @RequestParam(value = "tiposPrendaIds", required = false) Long[] tiposPrendaIds) {
        proveedor.setId(id);

        // Limpiar la colección de tipos de prenda
        proveedor.getTiposPrenda().clear();

        // Agregar los tipos de prenda seleccionados usando ORM
        if (tiposPrendaIds != null) {
            for (Long tipoPrendaId : tiposPrendaIds) {
                tipoPrendaDAO.findById(tipoPrendaId).ifPresent(proveedor::addTipoPrenda);
            }
        }

        proveedorDAO.save(proveedor);
        return "redirect:/proveedores/confirmar?accion=editar&nombre=" + proveedor.getNombre();
    }

    /**
     * Muestra una página de confirmación antes de eliminar un proveedor
     * Mapeo: GET /proveedores/eliminar/{id}
     */
    @GetMapping("/eliminar/{id}")
    public String mostrarConfirmacionEliminar(@PathVariable Long id, Model model) {
        Proveedor proveedor = proveedorDAO.findById(id).orElse(null);
        if (proveedor == null) {
            return "redirect:/proveedores";
        }
        model.addAttribute("proveedor", proveedor);
        return "eliminar-proveedor";
    }

    /**
     * Elimina un proveedor de la base de datos
     * Mapeo: GET /proveedores/eliminar/confirmar/{id}
     */
    @GetMapping("/eliminar/confirmar/{id}")
    public String eliminarProveedor(@PathVariable Long id) {
        Proveedor proveedor = proveedorDAO.findById(id).orElse(null);
        if (proveedor != null) {
            proveedorDAO.eliminarProveedor(proveedor);
        }
        return "redirect:/proveedores?eliminado=true";
    }

    /**
     * Filtra proveedores por nombre
     * Mapeo: GET /proveedores/filtrar/nombre
     */
    @GetMapping("/filtrar/nombre")
    public String filtrarPorNombre(@RequestParam String nombre, Model model) {
        model.addAttribute("proveedores", proveedorDAO.obtenerProveedoresPorNombre(nombre));
        return "lista-proveedores";
    }

    /**
     * Filtra proveedores por tipo de prenda
     * Mapeo: GET /proveedores/filtrar/tipo
     */
    @GetMapping("/filtrar/tipo")
    public String filtrarPorTipo(@RequestParam String tipo, Model model) {
        model.addAttribute("proveedores", proveedorDAO.obtenerProveedoresPorTipoPrenda(tipo));
        return "lista-proveedores";
    }

    /**
     * Muestra la página de confirmación de acción realizada
     * Mapeo: GET /proveedores/confirmar
     */
    @GetMapping("/confirmar")
    public String confirmarAccion(@RequestParam String accion, @RequestParam String nombre, Model model) {
        model.addAttribute("accion", accion);
        model.addAttribute("nombreEntidad", nombre);
        model.addAttribute("tipoEntidad", "proveedor");
        model.addAttribute("urlVolver", "/proveedores");
        return "confirmar-accion";
    }
}
