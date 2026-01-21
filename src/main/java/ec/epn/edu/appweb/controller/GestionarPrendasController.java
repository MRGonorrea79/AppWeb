package ec.epn.edu.appweb.controller;

import ec.epn.edu.appweb.inventario.DAO.PrendaDAO;
import ec.epn.edu.appweb.inventario.DAO.TipoPrendaDAO;
import ec.epn.edu.appweb.inventario.modelo.Prenda;
import ec.epn.edu.appweb.inventario.modelo.TipoPrenda;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@Controller
public class GestionarPrendasController {

    private final PrendaDAO prendaDAO;
    private final TipoPrendaDAO tipoPrendaDAO;

    public GestionarPrendasController(PrendaDAO prendaDAO,
                                      TipoPrendaDAO tipoPrendaDAO) {
        this.prendaDAO = prendaDAO;
        this.tipoPrendaDAO = tipoPrendaDAO;
    }

    @GetMapping("/logout")
    public String cerrarSesion() {
        return "redirect:/login";
    }

    @GetMapping("/prendas")
    public String listar(Model model) {
        model.addAttribute("prendas", prendaDAO.findAll());
        model.addAttribute("tipoUrl", null);
        return "lista-prendas";
    }

    @GetMapping("/prendas/agregar")
    public String agregar(@RequestParam(required = false) String tipo,
                          @RequestParam(required = false) Long tipoPrendaId,
                          Model model) {
        model.addAttribute("prenda", new Prenda());
        model.addAttribute("tipos", tipoPrendaDAO.findAll());
        model.addAttribute("tipoOrigen", tipo);
        model.addAttribute("tipoPrendaId", tipoPrendaId);
        return "agregar-prenda";
    }

    @PostMapping("/prendas")
    public String guardar(@ModelAttribute Prenda prenda, @RequestParam(required = false) String tipo) {
        prendaDAO.save(prenda);

        // Redirigir a la lista filtrada si hay tipo, o a todas las prendas si no
        if (tipo != null && !tipo.isEmpty()) {
            return "redirect:/" + tipo + "?creado=true";
        }

        return "redirect:/prendas?creado=true";
    }

    @GetMapping("/prendas/editar/{id}")
    public String editar(@PathVariable Long id,
                         @RequestParam(required = false) String tipo,
                         @RequestParam(required = false) Long tipoPrendaId,
                         Model model) {
        model.addAttribute("prenda",
                prendaDAO.findById(id).orElse(null));
        model.addAttribute("tipos",
                tipoPrendaDAO.findAll());
        model.addAttribute("tipoOrigen", tipo);
        model.addAttribute("tipoPrendaId", tipoPrendaId);
        return "editar-prenda";
    }

    @PostMapping("/prendas/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @ModelAttribute Prenda prenda,
                             @RequestParam(required = false) String tipo,
                             @RequestParam(required = false) Long tipoPrendaId) {
        prenda.setId(id);
        prendaDAO.save(prenda);

        // Si hay tipo, redirigir a esa lista filtrada
        if (tipo != null && !tipo.isEmpty()) {
            return "redirect:/" + tipo + "?actualizado=true";
        }

        return "redirect:/prendas?actualizado=true";
    }

    @GetMapping("/prendas/eliminar/{id}")
    public String mostrarMensajeEliminacion(@PathVariable Long id,
                                             @RequestParam(required = false) String tipo,
                                             @RequestParam(required = false) Long tipoPrendaId,
                                             Model model) {
        Prenda prenda = prendaDAO.findById(id).orElse(null);
        model.addAttribute("prenda", prenda);
        model.addAttribute("tipoOrigen", tipo);
        model.addAttribute("tipoPrendaId", tipoPrendaId);

        return "eliminar-prenda";
    }

    @GetMapping("/prendas/eliminar/confirmar/{id}")
    public String eliminarPrenda(@PathVariable Long id,
                                  @RequestParam(required = false) String tipo,
                                  @RequestParam(required = false) Long tipoPrendaId) {

        Prenda prenda = prendaDAO.findById(id).orElse(null);
        String nombrePrenda = "desconocida";
        if (prenda != null) {
            nombrePrenda = prenda.getNombre();
            prendaDAO.eliminarPrenda(prenda);
        }

        if (tipo != null && !tipo.isEmpty()) {
            return "redirect:/" + tipo + "?eliminado=true";
        }

        return "redirect:/prendas?eliminado=true";
    }

    @GetMapping("/prendas/detalle/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        return prendaDAO.findById(id)
                .map(prenda -> {
                    model.addAttribute("prenda", prenda);
                    return "detalle-prenda";
                })
                .orElse("error");
    }

    @GetMapping("/confirmar")
    public String mostrarConfirmacion(@RequestParam(required = false) String tipo,
                                       @RequestParam(required = false) String accion,
                                       @RequestParam(required = false) String nombre,
                                       Model model) {
        model.addAttribute("tipoOrigen", tipo);
        model.addAttribute("accion", accion != null ? accion : "crear");
        model.addAttribute("nombreEntidad", nombre != null ? nombre : "prenda");
        model.addAttribute("tipoEntidad", "prenda");
        model.addAttribute("urlVolver", tipo != null ? "/" + tipo : "/prendas");
        return "confirmar-accion";
    }


    @GetMapping("/hoddies")
    public String listarHoodies(Model model) {
        List<Prenda> hoodies = prendaDAO.findByTipoPrendaId(4L);
        System.out.println("Hoodies encontrados: " + hoodies.size());
        model.addAttribute("prendas", hoodies);
        model.addAttribute("tipoPrendaNombre", "Hoodies");
        model.addAttribute("tipoUrl", "hoddies");
        model.addAttribute("tipoPrendaId", 4L);
        return "lista-prendas";
    }

    @GetMapping("/camisetas")
    public String listarCamisetas(Model model) {
        List<Prenda> camisetas = prendaDAO.findByTipoPrendaId(1L);
        System.out.println("Camisetas encontradas: " + camisetas.size());
        model.addAttribute("prendas", camisetas);
        model.addAttribute("tipoPrendaNombre", "Camisetas");
        model.addAttribute("tipoUrl", "camisetas");
        model.addAttribute("tipoPrendaId", 1L);
        return "lista-prendas";
    }

    @GetMapping("/gorras")
    public String listarGorras(Model model) {
        List<Prenda> gorras = prendaDAO.findByTipoPrendaId(2L);
        System.out.println("Gorras encontradas: " + gorras.size());
        model.addAttribute("prendas", gorras);
        model.addAttribute("tipoPrendaNombre", "Gorras");
        model.addAttribute("tipoUrl", "gorras");
        model.addAttribute("tipoPrendaId", 2L);
        return "lista-prendas";
    }

    @GetMapping("/pantalones")
    public String listarPantalones(Model model) {
        List<Prenda> pantalones = prendaDAO.findByTipoPrendaId(3L);
        System.out.println("Pantalones encontrados: " + pantalones.size());
        model.addAttribute("prendas", pantalones);
        model.addAttribute("tipoPrendaNombre", "Pantalones");
        model.addAttribute("tipoUrl", "pantalones");
        model.addAttribute("tipoPrendaId", 3L);
        return "lista-prendas";
    }

    @GetMapping("/prendas/{id}")
    public String detallePrenda(@PathVariable Long id, Model model) {
        return prendaDAO.findById(id)
                .map(prenda -> {
                    model.addAttribute("prenda", prenda);
                    return "detalle-prenda";
                })
                .orElse("error"); // Redirigir a una página de error si no se encuentra la prenda
    }

    @GetMapping("/prendas/filtrar/nombre")
    public String filtrarPrendaNombre(
            @RequestParam("nombre") String nombre,
            @RequestParam(required = false) String tipo,
            Model model) {

        List<Prenda> prendas = prendaDAO.obtenerPrendasNombre(nombre);
        model.addAttribute("prendas", prendas);
        model.addAttribute("tipoUrl", tipo);

        return "lista-prendas";
    }

    @GetMapping("/prendas/filtrar/talla")
    public String filtrarPrendaTalla(
            @RequestParam("talla") String talla,
            @RequestParam(required = false) String tipo,
            Model model) {

        List<Prenda> prendas = prendaDAO.obtenerPrendasTalla(talla);
        model.addAttribute("prendas", prendas);
        model.addAttribute("tipoUrl", tipo);

        return "lista-prendas";
    }




}
