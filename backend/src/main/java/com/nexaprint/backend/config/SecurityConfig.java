package com.nexaprint.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    /**
     * Proporciona BCrypt para almacenar y comprobar contraseñas mediante hashes.
     *
     * @return codificador de contraseñas
     * @author Grupo 07
     */
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    /**
     * Configura autenticación de cuentas con los datos de usuario y BCrypt.
     *
     * @return proveedor de autenticación de la aplicación
     * @author Grupo 07
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        var provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Obtiene el administrador de autenticación utilizado por el inicio de sesión.
     *
     * @param config configuración de autenticación de Spring
     * @return administrador de autenticación configurado
     * @throws Exception si no puede completarse la operación
     * @author Grupo 07
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Permite los orígenes locales de Vite y expone el encabezado de descarga de archivos.
     *
     * @return configuración CORS para las rutas de la API
     * @author Grupo 07
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        var config = new CorsConfiguration();
        var origenes = new java.util.ArrayList<String>(List.of("http://localhost:5173", "http://127.0.0.1:5173",
            "http://localhost:4173", "http://127.0.0.1:4173"));
        // Dominio del frontend en producción (Vercel), sin "/" final; admite varios separados por comas
        String frontendUrl = System.getenv("FRONTEND_URL");
        if (frontendUrl != null && !frontendUrl.isBlank()) {
            for (String origen : frontendUrl.split(",")) {
                if (!origen.isBlank()) origenes.add(origen.trim());
            }
        }
        config.setAllowedOrigins(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Configura sesiones sin estado, rutas públicas, permisos por rol y filtro JWT.
     *
     * @param http constructor de la configuración de seguridad HTTP
     * @return cadena de filtros que protege las peticiones HTTP
     * @throws Exception si no puede completarse la operación
     * @author Grupo 07
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> SecurityErrors.write(res, 401, "Inicia sesion para continuar"))
                .accessDeniedHandler((req, res, ex) -> SecurityErrors.write(res, 403, "No tienes permiso para esta accion")))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register",
                    "/api/auth/password/request", "/api/auth/password/validate", "/api/auth/password/reset").permitAll()
                .requestMatchers("/api/usuarios/me").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/usuarios/operadores").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/insumos", "/api/insumos/**").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers(HttpMethod.POST, "/api/insumos/*/movimientos").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/api/insumos", "/api/insumos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/impresoras", "/api/impresoras/**").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/api/impresoras", "/api/impresoras/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/archivos/*/revision").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/api/archivos", "/api/archivos/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/trabajos/*/operador", "/api/trabajos/*/impresora").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/trabajos/*/estado").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers(HttpMethod.DELETE, "/api/trabajos/*").hasRole("ADMIN")
                .requestMatchers("/api/trabajos", "/api/trabajos/**").authenticated()
                .anyRequest().denyAll())
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}

