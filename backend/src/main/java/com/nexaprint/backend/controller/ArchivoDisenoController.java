package com.nexaprint.backend.controller;

import com.nexaprint.backend.dto.request.ActualizarRevisionRequest;
import com.nexaprint.backend.dto.response.ArchivoDisenoResponse;
import com.nexaprint.backend.enums.TipoArchivo;
import com.nexaprint.backend.service.ArchivoDisenoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
public class ArchivoDisenoController {

    private final ArchivoDisenoService archivoDisenoService;

    /**
     * Devuelve el contenido descargable de ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}/descarga")
    public ResponseEntity<org.springframework.core.io.Resource> descargar(@PathVariable Long id) {
        ArchivoDisenoResponse archivo = archivoDisenoService.obtenerPorId(id);
        return ResponseEntity.ok()
            .contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
            .header("Content-Disposition", org.springframework.http.ContentDisposition.attachment()
                .filename(archivo.getNombreArchivo(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
            .body(archivoDisenoService.descargar(id));
    }

    /**
     * Recibe y registra un archivo en ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @param tipo tipo del archivo o de la operación
     * @param authentication identidad autenticada de la petición
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ArchivoDisenoResponse> subir(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam("tipo") TipoArchivo tipo,
            Authentication authentication
    ) {
        ArchivoDisenoResponse response = archivoDisenoService.subir(
                archivo, tipo, authentication.getName()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Consulta ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param soloMios filtro opcional para consultar solo los archivos propios
     * @param authentication identidad autenticada de la petición
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping
    public ResponseEntity<List<ArchivoDisenoResponse>> listar(
            @RequestParam(required = false) Boolean soloMios,
            Authentication authentication
    ) {
        List<ArchivoDisenoResponse> response = Boolean.TRUE.equals(soloMios)
                ? archivoDisenoService.listarPorUsuario(authentication.getName())
                : archivoDisenoService.listarTodos();
        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene por identificador ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArchivoDisenoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(archivoDisenoService.obtenerPorId(id));
    }

    /**
     * Registra la revisión técnica de ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @PutMapping("/{id}/revision")
    public ResponseEntity<ArchivoDisenoResponse> actualizarRevision(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarRevisionRequest request
    ) {
        return ResponseEntity.ok(archivoDisenoService.actualizarRevision(id, request));
    }

    /**
     * Elimina o desactiva ArchivoDiseno mediante el servicio correspondiente.
     *
     * @param id identificador del recurso solicitado
     * @return respuesta pública de la operación
     * @author Grupo 07
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        archivoDisenoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
