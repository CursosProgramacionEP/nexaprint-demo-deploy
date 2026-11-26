package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ConsumoTrabajoRequest(
    @NotNull @Positive Long insumoId,
    @NotNull @DecimalMin("0.0001") @Digits(integer = 12, fraction = 4) BigDecimal cantidad,
    @NotBlank @Size(max = 500) String motivo
) {}
