package pe.gtics.mural;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
class Seguridad {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        var api = new AntPathRequestMatcher("/api/**");
        var sinSesionApi = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        var sinSesionWeb = new LoginUrlAuthenticationEntryPoint("/login");
        http.authorizeHttpRequests(reglas -> reglas
            .requestMatchers("/estilo.css", "/mural.js", "/error").permitAll()
            .requestMatchers("/posts/nuevo").hasRole("EDITOR")
            .requestMatchers(HttpMethod.POST, "/api/posts").hasRole("EDITOR")
            .requestMatchers(HttpMethod.PUT, "/api/posts/*").hasRole("EDITOR")
            .requestMatchers(HttpMethod.GET, "/", "/posts", "/api/posts", "/api/posts/detalle", "/api/csrf")
                .hasAnyRole("LECTOR", "EDITOR")
            .anyRequest().denyAll())
            .exceptionHandling(errores -> errores.authenticationEntryPoint((req, res, e) -> {
                if (api.matches(req)) {
                    sinSesionApi.commence(req, res, e);
                } else {
                    sinSesionWeb.commence(req, res, e);
                }
            }))
            .formLogin(login -> login.loginPage("/login").loginProcessingUrl("/login")
                .defaultSuccessUrl("/posts", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        // CSRF sigue activo para los formularios y para las escrituras de la API con sesión.
        return http.build();
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(BCryptPasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("lectora").password(encoder.encode("lectora-local")).roles("LECTOR").build(),
            User.withUsername("moderador").password(encoder.encode("moderador-local")).roles("EDITOR").build());
    }
}
