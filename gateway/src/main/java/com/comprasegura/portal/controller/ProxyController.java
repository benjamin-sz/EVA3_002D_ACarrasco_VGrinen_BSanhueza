package com.comprasegura.portal.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.net.URI;

@RestController
public class ProxyController {

    private final RestClient cliente;

    @Value("${microservicio.url}")
    private String microservicio;

    public ProxyController(RestClient cliente) {
        this.cliente = cliente;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<String> reenviar(HttpServletRequest peticion,
                                           @RequestBody(required = false) String cuerpo) {

        String ruta = peticion.getRequestURI().replaceFirst("^/api/v1/", "/api/");
        String consulta = peticion.getQueryString();
        String destino = microservicio + ruta + (consulta == null ? "" : "?" + consulta);

        try {
            RestClient.RequestBodySpec envio = cliente
                    .method(HttpMethod.valueOf(peticion.getMethod()))
                    .uri(URI.create(destino));

            String autorizacion = peticion.getHeader("Authorization");
            if (autorizacion != null) {
                envio = envio.header("Authorization", autorizacion);
            }

            if (cuerpo != null && !cuerpo.isBlank()) {
                envio = envio.contentType(MediaType.APPLICATION_JSON).body(cuerpo);
            }

            ResponseEntity<String> respuesta = envio.retrieve()
                    .onStatus(HttpStatusCode::isError, (solicitud, error) -> { })
                    .toEntity(String.class);

            return ResponseEntity.status(respuesta.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(respuesta.getBody());

        } catch (Exception e) {
            return ResponseEntity.status(503)
                    .body("{\"error\":\"El microservicio no responde\"}");
        }
    }
}