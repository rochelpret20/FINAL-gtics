package pe.gtics.mural;

import java.security.Principal;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class MuralWeb {
    private final ServicioPosts servicio;
    private final Categorias categorias;

    MuralWeb(ServicioPosts servicio, Categorias categorias) {
        this.servicio = servicio;
        this.categorias = categorias;
    }

    @GetMapping({"/", "/posts"})
    String mural(Model model, Authentication usuario, @RequestParam(defaultValue = "") String titulo) {
        model.addAttribute("posts", servicio.listar(titulo.strip()));
        model.addAttribute("usuario", usuario.getName());
        model.addAttribute("editor", usuario.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_EDITOR")));
        return "mural";
    }

    @GetMapping("/posts/nuevo")
    String formulario(Model model) {
        model.addAttribute("datos", new DatosPost("", "", "", null));
        return cargarCategorias(model);
    }

    @PostMapping("/posts/nuevo")
    String guardar(@Valid @ModelAttribute("datos") DatosPost datos, BindingResult errores,
                   Model model, Principal usuario, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return cargarCategorias(model);
        }
        try {
            servicio.crear(datos, usuario.getName());
        } catch (ProblemaPost e) {
            errores.rejectValue(e.campo, "invalido", e.getMessage());
            return cargarCategorias(model);
        }
        flash.addFlashAttribute("aviso", "Publicación creada");
        return "redirect:/posts";
    }

    private String cargarCategorias(Model model) {
        model.addAttribute("categorias", categorias.findAllByOrderByNombreAsc());
        return "formulario";
    }
}
