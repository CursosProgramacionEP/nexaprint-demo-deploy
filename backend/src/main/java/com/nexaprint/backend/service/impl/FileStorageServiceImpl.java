package com.nexaprint.backend.service.impl;

import com.nexaprint.backend.exception.ResourceNotFoundException;
import com.nexaprint.backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Guarda el contenido bajo un nombre UUID dentro del directorio configurado.
     *
     * @param file contenido multipart que se almacenará
     * @return ruta absoluta del archivo guardado
     * @throws IllegalStateException si no se puede escribir el archivo
     * @author Grupo 07
     */
    @Override
    public String guardarArchivo(MultipartFile file) {
        try {
            Path directorio = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directorio);
            String nombre = file.getOriginalFilename();
            String extension = nombre != null && nombre.contains(".") ? nombre.substring(nombre.lastIndexOf('.')) : "";
            Path destino = directorio.resolve(UUID.randomUUID() + extension);
            try (var input = file.getInputStream()) { Files.copy(input, destino); }
            return destino.toString();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar el archivo", ex);
        }
    }

    /**
     * Obtiene un archivo existente después de verificar que su ruta permanezca dentro del directorio permitido.
     *
     * @param ruta ruta del archivo físico
     * @return recurso del sistema de archivos
     * @throws com.nexaprint.backend.exception.ResourceNotFoundException si el archivo no está disponible
     * @throws IllegalArgumentException si la ruta sale del directorio permitido
     * @author Grupo 07
     */
    @Override
    public Resource cargar(String ruta) {
        Path path = rutaSegura(ruta);
        if (!Files.isRegularFile(path)) throw new ResourceNotFoundException("Archivo no disponible");
        return new FileSystemResource(path);
    }

    /**
     * Elimina, si existe, un archivo cuya ruta pertenece al directorio configurado.
     *
     * @param ruta ruta del archivo físico
     * @throws IllegalStateException si falla la eliminación
     * @throws IllegalArgumentException si la ruta no está permitida
     * @author Grupo 07
     */
    @Override
    public void eliminar(String ruta) {
        try { Files.deleteIfExists(rutaSegura(ruta)); }
        catch (IOException ex) { throw new IllegalStateException("No se pudo eliminar el archivo", ex); }
    }

    /**
     * Normaliza la ruta y verifica su pertenencia al directorio, incluyendo la resolución de enlaces del sistema.
     *
     * @param ruta ruta del archivo físico
     * @return ruta absoluta validada
     * @throws IllegalArgumentException si la ruta sale del directorio permitido
     * @throws com.nexaprint.backend.exception.ResourceNotFoundException si no puede resolverse la ruta física
     * @author Grupo 07
     */
    private Path rutaSegura(String ruta) {
        try {
            Path base = Path.of(uploadDir).toAbsolutePath().normalize();
            Path path = Path.of(ruta).toAbsolutePath().normalize();
            if (!path.startsWith(base) || (Files.exists(path) && !path.toRealPath().startsWith(base.toRealPath())))
                throw new IllegalArgumentException("Ruta de archivo invalida");
            return path;
        } catch (IOException ex) { throw new ResourceNotFoundException("Archivo no disponible"); }
    }
}

