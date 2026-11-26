package com.nexaprint.backend.service;

import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.repository.MovimientoInventarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoService {
    private final MovimientoInventarioRepository movimientos;
    private final AccesoService acceso;

    /**
     * Registra la variación de stock con identidad del usuario, fecha, cantidades anterior/posterior y motivo.
     *
     * @param insumo insumo al que corresponde la operación
     * @param anterior stock antes de la operación
     * @param posterior stock después de la operación
     * @param tipo ALTA, BAJA, AJUSTE, ENTRADA o SALIDA
     * @param motivo justificación de la variación
     * @author Grupo 07
     */
    public void registrar(Insumo insumo, double anterior, double posterior, String tipo, String motivo) {
        guardar(insumo, anterior, posterior, tipo, motivo, null);
    }

    public MovimientoInventario registrarConsumo(Insumo insumo, double anterior, double posterior,
            Long trabajoId, String motivo) {
        return guardar(insumo, anterior, posterior, "SALIDA", motivo, trabajoId);
    }

    private MovimientoInventario guardar(Insumo insumo, double anterior, double posterior,
            String tipo, String motivo, Long trabajoId) {
        Usuario u = acceso.actual();
        return movimientos.save(MovimientoInventario.builder().insumoId(insumo.getId()).trabajoId(trabajoId)
            .nombreInsumo(insumo.getNombre()).usuarioId(u.getId()).nombreUsuario(u.getNombreCompleto())
            .cantidad(posterior - anterior).stockAnterior(anterior).stockPosterior(posterior)
            .tipo(tipo).motivo(motivo).fecha(LocalDateTime.now()).build());
    }
    /**
     * Consulta el historial completo o el de un insumo, ordenado de más reciente a más antiguo.
     *
     * @param id identificador del insumo o null para consultar todo el historial
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    public List<MovimientoInventario> listar(Long id) {
        return id == null ? movimientos.findAllByOrderByFechaDescIdDesc()
            : movimientos.findByInsumoIdOrderByFechaDescIdDesc(id);
    }
}

