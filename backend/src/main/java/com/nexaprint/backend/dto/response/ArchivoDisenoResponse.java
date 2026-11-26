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
public class ArchivoDisenoResponse {
    private Long id;
    private Long usuarioId;
    private String nombreUsuario;
    private String nombreArchivo;
    private String tipoArchivo;
    private String estadoRevision;
    private String resultadoRevision;
    private LocalDateTime fechaCarga;
}