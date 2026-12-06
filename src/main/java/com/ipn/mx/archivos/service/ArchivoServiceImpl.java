package com.ipn.mx.archivos.service;

import com.ipn.mx.archivos.domain.Archivo;
import com.ipn.mx.archivos.repository.ArchivoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Optional;

@Service
public class ArchivoServiceImpl implements ArchivoService {
    @Autowired
    private ArchivoRepository repository;

    @Override
    public Archivo guardarArchivo(MultipartFile archivo) throws IOException {
        String nombreDelArchivo =
                StringUtils.cleanPath(archivo.getOriginalFilename());
        Archivo a = Archivo.builder()
                .nombreArchivo(nombreDelArchivo)
                .tipoArchivo(archivo.getContentType())
                .datosArchivos(archivo.getBytes())
                .build();
        return repository.save(a);
    }

    @Override
    public Optional<Archivo> descargarArchivo(Long id) throws FileNotFoundException {
        Optional<Archivo> archivo = repository.findById(id);
        if (archivo.isPresent()) {
            return archivo;
        }
        throw new FileNotFoundException("No existe el elemento buscado");
    }
}
