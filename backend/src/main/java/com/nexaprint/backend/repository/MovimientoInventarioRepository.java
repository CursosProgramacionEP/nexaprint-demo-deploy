package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByInsumoIdOrderByFechaDescIdDesc(Long id);
    List<MovimientoInventario> findAllByOrderByFechaDescIdDesc();
}

