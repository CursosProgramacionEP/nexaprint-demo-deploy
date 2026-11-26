package com.nexaprint.backend.service.impl;

import com.nexaprint.backend.dto.request.ImpresoraRequest;
import com.nexaprint.backend.dto.response.ImpresoraResponse;
import com.nexaprint.backend.entity.Impresora;
import com.nexaprint.backend.enums.EstadoImpresora;
import com.nexaprint.backend.exception.ResourceNotFoundException;
import com.nexaprint.backend.repository.ImpresoraRepository;
import com.nexaprint.backend.service.ImpresoraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@org.springframework.transaction.annotation.Transactional
@RequiredArgsConstructor
public class ImpresoraServiceImpl implements ImpresoraService {

    private final ImpresoraRepository impresoraRepository;
    private final com.nexaprint.backend.repository.TrabajoRepository trabajos;

    /**
     * Registra una impresora disponible o en mantenimiento; el estado ocupada se gestiona desde los trabajos.
     *
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @Override
    public ImpresoraResponse crear(ImpresoraRequest request) {
        validarEstadoManual(request.getEstado());
        Impresora impresora = Impresora.builder()
                .nombre(request.getNombre())
                .modelo(request.getModelo())
                .descripcion(request.getDescripcion())
                .tipo(request.getTipo())
                .estado(request.getEstado() == null ? EstadoImpresora.DISPONIBLE : request.getEstado())
                .build();
        impresoraRepository.save(impresora);
        return mapToResponse(impresora);
    }

    /**
     * Consulta todas las impresoras registradas.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<ImpresoraResponse> listarTodas() {
        return impresoraRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Consulta una impresora por identificador.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    @Override
    public ImpresoraResponse obtenerPorId(Long id) {
        return mapToResponse(buscarPorId(id));
    }

    /**
     * Actualiza los datos de la impresora y protege el estado de los equipos reservados.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @throws com.nexaprint.backend.exception.ConflictoException si se intenta cambiar manualmente una impresora ocupada o asignar OCUPADA
     * @author Grupo 07
     */
    @Override
    public ImpresoraResponse actualizar(Long id, ImpresoraRequest request) {
        Impresora impresora = buscarPorId(id);
        if (request.getEstado() != null && request.getEstado() != impresora.getEstado()) {
            if (impresora.getEstado() == EstadoImpresora.OCUPADA)
                throw new com.nexaprint.backend.exception.ConflictoException("La impresora esta reservada por un trabajo");
            validarEstadoManual(request.getEstado());
            impresora.setEstado(request.getEstado());
        }
        impresora.setModelo(request.getModelo());
        impresora.setDescripcion(request.getDescripcion());
        impresora.setNombre(request.getNombre());
        impresora.setTipo(request.getTipo());
        impresoraRepository.save(impresora);
        return mapToResponse(impresora);
    }

    /**
     * Elimina una impresora que no tiene trabajos asociados.
     *
     * @param id identificador del recurso solicitado
     * @throws com.nexaprint.backend.exception.ConflictoException si tiene trabajos cuyo historial debe conservarse
     * @author Grupo 07
     */
    @Override
    public void eliminar(Long id) {
        if (trabajos.existsByImpresoraId(id))
            throw new com.nexaprint.backend.exception.ConflictoException("La impresora tiene trabajos asociados; conserva su historial");
        impresoraRepository.delete(buscarPorId(id));
    }

    /**
     * Obtiene una impresora con bloqueo para serializar reservas y cambios de estado.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe la impresora
     * @author Grupo 07
     */
    private Impresora buscarPorId(Long id) {
        return impresoraRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Impresora no encontrada con id: " + id));
    }

    /**
     * Convierte los datos de la impresora a una respuesta pública.
     *
     * @param impresora impresora registrada
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private ImpresoraResponse mapToResponse(Impresora impresora) {
        return ImpresoraResponse.builder()
                .id(impresora.getId())
                .nombre(impresora.getNombre())
                .modelo(impresora.getModelo())
                .descripcion(impresora.getDescripcion())
                .tipo(impresora.getTipo().name())
                .estado(impresora.getEstado().name())
                .build();
    }

    /**
     * Impide asignar manualmente el estado reservado para la cola de producción.
     *
     * @param estado estado por el que se filtra
     * @throws com.nexaprint.backend.exception.ConflictoException si se solicita el estado OCUPADA
     * @author Grupo 07
     */
    private void validarEstadoManual(EstadoImpresora estado) {
        if (estado == EstadoImpresora.OCUPADA)
            throw new com.nexaprint.backend.exception.ConflictoException("El estado OCUPADA se asigna desde un trabajo");
    }
}
