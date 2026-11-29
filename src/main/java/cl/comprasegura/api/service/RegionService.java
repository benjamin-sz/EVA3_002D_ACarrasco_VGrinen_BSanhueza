package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.RegionResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/** Regiones y comunas de Chile (mismo contenido que regiones.js), cargadas desde regiones.json. */
@Service
public class RegionService {

    private final List<RegionResponse> regiones;

    public RegionService(ObjectMapper mapper) {
        try (InputStream in = new ClassPathResource("regiones.json").getInputStream()) {
            this.regiones = mapper.readValue(in, new TypeReference<List<RegionResponse>>() { });
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer regiones.json", e);
        }
    }

    public List<RegionResponse> listar() {
        return regiones;
    }

    public boolean comunaPerteneceARegion(String region, String comuna) {
        return regiones.stream()
                .anyMatch(r -> r.nombre().equals(region) && r.comunas().contains(comuna));
    }
}
