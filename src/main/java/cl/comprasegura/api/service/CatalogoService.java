package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.CategoriaResponse;
import cl.comprasegura.api.dto.ProveedorResponse;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.repository.CategoriaRepository;
import cl.comprasegura.api.repository.ProveedorRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;

    public CatalogoService(CategoriaRepository categoriaRepository, ProveedorRepository proveedorRepository) {
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
    }

    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAll(Sort.by("codigo")).stream().map(CategoriaResponse::de).toList();
    }

    public List<ProveedorResponse> proveedores() {
        return proveedorRepository.findVisibles(EstadoCuenta.APROBADA).stream()
                .map(ProveedorResponse::de).toList();
    }
}
