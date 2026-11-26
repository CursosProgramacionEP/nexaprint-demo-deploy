package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.ConsumoTrabajoRequest;
import com.nexaprint.backend.dto.response.ConsumoTrabajoResponse;
import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.exception.*;
import com.nexaprint.backend.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.math.BigDecimal;
import java.util.List;

@Service @Validated @RequiredArgsConstructor
public class ConsumoTrabajoService {
    private final TrabajoRepository trabajos;
    private final InsumoRepository insumos;
    private final ConsumoTrabajoRepository consumos;
    private final MovimientoService movimientos;
    private final AccesoService acceso;

    /** Stock, movimiento y consumo se confirman o revierten en una sola transacción. */
    @Transactional
    public ConsumoTrabajoResponse registrar(Long trabajoId, @Valid ConsumoTrabajoRequest request) {
        // Mismo orden de bloqueo que producción: primero trabajo, después sus recursos.
        Trabajo trabajo = trabajos.bloquearPorId(trabajoId)
            .orElseThrow(() -> new ResourceNotFoundException("Trabajo no encontrado"));
        Usuario usuario = exigirAcceso(trabajo);
        if (trabajo.getEstado() != EstadoTrabajo.EN_PROCESO && trabajo.getEstado() != EstadoTrabajo.PAUSADO)
            throw new ConflictoException("Solo se registra consumo en trabajos en proceso o pausados");
        Insumo insumo = insumos.bloquearPorId(request.insumoId())
            .orElseThrow(() -> new ResourceNotFoundException("Insumo no encontrado"));
        BigDecimal anterior = BigDecimal.valueOf(insumo.getStockActual());
        BigDecimal posterior = anterior.subtract(request.cantidad());
        if (posterior.signum() < 0) throw new ConflictoException("Stock insuficiente para este consumo");
        if (Double.compare(anterior.doubleValue(), posterior.doubleValue()) == 0)
            throw new ConflictoException("La cantidad no puede representarse con la precisión del stock actual");
        insumo.setStockActual(posterior.doubleValue());
        insumo.calcularEstado();
        insumos.save(insumo);
        var movimiento = movimientos.registrarConsumo(insumo, anterior.doubleValue(), posterior.doubleValue(),
            trabajoId, request.motivo().trim());
        var consumo = ConsumoTrabajo.builder().trabajoId(trabajoId).tituloTrabajo(trabajo.getTitulo())
            .insumoId(insumo.getId()).nombreInsumo(insumo.getNombre()).unidadMedida(insumo.getUnidadMedida().name())
            .cantidad(request.cantidad()).costoUnitario(insumo.getCostoUnitario())
            .movimientoId(movimiento.getId()).usuarioId(usuario.getId()).nombreUsuario(usuario.getNombreCompleto())
            .motivo(request.motivo().trim()).fecha(movimiento.getFecha()).build();
        return ConsumoTrabajoResponse.desde(consumos.save(consumo));
    }

    @Transactional(readOnly = true)
    public List<ConsumoTrabajoResponse> listar(Long trabajoId) {
        Trabajo trabajo = trabajos.findById(trabajoId)
            .orElseThrow(() -> new ResourceNotFoundException("Trabajo no encontrado"));
        acceso.leer(trabajo);
        return consumos.findByTrabajoIdOrderByFechaDescIdDesc(trabajoId).stream()
            .map(ConsumoTrabajoResponse::desde).toList();
    }

    private Usuario exigirAcceso(Trabajo trabajo) {
        Usuario usuario = acceso.actual();
        if (usuario.getRol() == Rol.ADMIN) return usuario;
        if (usuario.getRol() == Rol.OPERADOR && trabajo.getOperador() != null
                && trabajo.getOperador().getId().equals(usuario.getId())) return usuario;
        throw new AccessDeniedException("Solo el administrador o el operador asignado puede registrar consumos");
    }
}
