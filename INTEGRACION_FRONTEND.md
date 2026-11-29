# Conectar el frontend React con este backend

El backend respeta los nombres de campo que ya usa el frontend (`codigo`, `nombre`, `categoria`,
`precio`, `stock`, `rut`, `imagen`), asi que los componentes casi no cambian: lo que cambia es
**de donde salen los datos**.

## 1. Cliente HTTP

Copie `frontend-integracion/api.js` a `src/datos/api.js`. Maneja el token JWT y los errores.

## 2. Proxy en desarrollo (`vite.config.js`)

```js
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: { "/api": "http://localhost:8080" },   // <- agregar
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
| *(nuevo)* inicio de sesion                         | `POST /api/auth/login` -> `{ token, usuario }`       |

Las validaciones de `validaciones.js` se **mantienen** en el formulario (para dar feedback inmediato);
el backend las repite porque nunca debe fiarse del navegador. Si algo no pasa, responde 400 con
`{ mensaje, errores: { campo: "texto" } }`.

## 4. Cambios que si hay que hacer

1. **Pagina de Login** (nueva) que llame a `login(correo, clave)` y redirija al catalogo.
   El carrito y "Pagar" requieren sesion: sin token el backend responde 401. Una forma simple:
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

## 5. Produccion en EC2

El frontend se sirve con Nginx y **Nginx reenvia `/api` al backend** (`deploy/nginx-frontend.conf`).
Asi el navegador solo habla con un origen: no hace falta CORS ni `VITE_API_URL`.

```bash
npm run build                      # genera dist/
scp -r dist/* ec2-user@IP_FRONTEND:/tmp/dist/
# en la EC2:  sudo mkdir -p /var/www/comprasegura && sudo cp -r /tmp/dist/* /var/www/comprasegura/
```

Si prefiere NO usar el proxy (frontend y backend en dominios distintos), construya con
`VITE_API_URL=https://api.midominio.cl/api npm run build` y ponga el origen del frontend en
`CORS_ALLOWED_ORIGINS` del backend. Cuidado: una pagina `https` no puede llamar a un backend `http`
(el navegador lo bloquea), por eso el proxy es lo mas simple.
