package com.ipn.mx.archivos.service;

import com.ipn.mx.archivos.domain.Archivo;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Optional;

public interface ArchivoService {
    Archivo guardarArchivo(MultipartFile archivo) throws IOException;
    Optional<Archivo> descargarArchivo(Long id) throws FileNotFoundException;
}
