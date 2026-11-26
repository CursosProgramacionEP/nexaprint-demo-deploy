package com.nexaprint.backend.service.impl;

import com.nexaprint.backend.dto.request.ActualizarRevisionRequest;
import com.nexaprint.backend.dto.response.ArchivoDisenoResponse;
import com.nexaprint.backend.entity.ArchivoDiseno;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.TipoArchivo;
import com.nexaprint.backend.exception.ResourceNotFoundException;
import com.nexaprint.backend.repository.ArchivoDisenoRepository;
import com.nexaprint.backend.repository.UsuarioRepository;
import com.nexaprint.backend.service.ArchivoDisenoService;
import com.nexaprint.backend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@org.springframework.transaction.annotation.Transactional
@RequiredArgsConstructor
public class ArchivoDisenoServiceImpl implements ArchivoDisenoService {

    private final ArchivoDisenoRepository archivoDisenoRepository;
    private final UsuarioRepository usuarioRepository;
    private final FileStorageService fileStorageService;
    private final com.nexaprint.backend.service.AccesoService acceso;
    private final com.nexaprint.backend.repository.TrabajoRepository trabajos;

    /**
     * Valida y almacena el archivo, registra su autor y elimina el archivo físico si falla la transacción.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @param tipo tipo del archivo o de la operación
     * @param emailUsuario correo del autor del archivo
     * @return datos resultantes de la operación
     * @throws IllegalArgumentException si el archivo está vacío o su nombre o extensión no son válidos
     * @throws org.springframework.web.multipart.MaxUploadSizeExceededException si supera 5 MB
     * @throws ResourceNotFoundException si no existe el usuario
     * @author Grupo 07
     */
    @Override
    public ArchivoDisenoResponse subir(MultipartFile archivo, TipoArchivo tipo, String emailUsuario) {
        validarArchivo(archivo, tipo);
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        String ruta = fileStorageService.guardarArchivo(archivo);
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
            new org.springframework.transaction.support.TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) fileStorageService.eliminar(ruta);
                }
            });

        ArchivoDiseno entidad = ArchivoDiseno.builder()
                .usuario(usuario)
                .nombreArchivo(archivo.getOriginalFilename())
                .tipoArchivo(tipo)
                .rutaArchivo(ruta)
                .build();

        archivoDisenoRepository.save(entidad);
        return mapToResponse(entidad);
    }

    /**
     * Lista los archivos del taller para el personal y solo los propios para un cliente.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<ArchivoDisenoResponse> listarTodos() {
        if (acceso.actual().getRol() == com.nexaprint.backend.enums.Rol.CLIENTE)
            return listarPorUsuario(acceso.actual().getEmail());
        return archivoDisenoRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Consulta los archivos pertenecientes al usuario indicado.
     *
     * @param emailUsuario correo del autor del archivo
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<ArchivoDisenoResponse> listarPorUsuario(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return archivoDisenoRepository.findByUsuarioId(usuario.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Obtiene los metadatos del archivo y comprueba el permiso de lectura.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el archivo
     * @throws org.springframework.security.access.AccessDeniedException si el archivo no es visible para la sesión
     * @author Grupo 07
     */
    @Override
    public ArchivoDisenoResponse obtenerPorId(Long id) {
        ArchivoDiseno archivo = buscarPorId(id);
        acceso.leer(archivo);
        return mapToResponse(archivo);
    }

    /**
     * Guarda el resultado de la revisión técnica y el estado de aprobación del archivo.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @Override
    public ArchivoDisenoResponse actualizarRevision(Long id, ActualizarRevisionRequest request) {
        ArchivoDiseno archivo = buscarPorId(id);
        archivo.setEstadoRevision(request.getEstadoRevision());
        archivo.setResultadoRevision(request.getResultadoRevision());
        archivoDisenoRepository.save(archivo);
        return mapToResponse(archivo);
    }

    /**
     * Elimina los metadatos autorizados y borra el archivo físico después de confirmar la transacción.
     *
     * @param id identificador del recurso solicitado
     * @throws com.nexaprint.backend.exception.ConflictoException si el archivo está asociado a un trabajo
     * @throws org.springframework.security.access.AccessDeniedException si el usuario no puede eliminarlo
     * @author Grupo 07
     */
    @Override
    public void eliminar(Long id) {
        ArchivoDiseno archivo = buscarPorId(id);
        acceso.eliminar(archivo);
        if (trabajos.existsByArchivoId(id))
            throw new com.nexaprint.backend.exception.ConflictoException("El archivo esta asociado a un trabajo");
        archivoDisenoRepository.delete(archivo);
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
            new org.springframework.transaction.support.TransactionSynchronization() {
                @Override
                public void afterCommit() { fileStorageService.eliminar(archivo.getRutaArchivo()); }
            });
    }

    /**
     * Comprueba el acceso y obtiene el recurso físico para su descarga.
     *
     * @param id identificador del recurso solicitado
     * @return recurso binario del archivo solicitado
     * @throws ResourceNotFoundException si no existe el registro o el archivo físico
     * @author Grupo 07
     */
    @Override
    public org.springframework.core.io.Resource descargar(Long id) {
        ArchivoDiseno archivo = buscarPorId(id);
        acceso.leer(archivo);
        return fileStorageService.cargar(archivo.getRutaArchivo());
    }

    /**
     * Valida tamaño máximo de 5 MB, nombre seguro y extensión compatible con modelo 3D o código.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @param tipo tipo del archivo o de la operación
     * @throws IllegalArgumentException si el archivo está vacío o el nombre o extensión son inválidos
     * @throws org.springframework.web.multipart.MaxUploadSizeExceededException si supera 5 MB
     * @author Grupo 07
     */
    private void validarArchivo(MultipartFile archivo, TipoArchivo tipo) {
        if (archivo.isEmpty()) throw new IllegalArgumentException("El archivo esta vacio");
        if (archivo.getSize() > 5L * 1024 * 1024)
            throw new org.springframework.web.multipart.MaxUploadSizeExceededException(5L * 1024 * 1024);
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || nombre.length() > 200 || nombre.contains("/") || nombre.contains("\\")
                || nombre.chars().anyMatch(c -> c < 32))
            throw new IllegalArgumentException("Nombre de archivo invalido");
        int punto = nombre.lastIndexOf('.');
        String extension = punto < 0 ? "" : nombre.substring(punto).toLowerCase(java.util.Locale.ROOT);
        var permitidas = tipo == TipoArchivo.MODELO_3D ? java.util.Set.of(".stl", ".obj", ".3mf")
            : java.util.Set.of(".ino", ".c", ".cpp", ".h", ".hpp", ".py", ".txt");
        if (!permitidas.contains(extension)) throw new IllegalArgumentException("Extension incompatible con el tipo de archivo");
    }

    /**
     * Busca los metadatos de un archivo por identificador.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el archivo
     * @author Grupo 07
     */
    private ArchivoDiseno buscarPorId(Long id) {
        return archivoDisenoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado con id: " + id));
    }

    /**
     * Convierte los metadatos del archivo en una respuesta sin revelar su ruta de almacenamiento.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private ArchivoDisenoResponse mapToResponse(ArchivoDiseno archivo) {
        return ArchivoDisenoResponse.builder()
                .id(archivo.getId())
                .usuarioId(archivo.getUsuario().getId())
                .nombreUsuario(archivo.getUsuario().getNombreCompleto())
                .nombreArchivo(archivo.getNombreArchivo())
                .tipoArchivo(archivo.getTipoArchivo().name())
                .estadoRevision(archivo.getEstadoRevision().name())
                .resultadoRevision(archivo.getResultadoRevision())
                .fechaCarga(archivo.getFechaCarga())
                .build();
    }
}
