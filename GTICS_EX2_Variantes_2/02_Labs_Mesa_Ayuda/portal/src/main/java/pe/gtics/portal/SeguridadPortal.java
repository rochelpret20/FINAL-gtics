package pe.gtics.portal;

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
class SeguridadPortal {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        var json = new AntPathRequestMatcher("/panel/incidencias/**");
        var html = new LoginUrlAuthenticationEntryPoint("/login");
        var api = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/estilo.css", "/mesa.js", "/webjars/**", "/error").permitAll()
            .requestMatchers(HttpMethod.PATCH, "/panel/incidencias/*/estado").hasRole("TECNICO")
            .requestMatchers(HttpMethod.POST, "/panel/incidencias").hasAnyRole("SOLICITANTE", "TECNICO")
            .requestMatchers(HttpMethod.GET, "/", "/panel", "/panel/incidencias", "/panel/incidencias/**")
                .hasAnyRole("SOLICITANTE", "TECNICO")
            .anyRequest().denyAll())
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
                if (json.matches(req)) api.commence(req, res, ex);
                else html.commence(req, res, ex);
            }))
            .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/panel", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(BCryptPasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("solicitante").password(encoder.encode("solicitante-local")).roles("SOLICITANTE").build(),
            User.withUsername("tecnico").password(encoder.encode("tecnico-local")).roles("TECNICO").build());
    }
}
