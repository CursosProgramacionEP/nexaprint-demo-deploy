package com.nexaprint.backend.entity;

import com.nexaprint.backend.enums.AccionProduccion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "eventos_produccion", indexes = @Index(name = "idx_evento_trabajo", columnList = "trabajo_id"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class EventoProduccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trabajo_id", nullable = false)
    private Long trabajoId;

    @Column(name = "titulo_trabajo", nullable = false)
    private String tituloTrabajo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccionProduccion accion;

    @Column(name = "responsable_id")
    private Long responsableId;

    @Column(name = "nombre_responsable")
    private String nombreResponsable;

    @Column(name = "valor_anterior", length = 255)
    private String valorAnterior;

    @Column(name = "valor_nuevo", length = 255)
    private String valorNuevo;

    @Column(name = "anterior_id")
    private Long anteriorId;

    @Column(name = "nuevo_id")
    private Long nuevoId;

    @Column(length = 1000)
    private String motivo;

    @Column(nullable = false)
    private LocalDateTime fecha;
}