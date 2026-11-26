package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.Impresora;
import com.nexaprint.backend.enums.EstadoImpresora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImpresoraRepository extends JpaRepository<Impresora, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select i from Impresora i where i.id = :id")
    java.util.Optional<Impresora> bloquearPorId(@org.springframework.data.repository.query.Param("id") Long id);
    List<Impresora> findByEstado(EstadoImpresora estado);
}
