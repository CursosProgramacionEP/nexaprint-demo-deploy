package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.*;
import com.nexaprint.backend.exception.PasswordRecoveryException;
import com.nexaprint.backend.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/password")
@RequiredArgsConstructor
public class PasswordRecoveryController {
    private final PasswordRecoveryService service;
    private final PasswordRecoveryRateLimiter limiter;

    /**
     * Recibe el correo y devuelve una respuesta genérica tras solicitar instrucciones de recuperación.
     *
     * @param body cuerpo validado de la petición
     * @param request petición HTTP utilizada para conocer la ruta o la dirección remota
     * @return mensaje que no revela si la cuenta existe
     * @author Grupo 07
     */
    @PostMapping("/request")
    public Map<String, String> request(@Valid @RequestBody PasswordRecoveryRequest body, HttpServletRequest request) {
        limiter.check("request", request.getRemoteAddr());
        service.requestLink(body.email());
        return Map.of("mensaje", PasswordRecoveryService.REQUEST_MESSAGE);
    }

    /**
     * Comprueba el enlace sin consumirlo antes de mostrar el formulario de nueva contraseña.
     *
     * @param body cuerpo validado de la petición
     * @param request petición HTTP utilizada para conocer la ruta o la dirección remota
     * @return confirmación de vigencia del enlace
     * @author Grupo 07
     */
    @PostMapping("/validate")
    public Map<String, String> validate(@Valid @RequestBody PasswordTokenRequest body, HttpServletRequest request) {
        limiter.check("validate", request.getRemoteAddr());
        service.validateToken(body.token());
        return Map.of("mensaje", "Enlace válido.");
    }

    /**
     * Recibe el token y la nueva contraseña y solicita el restablecimiento de acceso.
     *
     * @param body cuerpo validado de la petición
     * @param request petición HTTP utilizada para conocer la ruta o la dirección remota
     * @return confirmación del cambio de contraseña
     * @author Grupo 07
     */
    @PostMapping("/reset")
    public Map<String, String> reset(@Valid @RequestBody PasswordResetRequest body, HttpServletRequest request) {
        limiter.check("reset", request.getRemoteAddr());
        service.reset(body);
        return Map.of("mensaje", "Contraseña actualizada. Inicie sesión nuevamente.");
    }

    /**
     * Transforma los errores de recuperación en respuestas HTTP con mensaje legible.
     *
     * @param error error de recuperación que se traducirá
     * @return respuesta con estado y mensaje de la excepción
     * @author Grupo 07
     */
    @ExceptionHandler(PasswordRecoveryException.class)
    public ResponseEntity<Map<String, String>> recoveryError(PasswordRecoveryException error) {
        return ResponseEntity.status(error.getStatus()).body(Map.of("mensaje", error.getMessage()));
    }
}
