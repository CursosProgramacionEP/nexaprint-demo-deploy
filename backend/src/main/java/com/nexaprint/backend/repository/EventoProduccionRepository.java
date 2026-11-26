package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.EventoProduccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoProduccionRepository extends JpaRepository<EventoProduccion, Long> {
    List<EventoProduccion> findByTrabajoIdOrderByFechaAscIdAsc(Long trabajoId);
}
