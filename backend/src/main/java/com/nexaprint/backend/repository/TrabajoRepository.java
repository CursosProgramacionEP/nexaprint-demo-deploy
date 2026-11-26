package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.Trabajo;
import com.nexaprint.backend.enums.EstadoTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrabajoRepository extends JpaRepository<Trabajo, Long> {
    boolean existsByOperadorIdAndEstadoNot(Long id, EstadoTrabajo estado);
    boolean existsByArchivoId(Long id);
    boolean existsByImpresoraId(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Trabajo t where t.id = :id")
    java.util.Optional<Trabajo> bloquearPorId(@org.springframework.data.repository.query.Param("id") Long id);
    List<Trabajo> findByEstado(EstadoTrabajo estado);
    List<Trabajo> findByClienteId(Long clienteId);
    List<Trabajo> findByOperadorId(Long operadorId);
}
