package com.ipn.mx.archivos.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "Archivo")
public class Archivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idArchivo;
    private String nombreArchivo;
    private String tipoArchivo;

    /*
     Tipos de blob en MySQL / MariaDB:
     * TINYBLOB:   255 bytes
     * BLOB:       65,535 bytes
     * MEDIUMBLOB: 16,777,215 bytes
     * LONGBLOB:   4,294,967,295 bytes
     */
    @Lob
    @Column(length = 16777215)
    private byte[] datosArchivos;
}
