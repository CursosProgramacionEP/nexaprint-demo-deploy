package com.nexaprint.backend.dto.request;

import com.nexaprint.backend.enums.CategoriaInsumo;
import com.nexaprint.backend.enums.UnidadMedida;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class InsumoRequest {

    @jakarta.validation.constraints.DecimalMin(value = "0", message = "El costo no puede ser negativo")
    @jakarta.validation.constraints.Digits(integer = 15, fraction = 4, message = "El costo admite hasta cuatro decimales")
    private java.math.BigDecimal costoUnitario;

    @NotBlank(message = "El nombre del insumo es obligatorio")
    private String nombre;

    @NotNull(message = "La categoría es obligatoria")
    private CategoriaInsumo categoria;

    @NotNull(message = "La unidad de medida es obligatoria")
    private UnidadMedida unidadMedida;

    @NotNull(message = "El stock inicial es obligatorio")
    @PositiveOrZero(message = "El stock inicial no puede ser negativo")
    private Double stockActual;

    @NotNull(message = "El stock mínimo es obligatorio")
    @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
    private Double stockMinimo;

    @NotNull(message = "La capacidad máxima es obligatoria")
    @PositiveOrZero(message = "La capacidad máxima no puede ser negativa")
    private Double capacidadMaxima;
}
