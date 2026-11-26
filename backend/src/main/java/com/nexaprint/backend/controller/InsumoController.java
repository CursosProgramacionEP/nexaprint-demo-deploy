package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.InsumoRequest;
import com.nexaprint.backend.dto.response.InsumoResponse;
import com.nexaprint.backend.service.InsumoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insumos")
@RequiredArgsConstructor
public class InsumoController {

    private final InsumoService insumoService;
    private final com.nexaprint.backend.service.MovimientoService movimientos;

    /**
     * Consulta el historial de movimientos en Insumo mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/movimientos")
    public java.util.List<com.nexaprint.backend.entity.MovimientoInventario> movimientos() {
        return movimientos.listar(null);
    }

    /**
     * Consulta el historial de movimientos en Insumo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}/movimientos")
    public java.util.List<com.nexaprint.backend.entity.MovimientoInventario> movimientos(@PathVariable Long id) {
        return movimientos.listar(id);
    }

    /**
     * Registra un movimiento de stock en Insumo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping("/{id}/movimientos")
    public InsumoResponse mover(@PathVariable Long id,
            @Valid @RequestBody com.nexaprint.backend.dto.request.MovimientoRequest request) {
        return insumoService.mover(id, request);
    }

    /**
     * Registra Insumo mediante el servicio correspondiente.
     *
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping
    public ResponseEntity<InsumoResponse> crear(@Valid @RequestBody InsumoRequest request) {
        InsumoResponse response = insumoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Consulta Insumo mediante el servicio correspondiente.
     *
     * @param categoria categoría del catálogo por la que se filtra
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping
    public ResponseEntity<List<InsumoResponse>> listar(
            @RequestParam(required = false) String categoria
    ) {
        List<InsumoResponse> response = (categoria != null)
                ? insumoService.listarPorCategoria(categoria)
                : insumoService.listarTodos();
        return ResponseEntity.ok(response);
    }

    /**
     * Consulta las alertas de stock de Insumo mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/alertas")
    public ResponseEntity<List<InsumoResponse>> listarAlertas() {
        return ResponseEntity.ok(insumoService.listarAlertas());
    }

    /**
     * Obtiene por identificador Insumo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}")
    public ResponseEntity<InsumoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(insumoService.obtenerPorId(id));
    }

    /**
     * Actualiza Insumo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}")
    public ResponseEntity<InsumoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody InsumoRequest request
    ) {
        return ResponseEntity.ok(insumoService.actualizar(id, request));
    }

    /**
     * Elimina o desactiva Insumo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        insumoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
