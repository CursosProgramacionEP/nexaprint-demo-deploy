package com.nexaprint.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CostoMaterialResponse(
        Long id,
        String nombreInsumo,
        BigDecimal cantidad,
        String unidadMedida,
        BigDecimal costoUnitario,
        BigDecimal subtotal,
        String nombreUsuario,
        LocalDateTime fecha) {
}
