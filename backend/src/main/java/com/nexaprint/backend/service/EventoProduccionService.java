package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.response.EventoProduccionResponse;
import com.nexaprint.backend.entity.EventoProduccion;
import com.nexaprint.backend.entity.Trabajo;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.AccionProduccion;
import com.nexaprint.backend.repository.EventoProduccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoProduccionService {

    private final EventoProduccionRepository eventos;

    public void registrar(Trabajo trabajo, AccionProduccion accion, Usuario responsable,
                          String valorAnterior, Long anteriorId, String valorNuevo, Long nuevoId, String motivo) {
        eventos.save(EventoProduccion.builder()
                .trabajoId(trabajo.getId())
                .tituloTrabajo(trabajo.getTitulo())
                .accion(accion)
                .responsableId(responsable != null ? responsable.getId() : null)
                .nombreResponsable(responsable != null ? responsable.getNombreCompleto() : null)
                .valorAnterior(valorAnterior)
                .anteriorId(anteriorId)
                .valorNuevo(valorNuevo)
                .nuevoId(nuevoId)
                .motivo(motivo)
                .fecha(LocalDateTime.now())
                .build());
    }

    public List<EventoProduccionResponse> listar(Long trabajoId) {
        return eventos.findByTrabajoIdOrderByFechaAscIdAsc(trabajoId).stream().map(this::mapear).toList();
    }

    private EventoProduccionResponse mapear(EventoProduccion e) {
        return EventoProduccionResponse.builder()
                .id(e.getId()).trabajoId(e.getTrabajoId()).tituloTrabajo(e.getTituloTrabajo())
                .accion(e.getAccion().name())
                .responsableId(e.getResponsableId()).nombreResponsable(e.getNombreResponsable())
                .valorAnterior(e.getValorAnterior()).valorNuevo(e.getValorNuevo())
                .anteriorId(e.getAnteriorId()).nuevoId(e.getNuevoId())
                .motivo(e.getMotivo()).fecha(e.getFecha())
                .build();
    }
}