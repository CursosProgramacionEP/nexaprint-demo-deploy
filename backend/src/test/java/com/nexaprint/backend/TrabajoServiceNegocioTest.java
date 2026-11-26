package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.CambiarEstadoTrabajoRequest;
import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.exception.ConflictoException;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.service.AccesoService;
import com.nexaprint.backend.service.EventoProduccionService;
import com.nexaprint.backend.service.impl.TrabajoServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrabajoServiceNegocioTest {
    TrabajoRepository trabajos;
    ImpresoraRepository impresoras;
    TrabajoServiceImpl servicio;
    Trabajo trabajo;
    Usuario operador;
    Impresora impresora;

    @BeforeEach
    void preparar() {
        trabajos = mock(TrabajoRepository.class);
        impresoras = mock(ImpresoraRepository.class);
        servicio = new TrabajoServiceImpl(trabajos, mock(UsuarioRepository.class),
            mock(ArchivoDisenoRepository.class), impresoras, mock(AccesoService.class),
            mock(EventoProduccionService.class));
        var cliente = Usuario.builder().id(1L).nombreCompleto("Cliente").rol(Rol.CLIENTE).activo(true).build();
        operador = Usuario.builder().id(2L).nombreCompleto("Operador").rol(Rol.OPERADOR).activo(true).build();
        impresora = Impresora.builder().id(3L).nombre("Impresora del taller").estado(EstadoImpresora.OCUPADA).build();
        trabajo = Trabajo.builder().id(4L).titulo("Prototipo").cliente(cliente).operador(operador)
            .impresora(impresora).estado(EstadoTrabajo.PENDIENTE).build();
        when(trabajos.bloquearPorId(4L)).thenReturn(Optional.of(trabajo));
    }

    CambiarEstadoTrabajoRequest cambio(EstadoTrabajo estado, String motivo) {
        var solicitud = new CambiarEstadoTrabajoRequest();
        solicitud.setEstado(estado);
        solicitud.setCausaFallo(motivo);
        return solicitud;
    }

    @ParameterizedTest
    @CsvSource({"false, true, true", "true, false, true", "true, true, false"})
    void iniciarExigeImpresoraYOperadorActivo(boolean tieneOperador, boolean tieneImpresora, boolean activo) {
        if (!tieneOperador) trabajo.setOperador(null);
        if (!tieneImpresora) trabajo.setImpresora(null);
        operador.setActivo(activo);
        assertThrows(ConflictoException.class,
            () -> servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null)));
        assertEquals(EstadoTrabajo.PENDIENTE, trabajo.getEstado());
        assertNull(trabajo.getFechaHoraInicio());
    }

    @ParameterizedTest
    @CsvSource({"PENDIENTE, TERMINADO", "EN_PROCESO, PENDIENTE", "PAUSADO, TERMINADO", "TERMINADO, EN_PROCESO"})
    void noSeSaltanEtapasNiSeReabreUnTrabajoTerminado(EstadoTrabajo actual, EstadoTrabajo destino) {
        trabajo.setEstado(actual);
        assertThrows(ConflictoException.class, () -> servicio.cambiarEstado(4L, cambio(destino, null)));
        assertEquals(actual, trabajo.getEstado());
        verify(trabajos, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void unaPausaSinMotivoNoInterrumpeElTrabajo(String motivo) {
        trabajo.setEstado(EstadoTrabajo.EN_PROCESO);
        assertThrows(IllegalArgumentException.class,
            () -> servicio.cambiarEstado(4L, cambio(EstadoTrabajo.PAUSADO, motivo)));
        assertEquals(EstadoTrabajo.EN_PROCESO, trabajo.getEstado());
    }

    @Test
    void pausaYReanudacionConservanElInicioYFinalizarLiberaLaImpresora() {
        when(impresoras.bloquearPorId(3L)).thenReturn(Optional.of(impresora));
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));
        var inicio = trabajo.getFechaHoraInicio();
        assertNotNull(inicio);
        assertNull(trabajo.getFechaHoraFin());

        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.PAUSADO, " Falta de adhesion "));
        assertEquals(EstadoTrabajo.PAUSADO, trabajo.getEstado());
        assertEquals("Falta de adhesion", trabajo.getCausaFallo());

        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));
        assertEquals(inicio, trabajo.getFechaHoraInicio());

        var resultado = servicio.cambiarEstado(4L, cambio(EstadoTrabajo.TERMINADO, null));
        assertEquals("TERMINADO", resultado.getEstado());
        assertNotNull(resultado.getFechaHoraFin());
        assertFalse(resultado.getFechaHoraFin().isBefore(inicio));
        assertEquals(EstadoImpresora.DISPONIBLE, impresora.getEstado());
    }
}
