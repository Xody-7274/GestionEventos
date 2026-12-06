package com.ipn.mx.utilerias.service;

import com.ipn.mx.evento.dto.EventoDTO;

public interface EmailService {
    void enviarCorreo(EventoDTO evento);
}
