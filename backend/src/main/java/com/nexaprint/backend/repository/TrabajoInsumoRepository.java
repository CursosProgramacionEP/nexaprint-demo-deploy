package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.TrabajoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TrabajoInsumoRepository extends JpaRepository<TrabajoInsumo, Long> {
    List<TrabajoInsumo> findByTrabajoId(Long trabajoId);
}