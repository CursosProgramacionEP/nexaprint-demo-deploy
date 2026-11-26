package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.ConsumoTrabajoRequest;
import com.nexaprint.backend.dto.response.ConsumoTrabajoResponse;
import com.nexaprint.backend.service.ConsumoTrabajoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trabajos/{trabajoId}/consumos")
public class ConsumoTrabajoController {
    private final ConsumoTrabajoService consumos;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public ResponseEntity<ConsumoTrabajoResponse> registrar(@PathVariable Long trabajoId,
            @Valid @RequestBody ConsumoTrabajoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(consumos.registrar(trabajoId, request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<ConsumoTrabajoResponse> listar(@PathVariable Long trabajoId) {
        return consumos.listar(trabajoId);
    }
}
