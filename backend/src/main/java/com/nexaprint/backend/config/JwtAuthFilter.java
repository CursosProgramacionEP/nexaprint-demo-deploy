package com.nexaprint.backend.config;

import com.nexaprint.backend.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    /**
     * Identifica las rutas públicas de autenticación y recuperación que no requieren validar un JWT.
     *
     * @param request petición HTTP utilizada para conocer la ruta o la dirección remota
     * @return true si la ruta debe omitir este filtro
     * @author Grupo 07
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().equals("/api/auth/login")
            || request.getServletPath().equals("/api/auth/register")
            || request.getServletPath().equals("/api/auth/password/request")
            || request.getServletPath().equals("/api/auth/password/validate")
            || request.getServletPath().equals("/api/auth/password/reset");
    }

    /**
     * Valida el JWT y carga rol y estado actuales desde la base; responde 401 ante una sesión inválida.
     *
     * @param request petición HTTP utilizada para conocer la ruta o la dirección remota
     * @param response respuesta HTTP que se escribirá
     * @param chain cadena de filtros restante
     * @throws ServletException si no puede completarse la operación
     * @throws IOException si no puede completarse la operación
     * @author Grupo 07
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String token = header.substring(7);
                String email = jwtUtil.extractEmail(token);
                var user = userDetailsService.loadUserByUsername(email);
                if (!user.isEnabled() || !jwtUtil.isTokenValid(token, user.getUsername())) {
                    SecurityErrors.write(response, 401, "Sesion invalida o cuenta desactivada");
                    return;
                }
                // Consultar permisos actuales para aplicar cambios de rol a tokens existentes.
                var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException | AuthenticationException ex) {
                SecurityContextHolder.clearContext();
                SecurityErrors.write(response, 401, "Sesion invalida o expirada");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}

