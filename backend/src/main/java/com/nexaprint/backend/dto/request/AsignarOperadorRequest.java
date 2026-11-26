package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AsignarOperadorRequest {

    @NotNull(message = "El id del operador es obligatorio")
    private Long operadorId;
}
