package com.ipn.mx.evento.service;

import com.ipn.mx.evento.dto.CreateOrUpdateEventoDTO;
import com.ipn.mx.evento.dto.EventoDTO;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface EventoService {
    List<EventoDTO> findAll();

    EventoDTO findById(Long id);

    EventoDTO save(CreateOrUpdateEventoDTO dto);

    EventoDTO update(CreateOrUpdateEventoDTO dto, Long id);

    void deleteById(Long id);

    ByteArrayInputStream generarReporte(List<EventoDTO> listaDeEventos);
}
