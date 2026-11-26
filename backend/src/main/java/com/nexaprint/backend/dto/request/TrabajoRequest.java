package com.nexaprint.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TrabajoRequest {

    @NotBlank(message = "El título del trabajo es obligatorio")
    private String titulo;

    private Long archivoId;
    private Long clienteId;
}
