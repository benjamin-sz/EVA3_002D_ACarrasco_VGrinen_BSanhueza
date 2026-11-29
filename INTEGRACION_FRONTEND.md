# Conectar el frontend React con este backend

El backend respeta los nombres de campo que ya usa el frontend (`codigo`, `nombre`, `categoria`,
`precio`, `stock`, `rut`, `imagen`), asi que los componentes casi no cambian: lo que cambia es
**de donde salen los datos**.

## 1. Cliente HTTP

Copie `frontend-integracion/api.js` a `src/datos/api.js`. Al iniciar sesion guarda el token JWT y los datos del usuario, envia `Authorization: Bearer <token>` en cada peticion y maneja los errores (si el token vence, la API responde 401 y `api.js` cierra la sesion).

## 2. Proxy en desarrollo (`vite.config.js`)

```js
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: { "/api": "http://localhost:8080" },   // <- agregar (el GATEWAY, no el backend)
  },
  test: { /* ...igual que ahora... */ },
})
```

## 3. Que reemplaza a que

| Frontend actual (localStorage / datos fijos)       | Backend                                              |
|----------------------------------------------------|------------------------------------------------------|
| `listarProductos()`                                | `GET /api/productos?categoria=CAT001`                |
| `buscarProducto(codigo)`                           | `GET /api/productos/{codigo}` (404 si no existe)     |
| `categorias`                                       | `GET /api/categorias`                                |
| `nombreCategoria()` / `nombreProveedor()`          | Ya vienen en cada producto: `nombreCategoria`, `nombreProveedor` |
| `regiones` / `comunasDeRegion()`                   | `GET /api/regiones` (o dejar el archivo local)       |
| `guardarCuenta()` + `yaExiste()` de `cuentas.js`   | `POST /api/auth/registro-proveedor` (409 si ya existe)|
| `agregarAlCarrito()`                               | `POST /api/carrito/items`  `{ "codigo": "P001" }`    |
| `cambiarCantidad()`                                | `PUT /api/carrito/items/{codigo}`  `{ "cantidad": 3 }` |
| `quitarDelCarrito()`                               | `DELETE /api/carrito/items/{codigo}`                 |
| `contarItems()` / `calcularTotal()`                | `cantidadTotal` y `total` de `GET /api/carrito`      |
| `pagar()` (vaciar carrito)                         | `POST /api/pedidos` (descuenta stock y vacia carrito)|
| *(nuevo)* inicio de sesion                         | `POST /api/auth/login` -> `{ token, tipo, expiraEn, usuario: { id, correo, nombre, rol, estado, rut } }` |

Las validaciones de `validaciones.js` se **mantienen** en el formulario (para dar feedback inmediato);
el backend las repite porque nunca debe fiarse del navegador. Si algo no pasa, responde 400 con
`{ mensaje, errores: { campo: "texto" } }`.

## 4. Cambios que si hay que hacer

1. **Pagina de Login** (nueva) que llame a `login(correo, clave)` y redirija al catalogo.
   El carrito y "Pagar" requieren sesion: sin sesion (sin token o con el token vencido) responde 401. Una forma simple:
   si `agregarAlCarrito` falla con `error.status === 401`, llevar a `/login`.
2. **Los datos ahora llegan por red (asincronos).** Los componentes que hoy hacen
   `listarProductos()` o `buscarProducto()` directamente deben pasar a `useEffect` + `useState`:
   ```jsx
   const [productos, setProductos] = useState([]);
   useEffect(() => { listarProductos(categoria).then(setProductos); }, [categoria]);
   ```
   `Catalogo`, `DetalleProducto`, `Carrito`, `Header` (contador) y `Registro` (al enviar) son los afectados.
3. **Pruebas Vitest**: las de `datos/` que usan localStorage pasaran a probar `api.js` con
   `vi.stubGlobal("fetch", ...)`, y las de componentes deben mockear `api.js` con `vi.mock`.
   Las de `validaciones` y `regiones` no cambian.
4. En `Registro.jsx`, ante un `409` mostrar `error.message`; ante un `400`, mapear `error.errores`
   a los campos del formulario.

## 5. Produccion

El frontend llama directamente al **gateway** (puerto 8080), que reenvia al backend (puerto interno 8081, no expuesto).
Construya el frontend indicando donde esta el gateway:

```bash
VITE_API_URL=http://IP_O_DOMINIO_DEL_GATEWAY:8080/api npm run build   # genera dist/
```

Luego agregue el origen donde se sirve el frontend a `CORS_ALLOWED_ORIGINS` del **gateway** (el backend no maneja CORS):

```bash
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://IP_O_DOMINIO_DEL_FRONTEND
```

Cuidado: una pagina `https` no puede llamar a un gateway `http` (el navegador lo bloquea); si el frontend va con
`https`, el gateway tambien debe ir con `https`.
