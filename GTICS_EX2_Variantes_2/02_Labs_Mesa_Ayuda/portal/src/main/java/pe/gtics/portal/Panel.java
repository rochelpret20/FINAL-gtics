package pe.gtics.portal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class Panel {
    @GetMapping({"/", "/panel"})
    String panel(Authentication usuario, Model model) {
        model.addAttribute("usuario", usuario.getName());
        model.addAttribute("tecnico", tecnico(usuario));
        return "panel";
    }

    static boolean tecnico(Authentication usuario) {
        return usuario.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO"));
    }
}
