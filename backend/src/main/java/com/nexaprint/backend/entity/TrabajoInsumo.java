package com.nexaprint.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "trabajos_insumos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrabajoInsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trabajo_id", nullable = false)
    private Trabajo trabajo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    @Column(name = "cantidad_consumida", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadConsumida;

    @Column(name = "costo_unitario_registrado", precision = 10, scale = 2)
    private BigDecimal costoUnitarioRegistrado;

    public BigDecimal calcularCosto() {
        if (costoUnitarioRegistrado == null) {
            return null;
        }
        return cantidadConsumida.multiply(costoUnitarioRegistrado);
    }
}