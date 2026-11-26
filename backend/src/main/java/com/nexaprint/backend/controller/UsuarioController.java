package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.UsuarioUpdateRequest;
import com.nexaprint.backend.dto.response.UsuarioResponse;
import com.nexaprint.backend.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService service;
    /**
     * Consulta el perfil actual en Usuario mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/me")
    public UsuarioResponse me() { return service.me(); }
    /**
     * Consulta Usuario mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping
    public List<UsuarioResponse> listar() { return service.listar(); }
    /**
     * Consulta operadores activos en Usuario mediante el servicio correspondiente.
     *
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/operadores")
    public List<UsuarioResponse> operadores() { return service.operadores(); }
    /**
     * Actualiza Usuario mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return service.actualizar(id, request);
    }
    /**
     * Elimina o desactiva Usuario mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

