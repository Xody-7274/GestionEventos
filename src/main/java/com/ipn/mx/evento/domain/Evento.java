package com.ipn.mx.evento.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity(name = "Evento")


public class Evento implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEvento", nullable = false)
    private Long idEvento;

    @Column(name = "nombreEvento", length = 200, nullable = false, unique = true)
    private String nombreEvento;

    @Column(name = "descripcionEvento", length = 500, nullable = false)
    private String descripcionEvento;

    //@Temporal(TemporalType.DATE)
    @Column(name = "fechaCreacion", nullable = false)
    private LocalDate fechaCreacion;
}