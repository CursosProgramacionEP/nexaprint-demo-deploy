package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.InsumoRequest;
import com.nexaprint.backend.dto.request.MovimientoRequest;
import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.repository.InsumoRepository;
import com.nexaprint.backend.service.MovimientoService;
import com.nexaprint.backend.service.impl.InsumoServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsumoServiceNegocioTest {
    InsumoRepository insumos;
    MovimientoService movimientos;
    InsumoServiceImpl servicio;
    Insumo resina;

    @BeforeEach
    void preparar() {
        insumos = mock(InsumoRepository.class);
        movimientos = mock(MovimientoService.class);
        servicio = new InsumoServiceImpl(insumos, movimientos);
        resina = Insumo.builder().id(1L).nombre("Resina").categoria(CategoriaInsumo.RESINA)
            .unidadMedida(UnidadMedida.MILILITROS).stockActual(100d).stockMinimo(20d)
            .capacidadMaxima(1000d).estado(EstadoInsumo.DISPONIBLE).build();
    }

    @ParameterizedTest(name = "Movimiento {0}: saldo {1}, estado {2}")
    @CsvSource({"-80, 20, STOCK_BAJO", "-100, 0, SIN_STOCK", "900, 1000, DISPONIBLE"})
    void entradaOSalidaRespetaLosLimitesYDejaTrazabilidad(double cantidad, double saldo, String estado) {
        when(insumos.bloquearPorId(1L)).thenReturn(Optional.of(resina));
        when(insumos.save(resina)).thenReturn(resina);
        var resultado = servicio.mover(1L, new MovimientoRequest(cantidad, "Produccion o reposicion"));
        assertEquals(saldo, resultado.getStockActual());
        assertEquals(estado, resultado.getEstado());
        verify(movimientos).registrar(resina, 100d, saldo,
            cantidad > 0 ? "ENTRADA" : "SALIDA", "Produccion o reposicion");
    }

    @ParameterizedTest(name = "No se acepta el movimiento {0}")
    @ValueSource(doubles = {-101, 901, 0, Double.NaN, Double.POSITIVE_INFINITY})
    void movimientoInvalidoNoModificaElStockNiElHistorial(double cantidad) {
        lenient().when(insumos.bloquearPorId(1L)).thenReturn(Optional.of(resina));
        assertThrows(IllegalArgumentException.class,
            () -> servicio.mover(1L, new MovimientoRequest(cantidad, "Movimiento rechazado")));
        assertEquals(100d, resina.getStockActual());
        verify(insumos, never()).save(any());
        verifyNoInteractions(movimientos);
    }

    @ParameterizedTest
    @CsvSource({"-1, 20, 100", "101, 20, 100", "10, 101, 100", "10, -1, 100"})
    void noSeRegistraUnInsumoConCantidadesFueraDeCapacidad(double stock, double minimo, double capacidad) {
        var solicitud = new InsumoRequest();
        solicitud.setNombre("Resina");
        solicitud.setStockActual(stock);
        solicitud.setStockMinimo(minimo);
        solicitud.setCapacidadMaxima(capacidad);
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(solicitud));
        verifyNoInteractions(insumos, movimientos);
    }
}
