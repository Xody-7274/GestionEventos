package com.ipn.mx.evento.dto;

import java.time.LocalDate;

public record EventoDTO(
        Long idEvento,
        String nombreEvento,
        String descripcionEvento,
        LocalDate fechaCreacion
) {
}
