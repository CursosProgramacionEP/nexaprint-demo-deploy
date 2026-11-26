package com.nexaprint.backend.dto.request;

import com.nexaprint.backend.enums.EstadoTrabajo;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambiarEstadoTrabajoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoTrabajo estado;

    @jakarta.validation.constraints.Size(max = 1000)
    private String causaFallo;
}
