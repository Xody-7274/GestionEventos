package com.ipn.mx.evento.controller;

import com.ipn.mx.evento.dto.CreateOrUpdateEventoDTO;
import com.ipn.mx.evento.dto.EventoDTO;
import com.ipn.mx.evento.service.EventoService;
import com.ipn.mx.utilerias.service.EmailService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/apiEventos")
public class EventoController {
    @Autowired
    private EventoService eventoService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/eventos")
    public ResponseEntity<List<EventoDTO>> readAll() {
        List<EventoDTO> eventos = eventoService.findAll();
        if (eventos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(eventos);
    }

    @GetMapping("/eventos/{id}")
    public ResponseEntity<?> read(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            return ResponseEntity.ok(eventoService.findById(id));
        } catch (EntityNotFoundException e) {
            respuesta.put("mensaje", e.getMessage());
            return new ResponseEntity<>(respuesta, HttpStatus.NOT_FOUND);
        } catch (DataAccessException e) {
            respuesta.put("mensaje", "Error al realizar la consulta");
            respuesta.put("error", e.getMessage().concat("= ").concat(e.getMostSpecificCause().getMessage()));
            return new ResponseEntity<>(respuesta, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/eventos")
    public ResponseEntity<?> create(@Valid @RequestBody CreateOrUpdateEventoDTO dto,
                                    BindingResult resultados) {
        Map<String, Object> respuesta = new HashMap<>();
        if (resultados.hasErrors()) {
            return errores(resultados, respuesta);
        }

        EventoDTO eventoNuevo;
        try {
            eventoNuevo = eventoService.save(dto);
        } catch (DataAccessException e) {
            respuesta.put("mensaje", "Error al insertar el Evento");
            respuesta.put("error", e.getMessage().concat("= ").concat(e.getMostSpecificCause().getMessage()));
            return new ResponseEntity<>(respuesta, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // El evento ya se guardó: si falla el correo no se debe perder la respuesta de éxito
        try {
            emailService.enviarCorreo(eventoNuevo);
        } catch (MailException e) {
            log.warn("No se pudo enviar el correo del evento {}", eventoNuevo.idEvento(), e);
        }

        respuesta.put("mensaje", "El evento se creó satisfactoriamente");
        respuesta.put("evento", eventoNuevo);
        return new ResponseEntity<>(respuesta, HttpStatus.CREATED);
    }

    @PutMapping("/eventos/{id}")
    public ResponseEntity<?> update(@Valid @RequestBody CreateOrUpdateEventoDTO dto,
                                    BindingResult resultados,
                                    @PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        if (resultados.hasErrors()) {
            return errores(resultados, respuesta);
        }
        try {
            EventoDTO eventoActualizado = eventoService.update(dto, id);
            respuesta.put("mensaje", "El evento se actualizó satisfactoriamente");
            respuesta.put("evento", eventoActualizado);
            return new ResponseEntity<>(respuesta, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            respuesta.put("mensaje", e.getMessage());
            return new ResponseEntity<>(respuesta, HttpStatus.NOT_FOUND);
        } catch (DataAccessException e) {
            respuesta.put("mensaje", "Error al actualizar el Evento");
            respuesta.put("error", e.getMessage().concat("= ").concat(e.getMostSpecificCause().getMessage()));
            return new ResponseEntity<>(respuesta, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/eventos/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Map<String, Object> respuesta = new HashMap<>();
        try {
            eventoService.deleteById(id);
        } catch (EntityNotFoundException e) {
            respuesta.put("mensaje", e.getMessage());
            return new ResponseEntity<>(respuesta, HttpStatus.NOT_FOUND);
        } catch (DataAccessException e) {
            respuesta.put("mensaje", "Error al eliminar el Evento");
            respuesta.put("error", e.getMessage().concat("= ").concat(e.getMostSpecificCause().getMessage()));
            return new ResponseEntity<>(respuesta, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        // 204 no puede llevar cuerpo, por eso se responde 200 con el mensaje
        respuesta.put("mensaje", "El evento se eliminó satisfactoriamente");
        return new ResponseEntity<>(respuesta, HttpStatus.OK);
    }

    @GetMapping("/eventos/pdf")
    public ResponseEntity<InputStreamResource> generarPDF() {
        List<EventoDTO> listaDeEventos = eventoService.findAll();
        ByteArrayInputStream bais = eventoService.generarReporte(listaDeEventos);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=reporteEventos.pdf");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bais));
    }

    private ResponseEntity<?> errores(BindingResult resultados, Map<String, Object> respuesta) {
        List<String> errores = resultados.getFieldErrors().stream()
                .map(err -> "El campo " + err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.toList());
        respuesta.put("errores", errores);
        return new ResponseEntity<>(respuesta, HttpStatus.BAD_REQUEST);
    }
}
