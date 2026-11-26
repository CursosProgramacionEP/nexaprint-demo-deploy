package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.*;

public record PasswordTokenRequest(
    @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}", message = "El enlace no es válido") String token
) {}
