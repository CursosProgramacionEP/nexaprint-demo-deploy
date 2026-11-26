package com.nexaprint.backend.entity;

import com.nexaprint.backend.enums.EstadoRevision;
import com.nexaprint.backend.enums.TipoArchivo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "archivos_diseno")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArchivoDiseno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_archivo", nullable = false)
    private TipoArchivo tipoArchivo;

    @Column(name = "ruta_archivo", nullable = false)
    private String rutaArchivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_revision", nullable = false)
    private EstadoRevision estadoRevision;

    @Column(name = "resultado_revision", columnDefinition = "TEXT")
    private String resultadoRevision;

    @Column(name = "fecha_carga", nullable = false, updatable = false)
    private LocalDateTime fechaCarga;

    /**
     * Inicializa la fecha de creación y los valores por defecto antes de persistir la entidad.
     *
     * @author Grupo 07
     */
    @PrePersist
    protected void onCreate() {
        this.fechaCarga = LocalDateTime.now();
        this.estadoRevision = EstadoRevision.PENDIENTE;
    }
}