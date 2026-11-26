package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.ConsumoTrabajo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumoTrabajoRepository extends JpaRepository<ConsumoTrabajo, Long> {
    List<ConsumoTrabajo> findByTrabajoIdOrderByFechaDescIdDesc(Long trabajoId);
}
