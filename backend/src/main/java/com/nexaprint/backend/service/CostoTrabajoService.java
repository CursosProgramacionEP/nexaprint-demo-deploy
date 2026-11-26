package com.nexaprint.backend.service;

import com.nexaprint.backend.entity.TrabajoInsumo;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.entity.ConsumoTrabajo;
import com.nexaprint.backend.exception.AccesoDenegadoException;
import com.nexaprint.backend.exception.PrecioPendienteException;
import com.nexaprint.backend.dto.response.CostoMaterialResponse;
import com.nexaprint.backend.dto.response.CostoTrabajoResponse;
import com.nexaprint.backend.repository.ConsumoTrabajoRepository;
import com.nexaprint.backend.repository.TrabajoRepository;
import com.nexaprint.backend.repository.TrabajoInsumoRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CostoTrabajoService {

    private final TrabajoInsumoRepository trabajoInsumoRepository;
    private final ConsumoTrabajoRepository consumoTrabajoRepository;
    private final TrabajoRepository trabajoRepository;
    private final AccesoService acceso;

    public CostoTrabajoService(TrabajoInsumoRepository trabajoInsumoRepository,
                               ConsumoTrabajoRepository consumoTrabajoRepository,
                               TrabajoRepository trabajoRepository,
                               AccesoService acceso) {
        this.trabajoInsumoRepository = trabajoInsumoRepository;
        this.consumoTrabajoRepository = consumoTrabajoRepository;
        this.trabajoRepository = trabajoRepository;
        this.acceso = acceso;
    }

    public BigDecimal calcularCostoMateriales(Long trabajoId, Usuario usuario) {
        // Control de permisos básico sobre el objeto usuario
        if (usuario == null) { 
            throw new AccesoDenegadoException("Usuario no autorizado para consultar costos.");
        }

        List<TrabajoInsumo> consumos = trabajoInsumoRepository.findByTrabajoId(trabajoId);

        // Si no hay consumos registrados, retorna Cero
        if (consumos.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal costoTotal = BigDecimal.ZERO;

        for (TrabajoInsumo consumo : consumos) {
            BigDecimal costoConsumo = consumo.calcularCosto();
            
            // Si el precio es desconocido (null), se lanza la excepción sin inventar costos
            if (costoConsumo == null) {
                throw new PrecioPendienteException("El trabajo contiene materiales con precio pendiente.");
            }
            
            costoTotal = costoTotal.add(costoConsumo);
        }

        return costoTotal.signum() == 0 ? BigDecimal.ZERO : costoTotal.setScale(2, RoundingMode.HALF_UP);
    }

    public CostoTrabajoResponse listarDetalle(Long trabajoId) {
        var trabajo = trabajoRepository.findById(trabajoId)
                .orElseThrow(() -> new com.nexaprint.backend.exception.ResourceNotFoundException("Trabajo no encontrado"));
        acceso.leer(trabajo);

        List<CostoMaterialResponse> materiales = consumoTrabajoRepository
                .findByTrabajoIdOrderByFechaDescIdDesc(trabajoId)
                .stream()
                .map(this::mapear)
                .toList();
        BigDecimal total = materiales.stream()
                .map(CostoMaterialResponse::subtotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        boolean pendiente = materiales.stream().anyMatch(material -> material.subtotal() == null);
        return new CostoTrabajoResponse(materiales, pendiente ? null : total.setScale(4, RoundingMode.HALF_UP));
    }

    private CostoMaterialResponse mapear(ConsumoTrabajo consumo) {
        BigDecimal subtotal = consumo.getCostoUnitario() == null
                ? null
                : consumo.getCantidad().multiply(consumo.getCostoUnitario()).setScale(4, RoundingMode.HALF_UP);
        return new CostoMaterialResponse(
                consumo.getId(),
                consumo.getNombreInsumo(),
                consumo.getCantidad(),
                consumo.getUnidadMedida(),
                consumo.getCostoUnitario(),
                subtotal,
                consumo.getNombreUsuario(),
                consumo.getFecha());
    }
}