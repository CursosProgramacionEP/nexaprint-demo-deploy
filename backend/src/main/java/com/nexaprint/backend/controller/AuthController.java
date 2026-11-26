package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.LoginRequest;
import com.nexaprint.backend.dto.request.RegisterRequest;
import com.nexaprint.backend.dto.response.AuthResponse;
import com.nexaprint.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registra una cuenta cliente en Auth mediante el servicio correspondiente.
     *
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Autentica la cuenta en Auth mediante el servicio correspondiente.
     *
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
