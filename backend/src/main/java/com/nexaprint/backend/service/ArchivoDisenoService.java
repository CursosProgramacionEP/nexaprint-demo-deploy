package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.ActualizarRevisionRequest;
import com.nexaprint.backend.dto.response.ArchivoDisenoResponse;
import com.nexaprint.backend.enums.TipoArchivo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ArchivoDisenoService {
    ArchivoDisenoResponse subir(MultipartFile archivo, TipoArchivo tipo, String emailUsuario);
    List<ArchivoDisenoResponse> listarTodos();
    List<ArchivoDisenoResponse> listarPorUsuario(String emailUsuario);
    ArchivoDisenoResponse obtenerPorId(Long id);
    ArchivoDisenoResponse actualizarRevision(Long id, ActualizarRevisionRequest request);
    void eliminar(Long id);
    org.springframework.core.io.Resource descargar(Long id);
}
