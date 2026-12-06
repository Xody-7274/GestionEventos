package com.ipn.mx.evento.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateOrUpdateEventoDTO(
    @NotBlank(message = "El nombre del Evento no debe estar vacío")
    @Size(min = 4, max = 200, message = "El nombre del Evento debe tener entre 4 y 200 caracteres")
    String nombreEvento,

    @NotBlank(message = "La descripción del Evento no debe estar vacío")
    @Size(min = 4, max = 500, message = "La descripción  del Evento debe tener entre 4 y 500 caracteres")
    String descripcionEvento,

    @NotNull(message = "La fecha es obligatoria")
    //@Temporal(TemporalType.DATE)
    @FutureOrPresent(message = "La fecha del evento debe ser hoy o en el futuro")
    LocalDate fechaCreacion
) {
}
