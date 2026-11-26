package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.ImpresoraRequest;
import com.nexaprint.backend.dto.response.ImpresoraResponse;

import java.util.List;

public interface ImpresoraService {
    ImpresoraResponse crear(ImpresoraRequest request);
    List<ImpresoraResponse> listarTodas();
    ImpresoraResponse obtenerPorId(Long id);
    ImpresoraResponse actualizar(Long id, ImpresoraRequest request);
    void eliminar(Long id);
}
