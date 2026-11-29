package cl.comprasegura.api.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Para comprobar desde EC2 / un balanceador que el servicio esta arriba. */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public Map<String, String> estado() {
        return Map.of("status", "UP");
    }
}
