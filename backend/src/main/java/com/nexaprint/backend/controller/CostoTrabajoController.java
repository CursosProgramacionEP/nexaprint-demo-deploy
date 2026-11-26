package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.response.CostoTrabajoResponse;
import com.nexaprint.backend.service.CostoTrabajoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trabajos/{trabajoId}/costos-materiales")
public class CostoTrabajoController {

    private final CostoTrabajoService costos;

    @GetMapping
    public ResponseEntity<CostoTrabajoResponse> listar(@PathVariable Long trabajoId) {
        return ResponseEntity.ok(costos.listarDetalle(trabajoId));
    }
}
