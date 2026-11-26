package com.nexaprint.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_inventario")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class MovimientoInventario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // Keep snapshots even when an administrator removes an item.
    @Column(nullable = false)
    private Long insumoId;
    // Solo se informa para salidas asociadas a producción.
    private Long trabajoId;
    @Column(nullable = false)
    private String nombreInsumo;
    @Column(nullable = false)
    private Long usuarioId;
    @Column(nullable = false)
    private String nombreUsuario;
    @Column(nullable = false)
    private String tipo;
    @Column(nullable = false)
    private Double cantidad;
    @Column(nullable = false)
    private Double stockAnterior;
    @Column(nullable = false)
    private Double stockPosterior;
    @Column(nullable = false, length = 500)
    private String motivo;
    @Column(nullable = false)
    private LocalDateTime fecha;
}

