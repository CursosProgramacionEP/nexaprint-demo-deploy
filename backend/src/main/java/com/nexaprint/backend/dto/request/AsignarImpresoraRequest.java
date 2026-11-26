package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AsignarImpresoraRequest {

    @NotNull(message = "El id de la impresora es obligatorio")
    private Long impresoraId;
}
