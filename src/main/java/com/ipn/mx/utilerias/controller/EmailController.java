package com.ipn.mx.utilerias.controller;

import com.ipn.mx.archivos.dto.RespuestaDTO;
import com.ipn.mx.utilerias.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.regex.Pattern;

@Slf4j
@RestController
@RequestMapping("/api/email")
@Tag(name = "Correo electrónico",
        description = "Envío de correos por SMTP (Gmail) con archivo adjunto")
@SecurityRequirement(name = "basicAuth")
public class EmailController {

    private static final Pattern CORREO =
            Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    @Autowired
    private EmailService emailService;

    @Operation(
            summary = "Enviar un correo con archivo adjunto",
            description = "Recibe los datos del mensaje y un archivo en formato "
                    + "multipart/form-data. Envía el correo desde la cuenta de Gmail "
                    + "configurada en el servidor. El archivo adjunto es obligatorio "
                    + "(PDF, imagen, etc.) y no debe exceder 10 MB.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Correo enviado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RespuestaDTO.class))),
            @ApiResponse(responseCode = "400",
                    description = "Datos inválidos: destinatario con formato incorrecto, "
                            + "asunto o cuerpo vacíos, archivo vacío o parte del formulario ausente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RespuestaDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permiso (se requiere rol ADMIN)",
                    content = @Content),
            @ApiResponse(responseCode = "413", description = "El archivo supera el tamaño máximo (10 MB)",
                    content = @Content),
            @ApiResponse(responseCode = "500",
                    description = "Error al enviar el correo (SMTP, autenticación con Gmail, etc.)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RespuestaDTO.class)))
    })
    @PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RespuestaDTO> enviar(
            @Parameter(description = "Correo del destinatario", example = "alumno@ejemplo.com")
            @RequestParam("destinatario") String destinatario,

            @Parameter(description = "Asunto del correo", example = "Entrega de práctica")
            @RequestParam("asunto") String asunto,

            @Parameter(description = "Cuerpo del mensaje", example = "Adjunto el archivo solicitado.")
            @RequestParam("cuerpo") String cuerpo,

            @Parameter(description = "Archivo adjunto obligatorio (PDF, imagen, etc.)")
            @RequestParam("archivo") MultipartFile archivo) {

        if (destinatario == null || !CORREO.matcher(destinatario.trim()).matches()) {
            return respuesta(HttpStatus.BAD_REQUEST,
                    "El destinatario no tiene un formato de correo válido");
        }
        if (asunto == null || asunto.isBlank()) {
            return respuesta(HttpStatus.BAD_REQUEST, "El asunto no debe estar vacío");
        }
        if (cuerpo == null || cuerpo.isBlank()) {
            return respuesta(HttpStatus.BAD_REQUEST, "El cuerpo del mensaje no debe estar vacío");
        }
        if (archivo == null || archivo.isEmpty()) {
            return respuesta(HttpStatus.BAD_REQUEST,
                    "El archivo adjunto es obligatorio y no debe estar vacío");
        }

        try {
            emailService.enviarCorreoConAdjunto(
                    destinatario.trim(), asunto, cuerpo, archivo);
            return respuesta(HttpStatus.OK,
                    "Correo enviado satisfactoriamente a " + destinatario.trim());
        } catch (MessagingException | MailException e) {
            log.error("No se pudo enviar el correo a {}", destinatario, e);
            return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo enviar el correo: " + e.getMessage());
        }
    }

    private ResponseEntity<RespuestaDTO> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new RespuestaDTO(mensaje));
    }
}
