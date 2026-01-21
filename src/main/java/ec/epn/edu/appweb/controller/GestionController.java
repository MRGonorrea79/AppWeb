package ec.epn.edu.appweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GestionController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String usuario, @RequestParam String password) {
        // Por ahora, cualquier usuario/password funciona
        // Más adelante puedes agregar validación real
        return "redirect:/pantalla-inicial";
    }

    @GetMapping("/pantalla-inicial")
    public String mostrarPantallaInicial() {
        return "pantalla-inicial";
    }
    /*VER SI BORRAR*/
    @GetMapping("/dashboard")
    public String mostrarDashboard() {
        return "dashboard";
    }


    public void seleccionarGestionProveedores(){

    }
    public void seleccionarTipoPrenda(){

    }

}
