package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.AuthResponse;
import cl.comprasegura.api.dto.LoginRequest;
import cl.comprasegura.api.dto.RegistroClienteRequest;
import cl.comprasegura.api.dto.RegistroProveedorRequest;
import cl.comprasegura.api.dto.RegistroResponse;
import cl.comprasegura.api.dto.UsuarioResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.Categoria;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Proveedor;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import cl.comprasegura.api.repository.CategoriaRepository;
import cl.comprasegura.api.repository.ProveedorRepository;
import cl.comprasegura.api.repository.UsuarioRepository;
import cl.comprasegura.api.security.JwtService;
import cl.comprasegura.api.validation.RutUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ProveedorRepository proveedorRepository;
    private final CategoriaRepository categoriaRepository;
    private final RegionService regionService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Hash de relleno: se compara cuando el correo no existe para que el login tarde lo mismo. */
    private final String hashRelleno;

    public AuthService(UsuarioRepository usuarioRepository, ProveedorRepository proveedorRepository,
                       CategoriaRepository categoriaRepository, RegionService regionService,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.proveedorRepository = proveedorRepository;
        this.categoriaRepository = categoriaRepository;
        this.regionService = regionService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashRelleno = passwordEncoder.encode("relleno-no-usar");
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String correo = req.correo().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);

        boolean claveOk = passwordEncoder.matches(req.clave(),
                usuario != null ? usuario.getClaveHash() : hashRelleno);

        // Mismo mensaje si falla el correo o la clave: no se revela cuales correos existen
        if (usuario == null || !claveOk) {
            throw ApiException.unauthorized("Correo o contrasena incorrectos.");
        }

        // El estado solo se informa despues de verificar la clave
        switch (usuario.getEstado()) {
            case PENDIENTE -> throw ApiException.forbidden(
                    "Su cuenta esta pendiente de aprobacion por el administrador.");
            case RECHAZADA -> throw ApiException.forbidden("Su solicitud de registro fue rechazada.");
            default -> { }
        }

        return new AuthResponse(jwtService.generar(usuario), "Bearer",
                jwtService.getExpiracionMinutos(), UsuarioResponse.de(usuario));
    }

    /** Equivale a "guardarCuenta" del frontend: la cuenta queda PENDIENTE hasta que el admin la apruebe. */
    @Transactional
    public RegistroResponse registrarProveedor(RegistroProveedorRequest req) {
        String rut = RutUtil.normalizar(req.rut());
        String correo = req.correo().trim().toLowerCase();

        if (proveedorRepository.existsById(rut) || usuarioRepository.existsByCorreo(correo)) {
            throw ApiException.conflict("Este usuario ya se encuentra registrado.");
        }

        Categoria categoria = categoriaRepository.findById(req.categoria())
                .orElseThrow(() -> ApiException.badRequest("La categoria seleccionada no existe."));

        if (!regionService.comunaPerteneceARegion(req.region(), req.comuna())) {
            throw ApiException.badRequest("La comuna no corresponde a la region seleccionada.");
        }

        Proveedor proveedor = new Proveedor(rut, req.nombre().trim(), categoria);
        proveedor.setTelefono(normalizarTelefono(req.telefono()));
        proveedor.setDiasEntrega(req.dias());
        proveedor.setRegion(req.region());
        proveedor.setComuna(req.comuna());
        proveedor.setDireccion(req.direccion().trim());
        proveedorRepository.save(proveedor);

        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setNombre(proveedor.getNombre());
        usuario.setClaveHash(passwordEncoder.encode(req.clave()));
        usuario.setRol(Rol.PROVEEDOR);
        usuario.setEstado(EstadoCuenta.PENDIENTE);
        usuario.setProveedor(proveedor);
        usuarioRepository.save(usuario);

        return new RegistroResponse(
                "Solicitud de " + proveedor.getNombre()
                        + " enviada. Podra ingresar cuando el administrador apruebe su registro.",
                UsuarioResponse.de(usuario));
    }

    /** Compradores: quedan activos de inmediato. */
    @Transactional
    public RegistroResponse registrarCliente(RegistroClienteRequest req) {
        String correo = req.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw ApiException.conflict("Este usuario ya se encuentra registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setNombre(req.nombre().trim());
        usuario.setClaveHash(passwordEncoder.encode(req.clave()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setEstado(EstadoCuenta.APROBADA);
        usuarioRepository.save(usuario);

        return new RegistroResponse("Cuenta creada correctamente. Ya puede iniciar sesion.",
                UsuarioResponse.de(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> ApiException.notFound("El usuario no existe."));
    }

    /** Deja el telefono como "+56 9XXXXXXXX", igual que formatearTelefono() del frontend. */
    private String normalizarTelefono(String telefono) {
        String digitos = telefono.trim().replaceFirst("^\\+?56\\s*", "").replaceAll("[^0-9]", "");
        return "+56 " + digitos;
    }
}
