package com.nexaprint.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventoProduccionResponse {
    private Long id;
    private Long trabajoId;
    private String tituloTrabajo;
    private String accion;
    private Long responsableId;
    private String nombreResponsable;
    private String valorAnterior;
    private String valorNuevo;
    private Long anteriorId;
    private Long nuevoId;
    private String motivo;
    private LocalDateTime fecha;
}