package com.comprasegura.portal.controller;

import com.comprasegura.portal.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RestClient cliente;
    private final JwtUtil jwtUtil;

    @Value("${microservicio.url}")
    private String microservicio;

    public AuthController(RestClient cliente, JwtUtil jwtUtil) {
        this.cliente = cliente;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody Map<String, String> credenciales) {

        ResponseEntity<Map> respuesta;

        try {
            respuesta = cliente.post()
                    .uri(microservicio + "/api/v1/usuarios/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(credenciales)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (solicitud, error) -> { })
                    .toEntity(Map.class);
        } catch (Exception e) {
            return ResponseEntity.status(503)
                    .body(Map.of("error", "El microservicio no responde"));
        }

        if (respuesta.getStatusCode().isError() || respuesta.getBody() == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Correo o clave incorrectos"));
        }

        Map<?, ?> usuario = respuesta.getBody();
        String correo = String.valueOf(usuario.get("correo"));
        String perfil = String.valueOf(usuario.get("perfil"));

        return ResponseEntity.ok(Map.of(
                "token", jwtUtil.generar(correo, perfil),
                "correo", correo,
                "perfil", perfil,
                "nombre", String.valueOf(usuario.get("nombre"))
        ));
    }
}