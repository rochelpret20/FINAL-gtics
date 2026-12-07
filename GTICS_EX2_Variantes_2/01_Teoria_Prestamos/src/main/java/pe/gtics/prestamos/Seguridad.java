package pe.gtics.prestamos;

import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
class Seguridad {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        var api = new AntPathRequestMatcher("/api/**");
        var ajax = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        var pagina = new LoginUrlAuthenticationEntryPoint("/login");
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/estilo.css", "/prestamos.js", "/webjars/**", "/error").permitAll()
            .requestMatchers("/prestamos/nuevo").hasRole("ALMACEN")
            .requestMatchers(HttpMethod.POST, "/api/prestamos", "/api/prestamos/*/devolucion")
                .hasRole("ALMACEN")
            .requestMatchers(HttpMethod.PUT, "/api/prestamos/*").hasRole("ALMACEN")
            .requestMatchers(HttpMethod.GET, "/", "/prestamos", "/api/**")
                .hasAnyRole("CONSULTA", "ALMACEN")
            .anyRequest().denyAll())
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, error) -> {
                if (api.matches(req)) ajax.commence(req, res, error);
                else pagina.commence(req, res, error);
            }))
            .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/prestamos", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean BCryptPasswordEncoder passwords() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(BCryptPasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("consultora").password(encoder.encode("consultora-local")).roles("CONSULTA").build(),
            User.withUsername("almacen").password(encoder.encode("almacen-local")).roles("ALMACEN").build());
    }
}
