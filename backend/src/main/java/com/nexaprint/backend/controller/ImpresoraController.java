package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.ImpresoraRequest;
import com.nexaprint.backend.dto.response.ImpresoraResponse;
import com.nexaprint.backend.service.ImpresoraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/impresoras")
@RequiredArgsConstructor
public class ImpresoraController {

    private final ImpresoraService impresoraService;

    /**
     * Registra Impresora mediante el servicio correspondiente.
     *
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping
    public ResponseEntity<ImpresoraResponse> crear(@Valid @RequestBody ImpresoraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(impresoraService.crear(request));
    }

    /**
     * Consulta Impresora mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping
    public ResponseEntity<List<ImpresoraResponse>> listar() {
        return ResponseEntity.ok(impresoraService.listarTodas());
    }

    /**
     * Obtiene por identificador Impresora mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}")
    public ResponseEntity<ImpresoraResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(impresoraService.obtenerPorId(id));
    }

    /**
     * Actualiza Impresora mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}")
    public ResponseEntity<ImpresoraResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ImpresoraRequest request
    ) {
        return ResponseEntity.ok(impresoraService.actualizar(id, request));
    }

    /**
     * Elimina o desactiva Impresora mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        impresoraService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
