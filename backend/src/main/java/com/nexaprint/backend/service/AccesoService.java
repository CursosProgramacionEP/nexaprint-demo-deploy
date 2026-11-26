package com.nexaprint.backend.service;

import com.nexaprint.backend.entity.*;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccesoService {
    private final UsuarioRepository usuarios;

    /**
     * Obtiene la cuenta activa asociada a la autenticación del contexto de seguridad.
     *
     * @return usuario activo de la sesión actual
     * @throws AccessDeniedException si no existe sesión o la cuenta ya no está disponible
     * @author Grupo 07
     */
    public Usuario actual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new AccessDeniedException("Sesion requerida");
        return usuarios.findByEmail(auth.getName()).filter(Usuario::isActivo)
            .orElseThrow(() -> new AccessDeniedException("Usuario no disponible"));
    }

    /**
     * Comprueba si el usuario es administrador, cliente propietario u operador asignado al trabajo.
     *
     * @param trabajo trabajo sobre el que se opera
     * @return true si la sesión puede consultar el trabajo
     * @author Grupo 07
     */
    public boolean puedeLeer(Trabajo trabajo) {
        Usuario u = actual();
        return u.getRol() == Rol.ADMIN
            || (u.getRol() == Rol.CLIENTE && trabajo.getCliente().getId().equals(u.getId()))
            || (u.getRol() == Rol.OPERADOR && trabajo.getOperador() != null
                && trabajo.getOperador().getId().equals(u.getId()));
    }

    /**
     * Exige permiso de lectura sobre el trabajo o archivo recibido.
     *
     * @param trabajo trabajo sobre el que se opera
     * @throws AccessDeniedException si la cuenta no está autorizada para consultar el recurso
     * @author Grupo 07
     */
    public void leer(Trabajo trabajo) {
        if (!puedeLeer(trabajo)) throw new AccessDeniedException("No puedes acceder a este trabajo");
    }

    /**
     * Exige permiso de lectura sobre el trabajo o archivo recibido.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @throws AccessDeniedException si la cuenta no está autorizada para consultar el recurso
     * @author Grupo 07
     */
    public void leer(ArchivoDiseno archivo) {
        Usuario u = actual();
        if (u.getRol() == Rol.CLIENTE && !archivo.getUsuario().getId().equals(u.getId()))
            throw new AccessDeniedException("No puedes acceder a este archivo");
    }

    /**
     * Exige ser administrador o autor del archivo antes de permitir su eliminación.
     *
     * @param archivo archivo recibido o entidad de diseño asociada
     * @throws AccessDeniedException si la cuenta no puede eliminar el archivo
     * @author Grupo 07
     */
    public void eliminar(ArchivoDiseno archivo) {
        Usuario u = actual();
        if (u.getRol() != Rol.ADMIN && !archivo.getUsuario().getId().equals(u.getId()))
            throw new AccessDeniedException("Solo puedes eliminar tus propios archivos");
    }
}

