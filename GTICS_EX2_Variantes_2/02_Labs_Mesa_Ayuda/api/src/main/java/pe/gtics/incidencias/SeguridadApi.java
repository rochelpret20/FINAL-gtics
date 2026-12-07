package pe.gtics.incidencias;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SeguridadApi {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // API dedicada a un cliente Java de servidor. El portal web conserva su propia CSRF.
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/incidencias").hasAnyRole("REGISTRO", "TECNICO")
                .requestMatchers(HttpMethod.PATCH, "/api/incidencias/*/estado").hasRole("TECNICO")
                .requestMatchers(HttpMethod.GET, "/api/incidencias", "/api/incidencias/**")
                    .hasAnyRole("REGISTRO", "TECNICO")
                .anyRequest().denyAll())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService usuarios(BCryptPasswordEncoder encoder,
            @Value("${mesa.api.operador-clave}") String operador, @Value("${mesa.api.tecnico-clave}") String tecnico) {
        return new InMemoryUserDetailsManager(
            User.withUsername("operador-api").password(encoder.encode(operador)).roles("REGISTRO").build(),
            User.withUsername("tecnico-api").password(encoder.encode(tecnico)).roles("TECNICO").build());
    }
}
