package com.ipn.mx.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API de Gestión de Eventos y Envío de Correos",
        version = "1.0",
        description = "API REST para administrar eventos y enviar correos electrónicos "
                + "con archivos adjuntos mediante SMTP (Gmail).",
        contact = @Contact(name = "Martínez León Josué David")))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic",
        description = "Autenticación HTTP Basic con un usuario de la base de datos")
public class OpenApiConfig {
}
