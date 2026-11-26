package com.nexaprint.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Evidencia del material utilizado, independiente de futuras ediciones del catálogo. */
@Entity
@Table(name = "consumos_trabajo", indexes = @Index(name = "idx_consumo_trabajo_fecha", columnList = "trabajo_id,fecha"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ConsumoTrabajo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Identificadores y nombres históricos: las bajas no eliminan esta evidencia.
    @Column(name = "trabajo_id", nullable = false, updatable = false)
    private Long trabajoId;
    @Column(nullable = false, updatable = false)
    private String tituloTrabajo;
    @Column(nullable = false, updatable = false)
    private Long insumoId;
    @Column(nullable = false, updatable = false)
    private String nombreInsumo;
    @Column(nullable = false, updatable = false)
    private String unidadMedida;
    @Column(nullable = false, precision = 16, scale = 4, updatable = false)
    private BigDecimal cantidad;
    @Column(precision = 19, scale = 4, updatable = false)
    private BigDecimal costoUnitario;
    @Column(nullable = false, unique = true, updatable = false)
    private Long movimientoId;
    @Column(nullable = false, updatable = false)
    private Long usuarioId;
    @Column(nullable = false, updatable = false)
    private String nombreUsuario;
    @Column(nullable = false, length = 500, updatable = false)
    private String motivo;
    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;
}
