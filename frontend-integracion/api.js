// src/datos/api.js  -- cliente HTTP del backend. Copialo al frontend.
//
// En desarrollo, vite.config.js redirige /api -> http://localhost:8080 (ver INTEGRACION_FRONTEND.md).
// En produccion Nginx hace lo mismo. Si el backend esta en otro dominio, defina
// VITE_API_URL=https://mi-backend.com/api al construir el frontend.
const API_URL = import.meta.env.VITE_API_URL ?? "/api";
const CLAVE_TOKEN = "token";

export const getToken = () => localStorage.getItem(CLAVE_TOKEN);
export const guardarToken = (token) =>
  token ? localStorage.setItem(CLAVE_TOKEN, token) : localStorage.removeItem(CLAVE_TOKEN);

async function pedir(ruta, { metodo = "GET", cuerpo } = {}) {
  const headers = {};
  if (cuerpo !== undefined) headers["Content-Type"] = "application/json";
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(API_URL + ruta, {
    method: metodo,
    headers,
    body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
  });

  if (res.status === 204) return null;
  const datos = await res.json().catch(() => null);

  if (!res.ok) {
    // Token vencido o invalido: se descarta para que la app pida iniciar sesion de nuevo
    if (res.status === 401) guardarToken(null);
    const error = new Error(datos?.mensaje ?? "Error al comunicarse con el servidor.");
    error.status = res.status;
    error.errores = datos?.errores; // { campo: "mensaje" } en errores de validacion (400)
    throw error;
  }
  return datos;
}

// ---- Autenticacion ----
export async function login(correo, clave) {
  const datos = await pedir("/auth/login", { metodo: "POST", cuerpo: { correo, clave } });
  guardarToken(datos.token);
  return datos.usuario;
}
export const cerrarSesion = () => guardarToken(null);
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
