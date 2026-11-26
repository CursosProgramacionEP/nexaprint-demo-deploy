package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.enums.CategoriaInsumo;
import com.nexaprint.backend.enums.EstadoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select i from Insumo i where i.id = :id")
    java.util.Optional<Insumo> bloquearPorId(@org.springframework.data.repository.query.Param("id") Long id);

    List<Insumo> findByCategoria(CategoriaInsumo categoria);

    List<Insumo> findByEstadoIn(List<EstadoInsumo> estados);

    boolean existsByNombreIgnoreCase(String nombre);
}
