package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.*;
public record MovimientoRequest(@NotNull Double cantidad, @NotBlank @Size(max = 500) String motivo) {}

