package com.comprasegura.portal.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.net.URI;

/**
 * Unica puerta de entrada a la API. El navegador solo conoce la direccion del gateway:
 * la direccion, el puerto y las rutas internas del backend nunca salen de aqui.
 * <ul>
 *   <li>Solo se reenvia lo que empieza con /api/ (Swagger y cualquier otra ruta del backend quedan fuera).</li>
 *   <li>Hacia el backend viajan solo las cabeceras necesarias y desde el backend vuelven solo
 *       estado y cuerpo JSON: no se filtran cabeceras internas (Server, etc.).</li>
 *   <li>Si el backend falla, el cliente recibe un mensaje generico, sin direcciones ni detalles.</li>
 * </ul>
 */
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

        String ruta = peticion.getRequestURI();
        if (ruta.contains("..") || ruta.contains(";") || ruta.contains("//")) {
            return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON)
                    .body("{\"status\":400,\"mensaje\":\"Ruta invalida.\"}");
        }

        String consulta = peticion.getQueryString();
        String destino = microservicio + ruta + (consulta == null ? "" : "?" + consulta);

        try {
            RestClient.RequestBodySpec envio = cliente
                    .method(HttpMethod.valueOf(peticion.getMethod()))
                    .uri(URI.create(destino))
                    .accept(MediaType.APPLICATION_JSON);

            // Token JWT de la sesion: el backend lo valida, el gateway solo lo reenvia
            String token = peticion.getHeader(HttpHeaders.AUTHORIZATION);
            if (token != null && !token.isBlank()) {
                envio = envio.header(HttpHeaders.AUTHORIZATION, token);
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
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"status\":503,\"mensaje\":\"El servicio no esta disponible por el momento.\"}");
        }
    }
}
