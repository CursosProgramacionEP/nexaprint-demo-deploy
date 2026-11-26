package com.nexaprint.backend.entity;

import com.nexaprint.backend.enums.CategoriaInsumo;
import com.nexaprint.backend.enums.EstadoInsumo;
import com.nexaprint.backend.enums.UnidadMedida;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "insumos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaInsumo categoria;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidad_medida", nullable = false)
    private UnidadMedida unidadMedida;

    @Column(name = "stock_actual", nullable = false)
    private Double stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private Double stockMinimo;

    @Column(name = "capacidad_maxima", nullable = false)
    private Double capacidadMaxima;

    // Soles por unidad de medida; null significa que el costo no fue informado.
    @Column(name = "costo_unitario", precision = 19, scale = 4)
    private BigDecimal costoUnitario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoInsumo estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    /**
     * Inicializa la fecha de creación y los valores por defecto antes de persistir la entidad.
     *
     * @author Grupo 07
     */
    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        calcularEstado();
    }

    /**
     * Actualiza la fecha de modificación antes de guardar los cambios de la entidad.
     *
     * @author Grupo 07
     */
    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
        calcularEstado();
    }

    /**
     * Calcula SIN_STOCK, STOCK_BAJO o DISPONIBLE comparando stock actual y mínimo.
     *
     * @author Grupo 07
     */
    public void calcularEstado() {
        if (this.stockActual <= 0) {
            this.estado = EstadoInsumo.SIN_STOCK;
        } else if (this.stockActual <= this.stockMinimo) {
            this.estado = EstadoInsumo.STOCK_BAJO;
        } else {
            this.estado = EstadoInsumo.DISPONIBLE;
        }
    }
}
