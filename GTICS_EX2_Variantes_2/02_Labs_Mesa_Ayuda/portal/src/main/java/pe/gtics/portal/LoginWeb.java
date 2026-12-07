package pe.gtics.portal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class LoginWeb {
    @GetMapping("/login")
    String entrar() {
        return "login";
    }
}
