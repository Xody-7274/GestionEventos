package com.ipn.mx.utilerias.service.impl;

import com.ipn.mx.evento.dto.EventoDTO;
import com.ipn.mx.utilerias.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.correo.destinatario}")
    private String destinatario;

    @Override
    public void enviarCorreo(EventoDTO evento) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setTo(destinatario);
        email.setSubject("Notificación de Evento ...");
        email.setText("El evento " + evento.nombreEvento()
                + " se llevará a cabo el " + evento.fechaCreacion());
        mailSender.send(email);
    }
}
