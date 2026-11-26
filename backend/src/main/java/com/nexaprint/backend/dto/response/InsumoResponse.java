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
public class InsumoResponse {

    private Long id;
    private String nombre;
    private String categoria;
    private String unidadMedida;
    private Double stockActual;
    private Double stockMinimo;
    private Double capacidadMaxima;
    private java.math.BigDecimal costoUnitario;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
