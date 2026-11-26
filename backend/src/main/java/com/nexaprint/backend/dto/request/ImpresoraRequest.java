package com.nexaprint.backend.dto.request;

import com.nexaprint.backend.enums.TipoImpresora;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ImpresoraRequest {

    @NotBlank(message = "El nombre de la impresora es obligatorio")
    private String nombre;
    @jakarta.validation.constraints.Size(max = 255)
    private String modelo;
    @jakarta.validation.constraints.Size(max = 255)
    private String descripcion;
    private com.nexaprint.backend.enums.EstadoImpresora estado;

    @NotNull(message = "El tipo de impresora es obligatorio")
    private TipoImpresora tipo;
}
