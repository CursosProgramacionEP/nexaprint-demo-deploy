package com.nexaprint.backend.service.impl;
import com.nexaprint.backend.dto.response.EventoProduccionResponse;
import com.nexaprint.backend.enums.AccionProduccion;
import com.nexaprint.backend.service.EventoProduccionService;
import com.nexaprint.backend.dto.request.*;
import com.nexaprint.backend.dto.response.TrabajoResponse;
import com.nexaprint.backend.entity.ArchivoDiseno;
import com.nexaprint.backend.entity.Impresora;
import com.nexaprint.backend.entity.Trabajo;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.EstadoImpresora;
import com.nexaprint.backend.enums.EstadoTrabajo;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.exception.ResourceNotFoundException;
import com.nexaprint.backend.repository.ArchivoDisenoRepository;
import com.nexaprint.backend.repository.ImpresoraRepository;
import com.nexaprint.backend.repository.TrabajoRepository;
import com.nexaprint.backend.repository.UsuarioRepository;
import com.nexaprint.backend.service.TrabajoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@org.springframework.transaction.annotation.Transactional
@RequiredArgsConstructor
public class TrabajoServiceImpl implements TrabajoService {

    private final TrabajoRepository trabajoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ArchivoDisenoRepository archivoDisenoRepository;
    private final ImpresoraRepository impresoraRepository;
    private final com.nexaprint.backend.service.AccesoService acceso;
    private final EventoProduccionService eventos;

    /**
     * Crea una solicitud para un cliente activo y verifica que el archivo seleccionado le pertenezca.
     *
     * @param request datos validados de la operación
     * @param emailCliente correo de la sesión que solicita crear el trabajo
     * @return datos resultantes de la operación
     * @throws org.springframework.security.access.AccessDeniedException si se intenta crear para otro cliente sin ser administrador o usar un archivo ajeno
     * @throws com.nexaprint.backend.exception.ConflictoException si la cuenta elegida no es un cliente activo
     * @author Grupo 07
     */
    @Override
    public TrabajoResponse crear(TrabajoRequest request, String emailCliente) {
        Usuario cliente = usuarioRepository.findByEmail(emailCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        if (request.getClienteId() != null && !request.getClienteId().equals(cliente.getId())) {
            if (cliente.getRol() != Rol.ADMIN)
                throw new org.springframework.security.access.AccessDeniedException("No puedes crear trabajos para otra persona");
            cliente = usuarioRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
        }
        if (cliente.getRol() != Rol.CLIENTE || !cliente.isActivo())
            throw new com.nexaprint.backend.exception.ConflictoException("Selecciona un cliente activo");

        ArchivoDiseno archivo = null;
        if (request.getArchivoId() != null) {
            archivo = archivoDisenoRepository.findById(request.getArchivoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado con id: " + request.getArchivoId()));
            if (!archivo.getUsuario().getId().equals(cliente.getId()))
                throw new org.springframework.security.access.AccessDeniedException("El archivo debe pertenecer al cliente del trabajo");
        }

        Trabajo trabajo = Trabajo.builder()
                .titulo(request.getTitulo())
                .archivo(archivo)
                .cliente(cliente)
                .estado(EstadoTrabajo.PENDIENTE)
                .build();

        trabajoRepository.save(trabajo);
        eventos.registrar(trabajo, AccionProduccion.CREACION, acceso.actual(),
                null, null, EstadoTrabajo.PENDIENTE.name(), null, null);
        return mapToResponse(trabajo);
    }

    /**
     * Consulta únicamente los trabajos visibles para el usuario autenticado.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<TrabajoResponse> listarTodos() {
        return visibles().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Filtra por estado los trabajos visibles para el usuario autenticado.
     *
     * @param estado estado por el que se filtra
     * @return registros consultados, o una lista vacía si no hay resultados
     * @throws IllegalArgumentException si el estado no pertenece al catálogo
     * @author Grupo 07
     */
    @Override
    public List<TrabajoResponse> listarPorEstado(String estado) {
        EstadoTrabajo estadoEnum = EstadoTrabajo.valueOf(estado.toUpperCase());
        return visibles().stream()
                .filter(t -> t.getEstado() == estadoEnum)
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Consulta los trabajos de un cliente o los asignados a un operador según su rol.
     *
     * @param email correo de la cuenta
     * @param rol rol de la cuenta
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    @Override
    public List<TrabajoResponse> listarMisTrabajos(String email, String rol) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        List<Trabajo> trabajos = Rol.OPERADOR.name().equals(rol)
                ? trabajoRepository.findByOperadorId(usuario.getId())
                : trabajoRepository.findByClienteId(usuario.getId());

        return trabajos.stream().map(this::mapToResponse).toList();
    }

    /**
     * Obtiene un trabajo y verifica el permiso de lectura sobre ese recurso.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el trabajo
     * @throws org.springframework.security.access.AccessDeniedException si el usuario no puede consultarlo
     * @author Grupo 07
     */
    @Override
    public TrabajoResponse obtenerPorId(Long id) {
        Trabajo trabajo = buscarPorId(id);
        acceso.leer(trabajo);
        return mapToResponse(trabajo);
    }

    /**
     * Asigna un operador activo a un trabajo que todavía admite cambios.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @throws com.nexaprint.backend.exception.ConflictoException si el trabajo está terminado o la cuenta no es un operador activo
     * @author Grupo 07
     */
    @Override
    public TrabajoResponse asignarOperador(Long id, AsignarOperadorRequest request) {
        Trabajo trabajo = buscarPorId(id);
        editable(trabajo);
        Usuario operador = usuarioRepository.findById(request.getOperadorId())
                .orElseThrow(() -> new ResourceNotFoundException("Operador no encontrado"));
        if (operador.getRol() != Rol.OPERADOR || !operador.isActivo())
            throw new com.nexaprint.backend.exception.ConflictoException("Selecciona un operador activo");
        Usuario anterior = trabajo.getOperador();
        if (anterior != null && anterior.getId().equals(operador.getId()))
            return mapToResponse(trabajo);
        trabajo.setOperador(operador);
        trabajoRepository.save(trabajo);
        eventos.registrar(trabajo,
                anterior == null ? AccionProduccion.ASIGNACION_OPERADOR : AccionProduccion.CAMBIO_OPERADOR,
                acceso.actual(), anterior != null ? anterior.getNombreCompleto() : null,
                anterior != null ? anterior.getId() : null, operador.getNombreCompleto(), operador.getId(), null);
        return mapToResponse(trabajo);
    }

    /**
     * Reserva una impresora disponible y libera la anterior al cambiar la asignación.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @throws com.nexaprint.backend.exception.ConflictoException si el trabajo está terminado, está en proceso o la impresora no está disponible
     * @author Grupo 07
     */
    @Override
    public TrabajoResponse asignarImpresora(Long id, AsignarImpresoraRequest request) {
        Trabajo trabajo = buscarPorId(id);
        editable(trabajo);
        if (trabajo.getEstado() == EstadoTrabajo.EN_PROCESO)
            throw new com.nexaprint.backend.exception.ConflictoException("Pausa el trabajo antes de cambiar de impresora");
        Impresora impresora = impresoraRepository.bloquearPorId(request.getImpresoraId())
                    .orElseThrow(() -> new ResourceNotFoundException("Impresora no encontrada"));
        if (trabajo.getImpresora() != null && trabajo.getImpresora().getId().equals(impresora.getId()))
            return mapToResponse(trabajo);
        Impresora anterior = trabajo.getImpresora();
        if (impresora.getEstado() != EstadoImpresora.DISPONIBLE)
            throw new com.nexaprint.backend.exception.ConflictoException("La impresora ya esta reservada o en mantenimiento");

        // Liberar la impresora anterior si el trabajo ya tenía una asignada
        if (anterior != null) {
            Impresora impresoraAnterior = impresoraRepository.bloquearPorId(anterior.getId()).orElseThrow();
            impresoraAnterior.setEstado(EstadoImpresora.DISPONIBLE);
            impresoraRepository.save(impresoraAnterior);
        }

        impresora.setEstado(EstadoImpresora.OCUPADA);
        impresoraRepository.save(impresora);

        trabajo.setImpresora(impresora);
        trabajoRepository.save(trabajo);
        eventos.registrar(trabajo,
                anterior == null ? AccionProduccion.ASIGNACION_IMPRESORA : AccionProduccion.CAMBIO_IMPRESORA,
                acceso.actual(), anterior != null ? anterior.getNombre() : null,
                anterior != null ? anterior.getId() : null, impresora.getNombre(), impresora.getId(), null);
        return mapToResponse(trabajo);
    }

    /**
     * Valida la transición de producción y registra el inicio, la pausa o la finalización; al terminar libera la impresora.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return trabajo con estado y fechas actualizados
     * @throws com.nexaprint.backend.exception.ConflictoException si la transición no está permitida o faltan operador e impresora para iniciar
     * @throws IllegalArgumentException si una pausa no incluye su motivo
     * @throws org.springframework.security.access.AccessDeniedException si el usuario no puede acceder al trabajo
     * @author Grupo 07
     */
    @Override
    public TrabajoResponse cambiarEstado(Long id, CambiarEstadoTrabajoRequest request) {
        Trabajo trabajo = buscarPorId(id);
        acceso.leer(trabajo);
        EstadoTrabajo estadoAnterior = trabajo.getEstado();
        EstadoTrabajo nuevoEstado = request.getEstado();
        if (nuevoEstado == trabajo.getEstado()) return mapToResponse(trabajo);
        editable(trabajo);
        boolean valida = switch (trabajo.getEstado()) {
            case PENDIENTE -> nuevoEstado == EstadoTrabajo.EN_PROCESO;
            case EN_PROCESO -> nuevoEstado == EstadoTrabajo.PAUSADO || nuevoEstado == EstadoTrabajo.TERMINADO;
            case PAUSADO -> nuevoEstado == EstadoTrabajo.EN_PROCESO;
            case TERMINADO -> false;
        };
        if (!valida) throw new com.nexaprint.backend.exception.ConflictoException("Cambio de estado no permitido");
        if (nuevoEstado == EstadoTrabajo.EN_PROCESO &&
                (trabajo.getOperador() == null || !trabajo.getOperador().isActivo() || trabajo.getImpresora() == null))
            throw new com.nexaprint.backend.exception.ConflictoException("Asigna una impresora y un operador activo antes de iniciar");
        if (nuevoEstado == EstadoTrabajo.PAUSADO) {
            if (request.getCausaFallo() == null || request.getCausaFallo().isBlank())
                throw new IllegalArgumentException("Indica el motivo de la pausa o fallo");
            trabajo.setCausaFallo(request.getCausaFallo().trim());
        }

        if (nuevoEstado == EstadoTrabajo.EN_PROCESO && trabajo.getFechaHoraInicio() == null) {
            trabajo.setFechaHoraInicio(LocalDateTime.now());
        }

        if (nuevoEstado == EstadoTrabajo.TERMINADO) {
            trabajo.setFechaHoraFin(LocalDateTime.now());
            liberarImpresora(trabajo);
        }

        trabajo.setEstado(nuevoEstado);
        trabajoRepository.save(trabajo);
        eventos.registrar(trabajo, AccionProduccion.CAMBIO_ESTADO, acceso.actual(),
                estadoAnterior.name(), null, nuevoEstado.name(), null,
                nuevoEstado == EstadoTrabajo.PAUSADO ? trabajo.getCausaFallo() : null);
        return mapToResponse(trabajo);
    }

    /**
     * Consulta el historial de producción después de validar el acceso al trabajo.
     *
     * @param id identificador del trabajo
     * @return eventos ordenados cronológicamente
     */
    @Override
    public List<EventoProduccionResponse> historial(Long id) {
        Trabajo trabajo = buscarPorId(id);
        acceso.leer(trabajo);
        return eventos.listar(id);
    }

    /**
     * Elimina un trabajo y libera su impresora si aún estaba reservada.
     *
     * @param id identificador del recurso solicitado
     * @author Grupo 07
     */
    @Override
    public void eliminar(Long id) {
        Trabajo trabajo = buscarPorId(id);
        liberarImpresora(trabajo);
        trabajoRepository.delete(trabajo);
    }

    /**
     * Marca como disponible la impresora reservada por un trabajo que todavía no terminó.
     *
     * @param trabajo trabajo sobre el que se opera
     * @author Grupo 07
     */
    private void liberarImpresora(Trabajo trabajo) {
        if (trabajo.getImpresora() != null && trabajo.getEstado() != EstadoTrabajo.TERMINADO) {
            Impresora impresora = impresoraRepository.bloquearPorId(trabajo.getImpresora().getId()).orElseThrow();
            impresora.setEstado(EstadoImpresora.DISPONIBLE);
            impresoraRepository.save(impresora);
        }
    }

    /**
     * Obtiene el trabajo con bloqueo de escritura para evitar asignaciones o estados simultáneos incoherentes.
     *
     * @param id identificador del recurso solicitado
     * @return datos resultantes de la operación
     * @throws ResourceNotFoundException si no existe el trabajo
     * @author Grupo 07
     */
    private Trabajo buscarPorId(Long id) {
        return trabajoRepository.bloquearPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trabajo no encontrado con id: " + id));
    }

    /**
     * Construye el detalle público del trabajo y sus relaciones sin exponer entidades JPA.
     *
     * @param trabajo trabajo sobre el que se opera
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private TrabajoResponse mapToResponse(Trabajo trabajo) {
        return TrabajoResponse.builder()
                .id(trabajo.getId())
                .titulo(trabajo.getTitulo())
                .causaFallo(trabajo.getCausaFallo())
                .archivoId(trabajo.getArchivo() != null ? trabajo.getArchivo().getId() : null)
                .nombreArchivo(trabajo.getArchivo() != null ? trabajo.getArchivo().getNombreArchivo() : null)
                .clienteId(trabajo.getCliente().getId())
                .nombreCliente(trabajo.getCliente().getNombreCompleto())
                .operadorId(trabajo.getOperador() != null ? trabajo.getOperador().getId() : null)
                .nombreOperador(trabajo.getOperador() != null ? trabajo.getOperador().getNombreCompleto() : null)
                .impresoraId(trabajo.getImpresora() != null ? trabajo.getImpresora().getId() : null)
                .nombreImpresora(trabajo.getImpresora() != null ? trabajo.getImpresora().getNombre() : null)
                .estado(trabajo.getEstado().name())
                .fechaHoraInicio(trabajo.getFechaHoraInicio())
                .fechaHoraFin(trabajo.getFechaHoraFin())
                .fechaCreacion(trabajo.getFechaCreacion())
                .build();
    }

    /**
     * Impide modificar un trabajo terminado.
     *
     * @param trabajo trabajo sobre el que se opera
     * @throws com.nexaprint.backend.exception.ConflictoException si el estado es TERMINADO
     * @author Grupo 07
     */
    private void editable(Trabajo trabajo) {
        if (trabajo.getEstado() == EstadoTrabajo.TERMINADO)
            throw new com.nexaprint.backend.exception.ConflictoException("Un trabajo terminado no admite cambios");
    }

    /**
     * Selecciona los trabajos según el rol: todos para administrador, asignados para operador y propios para cliente.
     *
     * @return trabajos autorizados para la sesión actual
     * @author Grupo 07
     */
    private List<Trabajo> visibles() {
        Usuario u = acceso.actual();
        return switch (u.getRol()) {
            case ADMIN -> trabajoRepository.findAll();
            case OPERADOR -> trabajoRepository.findByOperadorId(u.getId());
            case CLIENTE -> trabajoRepository.findByClienteId(u.getId());
        };
    }
}
