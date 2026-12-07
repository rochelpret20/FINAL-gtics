package pe.gtics.prestamos;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class PrestamosWeb {
    private final ServicioPrestamos servicio;
    PrestamosWeb(ServicioPrestamos servicio) { this.servicio = servicio; }

    @GetMapping({"/", "/prestamos"})
    String panel(Model m, Authentication a) {
        m.addAttribute("almacen", a.getAuthorities().stream()
            .anyMatch(rol -> rol.getAuthority().equals("ROLE_ALMACEN")));
        m.addAttribute("usuario", a.getName());
        m.addAttribute("prestamos", servicio.listar(""));
        return "prestamos";
    }

    @GetMapping("/prestamos/nuevo")
    String formulario(Model m) {
        m.addAttribute("datos", new Datos.Alta("", "", "", null, null));
        return mostrar(m);
    }

    @PostMapping("/prestamos/nuevo")
    String guardar(@Valid @ModelAttribute("datos") Datos.Alta datos, BindingResult errores,
                   Model m, RedirectAttributes flash) {
        if (errores.hasErrors()) return mostrar(m);
        try {
            servicio.prestar(datos);
        } catch (ProblemaPrestamo e) {
            errores.rejectValue(e.campo, "dominio", e.getMessage());
            return mostrar(m);
        }
        flash.addFlashAttribute("aviso", "Préstamo registrado");
        return "redirect:/prestamos";
    }

    private String mostrar(Model m) {
        m.addAttribute("equipos", servicio.inventario());
        return "nuevo";
    }
}
