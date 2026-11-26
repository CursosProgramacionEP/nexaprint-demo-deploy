package com.nexaprint.backend;

import com.nexaprint.backend.dto.request.AsignarOperadorRequest;
import com.nexaprint.backend.dto.request.CambiarEstadoTrabajoRequest;
import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.exception.ConflictoException;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.service.AccesoService;
import com.nexaprint.backend.service.EventoProduccionService;
import com.nexaprint.backend.service.impl.TrabajoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HistorialProduccionTest {
    TrabajoRepository trabajos;
    ImpresoraRepository impresoras;
    UsuarioRepository usuarios;
    AccesoService acceso;
    EventoProduccionRepository repoEventos;
    List<EventoProduccion> guardados;
    TrabajoServiceImpl servicio;
    EventoProduccionService servicioEventos;
    Trabajo trabajo;
    Usuario admin, operadorA, operadorB;
    Impresora impresora;

    @BeforeEach
    void preparar() {
        trabajos = mock(TrabajoRepository.class);
        impresoras = mock(ImpresoraRepository.class);
        usuarios = mock(UsuarioRepository.class);
        acceso = mock(AccesoService.class);
        repoEventos = mock(EventoProduccionRepository.class);
        guardados = new ArrayList<>();
        when(repoEventos.save(any(EventoProduccion.class))).thenAnswer(inv -> {
            EventoProduccion e = inv.getArgument(0);
            e.setId((long) guardados.size() + 1);
            guardados.add(e);
            return e;
        });
        when(repoEventos.findByTrabajoIdOrderByFechaAscIdAsc(4L)).thenAnswer(inv -> List.copyOf(guardados));

        servicioEventos = new EventoProduccionService(repoEventos);
        servicio = new TrabajoServiceImpl(trabajos, usuarios, mock(ArchivoDisenoRepository.class),
            impresoras, acceso, servicioEventos);

        var cliente = Usuario.builder().id(1L).nombreCompleto("Cliente").rol(Rol.CLIENTE).activo(true).build();
        admin = Usuario.builder().id(9L).nombreCompleto("Admin Uno").rol(Rol.ADMIN).activo(true).build();
        operadorA = Usuario.builder().id(2L).nombreCompleto("Ana Operadora").rol(Rol.OPERADOR).activo(true).build();
        operadorB = Usuario.builder().id(5L).nombreCompleto("Beto Operador").rol(Rol.OPERADOR).activo(true).build();
        impresora = Impresora.builder().id(3L).nombre("Impresora del taller").estado(EstadoImpresora.OCUPADA).build();
        trabajo = Trabajo.builder().id(4L).titulo("Prototipo").cliente(cliente).operador(operadorA)
            .impresora(impresora).estado(EstadoTrabajo.PENDIENTE).build();

        when(trabajos.bloquearPorId(4L)).thenReturn(Optional.of(trabajo));
        when(acceso.actual()).thenReturn(admin);
        when(usuarios.findById(5L)).thenReturn(Optional.of(operadorB));
        when(impresoras.bloquearPorId(3L)).thenReturn(Optional.of(impresora));
    }

    CambiarEstadoTrabajoRequest cambio(EstadoTrabajo estado, String motivo) {
        var r = new CambiarEstadoTrabajoRequest();
        r.setEstado(estado);
        r.setCausaFallo(motivo);
        return r;
    }

    @Test
    void unaTransicionValidaGeneraElEventoCorrecto() {
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));

        assertEquals(1, guardados.size());
        var e = guardados.get(0);
        assertEquals(4L, e.getTrabajoId());
        assertEquals("Prototipo", e.getTituloTrabajo());
        assertEquals(AccionProduccion.CAMBIO_ESTADO, e.getAccion());
        assertEquals("PENDIENTE", e.getValorAnterior());
        assertEquals("EN_PROCESO", e.getValorNuevo());
        assertEquals(9L, e.getResponsableId());
        assertEquals("Admin Uno", e.getNombreResponsable());
        assertNotNull(e.getFecha());
    }

    @Test
    void unaTransicionRechazadaNoModificaElTrabajoNiGeneraEvento() {
        assertThrows(ConflictoException.class, () -> servicio.cambiarEstado(4L, cambio(EstadoTrabajo.TERMINADO, null)));

        assertEquals(EstadoTrabajo.PENDIENTE, trabajo.getEstado());
        assertNull(trabajo.getFechaHoraInicio());
        assertTrue(guardados.isEmpty());
        verify(repoEventos, never()).save(any());
    }

    @Test
    void reasignarUnOperadorConservaQuienEstabaAsignado() {
        var solicitud = new AsignarOperadorRequest();
        solicitud.setOperadorId(5L);
        servicio.asignarOperador(4L, solicitud);

        assertEquals(operadorB, trabajo.getOperador());
        assertEquals(1, guardados.size());
        var e = guardados.get(0);
        assertEquals(AccionProduccion.CAMBIO_OPERADOR, e.getAccion());
        assertEquals(2L, e.getAnteriorId());
        assertEquals("Ana Operadora", e.getValorAnterior());
        assertEquals(5L, e.getNuevoId());
        assertEquals("Beto Operador", e.getValorNuevo());
    }

    @Test
    void asignarElMismoOperadorNoGeneraEvento() {
        when(usuarios.findById(2L)).thenReturn(Optional.of(operadorA));
        var solicitud = new AsignarOperadorRequest();
        solicitud.setOperadorId(2L);
        servicio.asignarOperador(4L, solicitud);
        assertTrue(guardados.isEmpty());
    }

    @Test
    void variasPausasPermanecenConsultablesAunqueElTrabajoContinue() {
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.PAUSADO, "Falta de adhesion"));
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.PAUSADO, "Cambio de filamento"));
        servicio.cambiarEstado(4L, cambio(EstadoTrabajo.EN_PROCESO, null));

        var pausas = servicioEventos.listar(4L).stream()
            .filter(e -> "PAUSADO".equals(e.getValorNuevo())).toList();
        assertEquals(2, pausas.size());
        assertEquals("Falta de adhesion", pausas.get(0).getMotivo());
        assertEquals("Cambio de filamento", pausas.get(1).getMotivo());
        assertEquals(EstadoTrabajo.EN_PROCESO, trabajo.getEstado());
        assertEquals(5, servicioEventos.listar(4L).size());
    }

    @Test
    void losEventosConservanSuSignificadoAunqueCambienLosNombres() {
        var solicitud = new AsignarOperadorRequest();
        solicitud.setOperadorId(5L);
        servicio.asignarOperador(4L, solicitud);

        operadorA.setNombreCompleto("Otro Nombre");
        operadorB.setNombreCompleto("Nombre Nuevo");
        admin.setNombreCompleto("Admin Renombrado");
        impresora.setNombre("Impresora renombrada");

        var e = servicioEventos.listar(4L).get(0);
        assertEquals("Ana Operadora", e.getValorAnterior());
        assertEquals("Beto Operador", e.getValorNuevo());
        assertEquals("Admin Uno", e.getNombreResponsable());
        assertEquals(2L, e.getAnteriorId());
        assertEquals(5L, e.getNuevoId());
    }
}