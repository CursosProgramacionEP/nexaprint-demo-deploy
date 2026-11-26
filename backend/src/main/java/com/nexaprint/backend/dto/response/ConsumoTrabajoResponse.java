package com.nexaprint.backend.dto.response;

import com.nexaprint.backend.entity.ConsumoTrabajo;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConsumoTrabajoResponse(Long id, Long trabajoId, Long insumoId, String nombreInsumo,
    String unidadMedida, BigDecimal cantidad, BigDecimal costoUnitario, Long movimientoId,
    Long usuarioId, String nombreUsuario, String motivo, LocalDateTime fecha) {
    public static ConsumoTrabajoResponse desde(ConsumoTrabajo c) {
        return new ConsumoTrabajoResponse(c.getId(), c.getTrabajoId(), c.getInsumoId(), c.getNombreInsumo(),
            c.getUnidadMedida(), c.getCantidad(), c.getCostoUnitario(), c.getMovimientoId(),
            c.getUsuarioId(), c.getNombreUsuario(), c.getMotivo(), c.getFecha());
    }
}
