package com.nexaprint.backend.dto.request;

import com.nexaprint.backend.enums.EstadoRevision;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarRevisionRequest {

    @NotNull(message = "El estado de revisión es obligatorio")
    private EstadoRevision estadoRevision;

    private String resultadoRevision;
}