package com.ipn.mx.archivos.repository;

import com.ipn.mx.archivos.domain.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArchivoRepository extends JpaRepository<Archivo, Long> {
}
