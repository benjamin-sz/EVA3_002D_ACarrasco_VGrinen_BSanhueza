// src/datos/api.js  -- cliente HTTP de CompraSegura. Copialo al frontend.
//
// El frontend solo habla con el GATEWAY (puerto 8080); el backend (puerto 8081) no es accesible desde fuera.
// En desarrollo, vite.config.js redirige /api -> http://localhost:8080 (ver INTEGRACION_FRONTEND.md).
// En produccion defina VITE_API_URL=http://IP_O_DOMINIO_DEL_GATEWAY:8080/api al construir el frontend
// y agregue el origen del frontend a CORS_ALLOWED_ORIGINS del gateway (el gateway maneja el CORS).
//
// Sesion con JWT: el login entrega { token, tipo, expiraEn, usuario }. Se guardan el token y el
// usuario, y el token viaja en cada peticion como "Authorization: Bearer <token>".
const API_URL = import.meta.env.VITE_API_URL ?? "/api";
const CLAVE_USUARIO = "usuario";
const CLAVE_TOKEN = "token";

export const getUsuario = () => {
  try {
    return JSON.parse(localStorage.getItem(CLAVE_USUARIO));
  } catch {
    return null;
  }
};
const getToken = () => localStorage.getItem(CLAVE_TOKEN);

const guardarSesion = (sesion) => {
  if (sesion) {
    localStorage.setItem(CLAVE_TOKEN, sesion.token);
    localStorage.setItem(CLAVE_USUARIO, JSON.stringify(sesion.usuario));
  } else {
    localStorage.removeItem(CLAVE_TOKEN);
    localStorage.removeItem(CLAVE_USUARIO);
  }
};

async function pedir(ruta, { metodo = "GET", cuerpo } = {}) {
  const headers = {};
  if (cuerpo !== undefined) headers["Content-Type"] = "application/json";
  const token = getToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;

  const res = await fetch(API_URL + ruta, {
    method: metodo,
    headers,
    body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
  });

  if (res.status === 204) return null;
  const datos = await res.json().catch(() => null);

  if (!res.ok) {
    // Token ausente, expirado o cuenta ya no valida: se descarta para que la app pida iniciar sesion de nuevo
    if (res.status === 401 && ruta !== "/auth/login") guardarSesion(null);
    const error = new Error(datos?.mensaje ?? "Error al comunicarse con el servidor.");
    error.status = res.status;
    error.errores = datos?.errores; // { campo: "mensaje" } en errores de validacion (400)
    throw error;
  }
  return datos;
}

// ---- Autenticacion ----
export async function login(correo, clave) {
  const sesion = await pedir("/auth/login", { metodo: "POST", cuerpo: { correo, clave } });
  guardarSesion(sesion);
  return sesion.usuario;
}
export const cerrarSesion = () => guardarSesion(null);
export const usuarioActual = () => pedir("/auth/me");
export const registrarProveedor = (datos) =>
  pedir("/auth/registro-proveedor", { metodo: "POST", cuerpo: datos });
export const registrarCliente = (datos) =>
  pedir("/auth/registro-cliente", { metodo: "POST", cuerpo: datos });

// ---- Catalogo (publico) ----
export const listarCategorias = () => pedir("/categorias");
export const listarRegiones = () => pedir("/regiones");
export const listarProductos = (categoria = "") =>
  pedir("/productos" + (categoria ? `?categoria=${encodeURIComponent(categoria)}` : ""));
export const buscarProducto = (codigo) => pedir(`/productos/${encodeURIComponent(codigo)}`);

// ---- Productos (proveedor / admin) ----
export const crearProducto = (datos) => pedir("/productos", { metodo: "POST", cuerpo: datos });
export const actualizarProducto = (codigo, datos) =>
  pedir(`/productos/${encodeURIComponent(codigo)}`, { metodo: "PUT", cuerpo: datos });
export const eliminarProducto = (codigo) =>
  pedir(`/productos/${encodeURIComponent(codigo)}`, { metodo: "DELETE" });

// ---- Carrito (requiere sesion). Cada funcion devuelve { items, cantidadTotal, total } ----
export const leerCarrito = () => pedir("/carrito");
export const agregarAlCarrito = (codigo) =>
  pedir("/carrito/items", { metodo: "POST", cuerpo: { codigo } });
export const cambiarCantidad = (codigo, cantidad) =>
  pedir(`/carrito/items/${encodeURIComponent(codigo)}`, { metodo: "PUT", cuerpo: { cantidad: Number(cantidad) } });
export const quitarDelCarrito = (codigo) =>
  pedir(`/carrito/items/${encodeURIComponent(codigo)}`, { metodo: "DELETE" });
export const vaciarCarrito = () => pedir("/carrito", { metodo: "DELETE" });

// ---- Pedidos ----
export const pagar = () => pedir("/pedidos", { metodo: "POST" });
export const listarPedidos = () => pedir("/pedidos");

// ---- Administrador ----
export const listarCuentas = (estado = "") =>
  pedir("/admin/cuentas" + (estado ? `?estado=${estado}` : ""));
export const aprobarCuenta = (id) => pedir(`/admin/cuentas/${id}/aprobar`, { metodo: "PUT" });
export const rechazarCuenta = (id) => pedir(`/admin/cuentas/${id}/rechazar`, { metodo: "PUT" });
