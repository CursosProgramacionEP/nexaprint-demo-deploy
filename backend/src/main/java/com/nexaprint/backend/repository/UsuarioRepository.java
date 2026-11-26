package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    java.util.List<Usuario> findByRolAndActivoTrue(com.nexaprint.backend.enums.Rol rol);
    long countByRolAndActivoTrue(com.nexaprint.backend.enums.Rol rol);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where u.rol = com.nexaprint.backend.enums.Rol.ADMIN order by u.id")
    java.util.List<Usuario> bloquearAdministradores();

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where lower(u.email) = lower(:email)")
    Optional<Usuario> findForPasswordRecovery(@org.springframework.data.repository.query.Param("email") String email);

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
