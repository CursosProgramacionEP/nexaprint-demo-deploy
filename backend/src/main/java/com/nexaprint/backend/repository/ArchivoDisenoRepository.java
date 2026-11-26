package com.nexaprint.backend.repository;

import com.nexaprint.backend.entity.ArchivoDiseno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArchivoDisenoRepository extends JpaRepository<ArchivoDiseno, Long> {
    List<ArchivoDiseno> findByUsuarioId(Long usuarioId);
}