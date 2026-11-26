package com.nexaprint.backend.service;

import com.nexaprint.backend.dto.request.UsuarioUpdateRequest;
import com.nexaprint.backend.dto.response.UsuarioResponse;
import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.*;
import com.nexaprint.backend.exception.*;
import com.nexaprint.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final TrabajoRepository trabajos;
    private final AccesoService acceso;

    /**
     * Devuelve el perfil público de la cuenta autenticada.
     *
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    public UsuarioResponse me() { return map(acceso.actual()); }
    /**
     * Consulta los perfiles públicos de las cuentas registradas.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(this::map).toList(); }
    /**
     * Consulta las cuentas activas con rol de operador para la asignación de trabajos.
     *
     * @return registros consultados, o una lista vacía si no hay resultados
     * @author Grupo 07
     */
    public List<UsuarioResponse> operadores() {
        return usuarios.findByRolAndActivoTrue(Rol.OPERADOR).stream().map(this::map).toList();
    }

    /**
     * Actualiza el perfil, rol y estado preservando un administrador activo y las asignaciones pendientes.
     *
     * @param id identificador del recurso solicitado
     * @param request datos validados de la operación
     * @return datos resultantes de la operación
     * @throws ConflictoException si se intenta quitar el acceso propio, el último administrador o un operador con trabajos pendientes
     * @throws ResourceNotFoundException si no existe la cuenta
     * @author Grupo 07
     */
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        // Serializes administrator edits, including concurrent attempts to remove the last admin.
        usuarios.bloquearAdministradores();
        Usuario u = usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        if ((!request.activo() || request.rol() != u.getRol()) && u.getId().equals(acceso.actual().getId()))
            throw new ConflictoException("No puedes desactivar tu cuenta ni cambiar tu propio rol");
        if (u.getRol() == Rol.ADMIN && u.isActivo() && (!request.activo() || request.rol() != Rol.ADMIN)
                && usuarios.countByRolAndActivoTrue(Rol.ADMIN) <= 1)
            throw new ConflictoException("Debe existir al menos un administrador activo");
        if (u.getRol() == Rol.OPERADOR && (!request.activo() || request.rol() != Rol.OPERADOR)
                && trabajos.existsByOperadorIdAndEstadoNot(id, EstadoTrabajo.TERMINADO))
            throw new ConflictoException("Reasigna sus trabajos pendientes antes de cambiar al operador");
        u.setNombreCompleto(request.nombreCompleto().trim());
        u.setRol(request.rol());
        u.setActivo(request.activo());
        return map(usuarios.save(u));
    }

    /**
     * Desactiva la cuenta mediante baja lógica para conservar la autoría de archivos, trabajos y movimientos.
     *
     * @param id identificador del recurso solicitado
     * @author Grupo 07
     */
    public void eliminar(Long id) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        // La baja lógica conserva la autoría de archivos, trabajos y movimientos.
        actualizar(id, new UsuarioUpdateRequest(u.getNombreCompleto(), u.getRol(), false));
    }

    /**
     * Construye el perfil público de una cuenta sin incluir el hash de contraseña.
     *
     * @param u cuenta que se convierte en perfil público
     * @return datos resultantes de la operación
     * @author Grupo 07
     */
    private UsuarioResponse map(Usuario u) {
        return UsuarioResponse.builder().id(u.getId()).nombreCompleto(u.getNombreCompleto())
            .email(u.getEmail()).rol(u.getRol().name()).activo(u.isActivo())
            .fechaCreacion(u.getFechaCreacion()).build();
    }
}

