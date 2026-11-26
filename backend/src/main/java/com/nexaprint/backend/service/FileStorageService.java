package com.nexaprint.backend.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String guardarArchivo(MultipartFile file);
    org.springframework.core.io.Resource cargar(String ruta);
    void eliminar(String ruta);
}
