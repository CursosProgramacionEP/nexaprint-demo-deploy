package com.nexaprint.backend;

import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.entity.TrabajoInsumo;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.service.CostoTrabajoService;
import com.nexaprint.backend.exception.AccesoDenegadoException;
import com.nexaprint.backend.exception.PrecioPendienteException;
import com.nexaprint.backend.repository.TrabajoInsumoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CostoTrabajoServiceTest {

    @Mock
    private TrabajoInsumoRepository trabajoInsumoRepository;

    @InjectMocks
    private CostoTrabajoService costoTrabajoService;

    private Usuario usuarioValido;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        usuarioValido = new Usuario();
    }

    @Test
    void testSumaCorrectaVariosMaterialesYCantidadDecimales() {
        Long trabajoId = 1L;
        Insumo insumo = new Insumo();

        TrabajoInsumo c1 = new TrabajoInsumo(1L, null, insumo, new BigDecimal("10.5"), new BigDecimal("1.50"));
        TrabajoInsumo c2 = new TrabajoInsumo(2L, null, insumo, new BigDecimal("2.3"), new BigDecimal("10.00"));
        
        when(trabajoInsumoRepository.findByTrabajoId(trabajoId)).thenReturn(List.of(c1, c2));

        BigDecimal resultado = costoTrabajoService.calcularCostoMateriales(trabajoId, usuarioValido);
        assertEquals(new BigDecimal("38.75"), resultado);
    }

    @Test
    void testCambioPosteriorPrecioNoAlteraCostoHistorico() {
        Long trabajoId = 1L;
        Insumo insumo = new Insumo();
        
        TrabajoInsumo cHistorico = new TrabajoInsumo(1L, null, insumo, new BigDecimal("2"), new BigDecimal("50.00"));
        when(trabajoInsumoRepository.findByTrabajoId(trabajoId)).thenReturn(List.of(cHistorico));

        BigDecimal resultado = costoTrabajoService.calcularCostoMateriales(trabajoId, usuarioValido);
        assertEquals(new BigDecimal("100.00"), resultado);
    }

    @Test
    void testTrabajoSinConsumosMuestraCero() {
        Long trabajoId = 2L;
        when(trabajoInsumoRepository.findByTrabajoId(trabajoId)).thenReturn(Collections.emptyList());

        BigDecimal resultado = costoTrabajoService.calcularCostoMateriales(trabajoId, usuarioValido);
        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void testPrecioDesconocidoSeIdentificaComoPendiente() {
        Long trabajoId = 1L;
        Insumo insumo = new Insumo();
        
        TrabajoInsumo cIncompleto = new TrabajoInsumo(1L, null, insumo, new BigDecimal("5"), null);
        when(trabajoInsumoRepository.findByTrabajoId(trabajoId)).thenReturn(List.of(cIncompleto));

        assertThrows(PrecioPendienteException.class, () -> {
            costoTrabajoService.calcularCostoMateriales(trabajoId, usuarioValido);
        });
    }

    @Test
    void testAccesoRespetaPermisosDefinidos() {
        Long trabajoId = 1L;
        assertThrows(AccesoDenegadoException.class, () -> {
            costoTrabajoService.calcularCostoMateriales(trabajoId, null);
        });
    }
}