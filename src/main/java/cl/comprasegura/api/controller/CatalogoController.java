package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.CategoriaResponse;
import cl.comprasegura.api.dto.ProveedorResponse;
import cl.comprasegura.api.dto.RegionResponse;
import cl.comprasegura.api.service.CatalogoService;
import cl.comprasegura.api.service.RegionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Listas de apoyo para los selectores del frontend (FiltroCategoria y Registro). */
@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;
    private final RegionService regionService;

    public CatalogoController(CatalogoService catalogoService, RegionService regionService) {
        this.catalogoService = catalogoService;
        this.regionService = regionService;
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return catalogoService.categorias();
    }

    @GetMapping("/proveedores")
    public List<ProveedorResponse> proveedores() {
        return catalogoService.proveedores();
    }

    @GetMapping("/regiones")
    public List<RegionResponse> regiones() {
        return regionService.listar();
    }
}
