package cl.duoc.catdog.config;

import cl.duoc.catdog.repository.UsuarioRepository;
import cl.duoc.catdog.security.JwtAuthFilter;
import cl.duoc.catdog.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Seguridad del backend (Spring Security + JWT).
 * - Sin sesiones en el servidor (STATELESS): cada petición trae su token.
 * - Rutas públicas: login, registro, refresh, ver productos/categorías, enviar contacto y Swagger.
 * - Todo lo demás exige token; los permisos por rol se revisan con @PreAuthorize en cada controlador.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String API = "/api/v1";

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, JwtService jwtService,
                                       UsuarioRepository usuarioRepository, ObjectMapper mapper) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // API sin cookies: el token va en la cabecera
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        // 401: no envió token o el token no sirve
                        .authenticationEntryPoint((request, response, ex) -> {
                            Object detalle = request.getAttribute(JwtAuthFilter.ATRIBUTO_ERROR);
                            escribirError(response, mapper, HttpServletResponse.SC_UNAUTHORIZED,
                                    detalle != null ? detalle.toString() : "Debes iniciar sesión");
                        })
                        // 403: tiene sesión pero su rol no alcanza
                        .accessDeniedHandler((request, response, ex) -> escribirError(response, mapper,
                                HttpServletResponse.SC_FORBIDDEN, "No tienes permisos para realizar esta acción")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(API + "/auth/login", API + "/auth/registro", API + "/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, API + "/productos/criticos").hasAnyRole("ADMINISTRADOR", "VENDEDOR")
                        .requestMatchers(HttpMethod.GET, API + "/productos", API + "/productos/**",
                                API + "/categorias", API + "/categorias/**").permitAll()
                        .requestMatchers(HttpMethod.POST, API + "/mensajes").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthFilter(jwtService, usuarioRepository),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** BCrypt: encripta las contraseñas con "sal", así dos claves iguales no se ven iguales. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** CORS: permite que el frontend (localhost:3000) llame a la API. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origenes}") String origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origenes.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private static void escribirError(HttpServletResponse response, ObjectMapper mapper, int estado, String mensaje)
            throws java.io.IOException {
        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getWriter(), Map.of("error", mensaje));
    }
}
