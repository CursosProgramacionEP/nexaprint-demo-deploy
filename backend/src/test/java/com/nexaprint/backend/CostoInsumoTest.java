package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.InsumoRequest;
import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.InsumoRepository;
import com.nexaprint.backend.service.MovimientoService;
import com.nexaprint.backend.service.impl.InsumoServiceImpl;
import jakarta.validation.Validation;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CostoInsumoTest {
    @Test void registrarUnPrecioPorGramoConservaElImporteExacto() {
        var repo = mock(InsumoRepository.class);
        when(repo.save(any())).thenAnswer(i -> { Insumo s = i.getArgument(0); s.calcularEstado(); return s; });
        var service = new InsumoServiceImpl(repo, mock(MovimientoService.class));
        var request = solicitud(); request.setCostoUnitario(new BigDecimal("0.1234"));
        assertEquals(new BigDecimal("0.1234"), service.crear(request).getCostoUnitario());
    }
    @Test void precioDesconocidoYCeroSonDatosDiferentes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator(); var request = solicitud();
            assertTrue(validator.validate(request).isEmpty());
            request.setCostoUnitario(BigDecimal.ZERO);
            assertTrue(validator.validate(request).isEmpty());
            request.setCostoUnitario(new BigDecimal("-0.01"));
            assertFalse(validator.validate(request).isEmpty());
            request.setCostoUnitario(new BigDecimal("0.00001"));
            assertFalse(validator.validate(request).isEmpty());
        }
    }
    private InsumoRequest solicitud() {
        var r = new InsumoRequest(); r.setNombre("PLA"); r.setCategoria(CategoriaInsumo.FILAMENTO);
        r.setUnidadMedida(UnidadMedida.GRAMOS); r.setStockActual(100d); r.setStockMinimo(10d); r.setCapacidadMaxima(1000d);
        return r;
    }
}
