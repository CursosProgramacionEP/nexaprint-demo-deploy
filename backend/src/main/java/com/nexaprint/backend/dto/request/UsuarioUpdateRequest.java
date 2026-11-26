package com.nexaprint.backend.dto.request;

import com.nexaprint.backend.enums.Rol;
import jakarta.validation.constraints.*;
public record UsuarioUpdateRequest(
    @NotBlank @Size(max = 150) String nombreCompleto,
    @NotNull Rol rol,
    @NotNull Boolean activo
) {}

