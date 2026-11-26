package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.*;
import com.nexaprint.backend.dto.response.EventoProduccionResponse;
import com.nexaprint.backend.dto.response.TrabajoResponse;
import com.nexaprint.backend.service.TrabajoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/trabajos")
@RequiredArgsConstructor
public class TrabajoController {

    private final TrabajoService trabajoService;

    /**
     * Registra Trabajo mediante el servicio correspondiente.
     *
     * @param request datos validados de la operación
     * @param authentication identidad autenticada de la petición
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping
    public ResponseEntity<TrabajoResponse> crear(
            @Valid @RequestBody TrabajoRequest request,
            Authentication authentication
    ) {
        TrabajoResponse response = trabajoService.crear(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Consulta Trabajo mediante el servicio correspondiente.
     *
     * @param estado estado por el que se filtra
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping
    public ResponseEntity<List<TrabajoResponse>> listar(
            @RequestParam(required = false) String estado
    ) {
        List<TrabajoResponse> response = (estado != null)
                ? trabajoService.listarPorEstado(estado)
                : trabajoService.listarTodos();
        return ResponseEntity.ok(response);
    }

    /**
     * Consulta los registros de la sesión en Trabajo mediante el servicio correspondiente.
     *
     * @param authentication identidad autenticada de la petición
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/mios")
    public ResponseEntity<List<TrabajoResponse>> listarMios(Authentication authentication) {
        String rol = authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("CLIENTE");
        return ResponseEntity.ok(trabajoService.listarMisTrabajos(authentication.getName(), rol));
    }

    /**
     * Obtiene por identificador Trabajo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}")
    public ResponseEntity<TrabajoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(trabajoService.obtenerPorId(id));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<EventoProduccionResponse>> historial(@PathVariable Long id) {
        return ResponseEntity.ok(trabajoService.historial(id));
    }

    /**
     * Asigna un operador al recurso de Trabajo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}/operador")
    public ResponseEntity<TrabajoResponse> asignarOperador(
            @PathVariable Long id,
            @Valid @RequestBody AsignarOperadorRequest request
    ) {
        return ResponseEntity.ok(trabajoService.asignarOperador(id, request));
    }

    /**
     * Asigna una impresora al recurso de Trabajo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}/impresora")
    public ResponseEntity<TrabajoResponse> asignarImpresora(
            @PathVariable Long id,
            @Valid @RequestBody AsignarImpresoraRequest request
    ) {
        return ResponseEntity.ok(trabajoService.asignarImpresora(id, request));
    }

    /**
     * Cambia el estado del recurso de Trabajo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<TrabajoResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoTrabajoRequest request
    ) {
        return ResponseEntity.ok(trabajoService.cambiarEstado(id, request));
    }

    /**
     * Elimina o desactiva Trabajo mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        trabajoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}