package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.InsumoRequest;
import com.nexaprint.backend.dto.response.InsumoResponse;

import java.util.List;

public interface InsumoService {
    InsumoResponse mover(Long id, com.nexaprint.backend.dto.request.MovimientoRequest request);
    InsumoResponse crear(InsumoRequest request);
    List<InsumoResponse> listarTodos();
    List<InsumoResponse> listarPorCategoria(String categoria);
    InsumoResponse obtenerPorId(Long id);
    InsumoResponse actualizar(Long id, InsumoRequest request);
    void eliminar(Long id);
    List<InsumoResponse> listarAlertas();
}
