package com.nexaprint.backend.entity;

import com.nexaprint.backend.enums.EstadoImpresora;
import com.nexaprint.backend.enums.TipoImpresora;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "impresoras")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Impresora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;
    private String modelo;
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoImpresora tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoImpresora estado;

    /**
     * Inicializa la fecha de creación y los valores por defecto antes de persistir la entidad.
     *
     * @author Grupo 07
     */
    @PrePersist
    protected void onCreate() {
        if (this.estado == null) {
            this.estado = EstadoImpresora.DISPONIBLE;
        }
    }
}
