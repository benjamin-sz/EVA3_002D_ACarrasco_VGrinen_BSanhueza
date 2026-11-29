package com.comprasegura.portal.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

        @Override
    protected boolean shouldNotFilter(HttpServletRequest peticion) {
        String ruta = peticion.getRequestURI().replaceFirst("^/api/v1/", "/api/");
        String metodo = peticion.getMethod();

        if (!ruta.startsWith("/api/")) return true;
        if ("OPTIONS".equalsIgnoreCase(metodo)) return true;
        if (ruta.equals("/api/health")) return true;
        if (ruta.startsWith("/api/auth/")) return true;

        if ("GET".equalsIgnoreCase(metodo)) {
            return ruta.startsWith("/api/productos")
                    || ruta.equals("/api/categorias")
                    || ruta.equals("/api/proveedores")
                    || ruta.equals("/api/regiones");
        }

        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion,
                                    HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {

        String cabecera = peticion.getHeader("Authorization");

        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            rechazar(respuesta, "Falta el token");
            return;
        }

        if (!jwtUtil.esValido(cabecera.substring(7))) {
            rechazar(respuesta, "Token invalido o vencido");
            return;
        }

        cadena.doFilter(peticion, respuesta);
    }

    private void rechazar(HttpServletResponse respuesta, String mensaje) throws IOException {
        respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding("UTF-8");
        respuesta.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    }
}