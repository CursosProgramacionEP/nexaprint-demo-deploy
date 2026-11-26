package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.*;

public record PasswordResetRequest(
    @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "El enlace no es válido") String token,
    @NotBlank @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password
) {}
