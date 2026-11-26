package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.ConsumoTrabajoRequest;
import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.exception.*;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.service.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConsumoTrabajoNegocioTest {
    TrabajoRepository trabajos = mock(TrabajoRepository.class);
    InsumoRepository insumos = mock(InsumoRepository.class);
    ConsumoTrabajoRepository consumos = mock(ConsumoTrabajoRepository.class);
    MovimientoService movimientos = mock(MovimientoService.class);
    AccesoService acceso = mock(AccesoService.class);
    ConsumoTrabajoService service = new ConsumoTrabajoService(trabajos, insumos, consumos, movimientos, acceso);
    Usuario operador; Trabajo trabajo; Insumo insumo;
    @BeforeEach void preparar() {
        operador = Usuario.builder().id(2L).rol(Rol.OPERADOR).nombreCompleto("Operador").build();
        trabajo = Trabajo.builder().id(1L).titulo("Pieza").estado(EstadoTrabajo.EN_PROCESO).operador(operador).build();
        insumo = Insumo.builder().id(3L).nombre("PLA").unidadMedida(UnidadMedida.GRAMOS)
            .stockActual(100d).stockMinimo(20d).costoUnitario(new BigDecimal("0.1234")).build();
        when(trabajos.bloquearPorId(1L)).thenReturn(Optional.of(trabajo));
        when(acceso.actual()).thenReturn(Usuario.builder().id(9L).rol(Rol.ADMIN).nombreCompleto("Administrador").build());
    }
    ConsumoTrabajoRequest solicitud(String cantidad) { return new ConsumoTrabajoRequest(3L, new BigDecimal(cantidad), "Impresión"); }
    void material() { when(insumos.bloquearPorId(3L)).thenReturn(Optional.of(insumo)); }
    @Test void consumirTodoElSaldoDejaSinStockYConservaLaEvidencia() {
        material();
        when(movimientos.registrarConsumo(insumo, 100d, 0d, 1L, "Impresión"))
            .thenReturn(MovimientoInventario.builder().id(7L).fecha(LocalDateTime.now()).build());
        when(consumos.save(any())).thenAnswer(i -> i.getArgument(0));
        var resultado = service.registrar(1L, solicitud("100"));
        assertEquals(0d, insumo.getStockActual()); assertEquals(EstadoInsumo.SIN_STOCK, insumo.getEstado());
        assertEquals(new BigDecimal("0.1234"), resultado.costoUnitario());
        assertEquals(7L, resultado.movimientoId()); assertEquals(9L, resultado.usuarioId());
        insumo.setNombre("Nombre posterior"); insumo.setCostoUnitario(BigDecimal.TEN);
        assertEquals("PLA", resultado.nombreInsumo()); assertEquals(new BigDecimal("0.1234"), resultado.costoUnitario());
    }
    @Test void sinSaldoSuficienteNoSeGuardaNingunCambio() {
        material();
        assertThrows(ConflictoException.class, () -> service.registrar(1L, solicitud("100.0001")));
        assertEquals(100d, insumo.getStockActual()); verifyNoInteractions(movimientos, consumos);
        verify(insumos, never()).save(any());
    }
    @ParameterizedTest @EnumSource(value = EstadoTrabajo.class, names = {"PENDIENTE", "TERMINADO"})
    void fueraDeProduccionNoSePermiteConsumir(EstadoTrabajo estado) {
        trabajo.setEstado(estado);
        assertThrows(ConflictoException.class, () -> service.registrar(1L, solicitud("5")));
        verifyNoInteractions(insumos, movimientos, consumos);
    }
    @Test void unOperadorAjenoNoPuedeConsumirMaterial() {
        when(acceso.actual()).thenReturn(Usuario.builder().id(99L).rol(Rol.OPERADOR).build());
        assertThrows(AccessDeniedException.class, () -> service.registrar(1L, solicitud("5")));
        verifyNoInteractions(insumos, movimientos, consumos);
    }
    @Test void elOperadorAsignadoPuedeConsumirMaterial() {
        when(acceso.actual()).thenReturn(operador);
        material();
        when(movimientos.registrarConsumo(insumo, 100d, 95d, 1L, "Impresión"))
            .thenReturn(MovimientoInventario.builder().id(8L).fecha(LocalDateTime.now()).build());
        when(consumos.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals(operador.getId(), service.registrar(1L, solicitud("5")).usuarioId());
    }
    @Test void elClienteNoPuedeConsumirAunqueSeaPropietario() {
        when(acceso.actual()).thenReturn(Usuario.builder().id(5L).rol(Rol.CLIENTE).build());
        assertThrows(AccessDeniedException.class, () -> service.registrar(1L, solicitud("5")));
        verifyNoInteractions(insumos, movimientos, consumos);
    }
}
