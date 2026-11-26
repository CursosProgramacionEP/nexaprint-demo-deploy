package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.*;
import com.nexaprint.backend.dto.response.TrabajoResponse;
import com.nexaprint.backend.dto.response.EventoProduccionResponse;

import java.util.List;

public interface TrabajoService {
    TrabajoResponse crear(TrabajoRequest request, String emailCliente);
    List<TrabajoResponse> listarTodos();
    List<TrabajoResponse> listarPorEstado(String estado);
    List<TrabajoResponse> listarMisTrabajos(String email, String rol);
    TrabajoResponse obtenerPorId(Long id);
    TrabajoResponse asignarOperador(Long id, AsignarOperadorRequest request);
    TrabajoResponse asignarImpresora(Long id, AsignarImpresoraRequest request);
    TrabajoResponse cambiarEstado(Long id, CambiarEstadoTrabajoRequest request);
    List<EventoProduccionResponse> historial(Long id);
    void eliminar(Long id);
}
