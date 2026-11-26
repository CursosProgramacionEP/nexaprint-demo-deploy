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
public class TrabajoResponse {
    private Long id;
    private String titulo;
    private String causaFallo;
    private Long archivoId;
    private String nombreArchivo;
    private Long clienteId;
    private String nombreCliente;
    private Long operadorId;
    private String nombreOperador;
    private Long impresoraId;
    private String nombreImpresora;
    private String estado;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    private LocalDateTime fechaCreacion;
}
